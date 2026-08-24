package com.skytex.service;

import com.skytex.controller.BillApproveRequest;
import com.skytex.controller.BillLineResponse;
import com.skytex.controller.BillPaymentResponse;
import com.skytex.controller.BillResponse;
import com.skytex.controller.BillSignRequest;
import com.skytex.controller.CreateBillPaymentRequest;
import com.skytex.controller.CreateBillRequest;
import com.skytex.controller.PaavuMetersSummaryResponse;
import com.skytex.entity.BankAccount;
import com.skytex.entity.Bill;
import com.skytex.entity.BillIdSequence;
import com.skytex.entity.BillLine;
import com.skytex.entity.BillPaavu;
import com.skytex.entity.BillPayment;
import com.skytex.entity.Customer;
import com.skytex.entity.Paavu;
import com.skytex.repository.BankAccountRepository;
import com.skytex.repository.BillIdSequenceRepository;
import com.skytex.repository.BillLineRepository;
import com.skytex.repository.BillPaavuRepository;
import com.skytex.repository.BillPaymentRepository;
import com.skytex.repository.BillRepository;
import com.skytex.repository.CustomerRepository;
import com.skytex.repository.PaavuRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BillService {

    private static final Logger log = LoggerFactory.getLogger(BillService.class);

    public static final List<String> BILLABLE_STATUSES = List.of(
            Paavu.RUN_OUT, Paavu.UNLOADED, Paavu.COMPLETED);

    private final BillRepository billRepository;
    private final BillPaavuRepository billPaavuRepository;
    private final BillLineRepository billLineRepository;
    private final BillPaymentRepository billPaymentRepository;
    private final BillIdSequenceRepository billIdSequenceRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;
    private final PaavuRepository paavuRepository;
    private final PaavuCutService paavuCutService;
    private final RollEventService rollEventService;

    public BillService(
            BillRepository billRepository,
            BillPaavuRepository billPaavuRepository,
            BillLineRepository billLineRepository,
            BillPaymentRepository billPaymentRepository,
            BillIdSequenceRepository billIdSequenceRepository,
            BankAccountRepository bankAccountRepository,
            CustomerRepository customerRepository,
            PaavuRepository paavuRepository,
            PaavuCutService paavuCutService,
            RollEventService rollEventService) {
        this.billRepository = billRepository;
        this.billPaavuRepository = billPaavuRepository;
        this.billLineRepository = billLineRepository;
        this.billPaymentRepository = billPaymentRepository;
        this.billIdSequenceRepository = billIdSequenceRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.customerRepository = customerRepository;
        this.paavuRepository = paavuRepository;
        this.paavuCutService = paavuCutService;
        this.rollEventService = rollEventService;
    }

    public List<BillResponse> list(Long customerId) {
        List<Bill> bills = customerId == null
                ? billRepository.findAllByOrderByCreatedAtDesc()
                : billRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        return bills.stream().map(this::toResponse).toList();
    }

    public BillResponse getByBillNo(String billNo) {
        return toResponse(requireBill(billNo));
    }

    public List<PaavuMetersSummaryResponse> listEligible(Long customerId) {
        if (customerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer is required.");
        }
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found."));

        Set<Long> alreadyBilled = new HashSet<>();
        for (Paavu paavu : paavuRepository.findByCustomerId(customerId)) {
            if (billPaavuRepository.findFirstByPaavuId(paavu.getId()).isPresent()) {
                alreadyBilled.add(paavu.getId());
            }
        }

        return paavuRepository.findByCustomerId(customerId).stream()
                .filter(p -> BILLABLE_STATUSES.contains(p.getStatus()))
                .filter(p -> !alreadyBilled.contains(p.getId()))
                .map(p -> paavuCutService.getMetersSummary(p.getId()))
                .toList();
    }

    @Transactional
    public BillResponse create(CreateBillRequest request) {
        if (request.getCustomerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer is required.");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select at least one paavu for the bill.");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found."));

        Set<Long> seen = new HashSet<>();
        List<CreateBillRequest.CreateBillItemRequest> items = new ArrayList<>();
        for (CreateBillRequest.CreateBillItemRequest item : request.getItems()) {
            if (item.getPaavuId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each bill item needs a paavu.");
            }
            if (!seen.add(item.getPaavuId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate paavu on bill: " + item.getPaavuId());
            }
            if (item.getRatePerMeter() == null || item.getRatePerMeter().compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rate per meter is required for each paavu.");
            }
            items.add(item);
        }

        long nextId = nextBillId();
        Bill bill = new Bill();
        bill.setId(nextId);
        bill.setBillNo(formatBillNo(nextId));
        bill.setCustomerId(customer.getId());
        bill.setCustomerName(customer.getName());
        bill.setStatus(Bill.DRAFT);
        bill.setOwnerSigned(false);
        bill.setNotes(StringUtils.hasText(request.getNotes()) ? request.getNotes().trim() : null);
        bill.setCreatedAt(Instant.now());
        billRepository.save(bill);

        for (CreateBillRequest.CreateBillItemRequest item : items) {
            Paavu paavu = paavuRepository.findById(item.getPaavuId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Paavu not found: " + item.getPaavuId()));
            if (!Objects.equals(paavu.getCustomerId(), customer.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        paavu.getPaavuCode() + " belongs to a different customer.");
            }
            if (!BILLABLE_STATUSES.contains(paavu.getStatus())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        paavu.getPaavuCode() + " is " + paavu.getStatus()
                                + " — bill after run-out / unload / complete.");
            }
            if (billPaavuRepository.findFirstByPaavuId(paavu.getId()).isPresent()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        paavu.getPaavuCode() + " is already on another bill.");
            }

            BillPaavu link = new BillPaavu();
            link.setBillId(bill.getId());
            link.setPaavuId(paavu.getId());
            billPaavuRepository.save(link);

            PaavuMetersSummaryResponse meters = paavuCutService.getMetersSummary(paavu.getId());
            String design = StringUtils.hasText(item.getDesignNumber())
                    ? item.getDesignNumber().trim()
                    : paavu.getWeftDesignNumber();

            BigDecimal rate = item.getRatePerMeter().setScale(2, RoundingMode.HALF_UP);
            BigDecimal billable = meters.getBillableMeters();
            BigDecimal cutCost = meters.getCutCostTotal();
            BigDecimal weaving = billable.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineAmount = weaving.add(cutCost).setScale(2, RoundingMode.HALF_UP);

            BillLine line = new BillLine();
            line.setBillId(bill.getId());
            line.setPaavuId(paavu.getId());
            line.setPaavuCode(paavu.getPaavuCode());
            line.setDesignNumber(design);
            line.setClothImageUrl(paavu.getClothImageUrl());
            line.setOrderedMeters(meters.getOrderedMeters());
            line.setProducedMeters(meters.getProducedMeters());
            line.setDeliveredMeters(meters.getDeliveredMeters());
            line.setCutMeters(meters.getCutMeters());
            line.setBillableMeters(billable);
            line.setRatePerMeter(rate);
            line.setCutCost(cutCost);
            line.setLineAmount(lineAmount);
            billLineRepository.save(line);
        }

        rollEventService.logPaavuEvent(
                RollEventService.BILL_CREATED,
                bill.getBillNo(),
                bill.getId(),
                "Bill " + bill.getBillNo() + " draft for " + bill.getCustomerName()
                        + " — " + items.size() + " paavu(s)");
        log.info("Bill created: {} for {}", bill.getBillNo(), bill.getCustomerName());
        return toResponse(bill);
    }

    @Transactional
    public BillResponse issue(String billNo) {
        Bill bill = requireBill(billNo);
        if (!Bill.DRAFT.equals(bill.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only draft bills can be issued.");
        }
        if (billLineRepository.findByBillIdOrderByIdAsc(bill.getId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bill has no lines.");
        }
        bill.setStatus(Bill.ISSUED);
        bill.setIssuedAt(Instant.now());
        billRepository.save(bill);
        rollEventService.logPaavuEvent(
                RollEventService.BILL_ISSUED,
                bill.getBillNo(),
                bill.getId(),
                "Bill " + bill.getBillNo() + " issued to " + bill.getCustomerName());
        return toResponse(bill);
    }

    @Transactional
    public BillResponse sign(String billNo, BillSignRequest request) {
        Bill bill = requireBill(billNo);
        if (!Bill.ISSUED.equals(bill.getStatus()) && !Bill.DRAFT.equals(bill.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner can only sign draft or issued bills.");
        }
        if (!StringUtils.hasText(request.getSignedBy())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Signed-by name is required.");
        }
        if (Bill.DRAFT.equals(bill.getStatus())) {
            bill.setStatus(Bill.ISSUED);
            bill.setIssuedAt(Instant.now());
        }
        bill.setOwnerSigned(true);
        bill.setOwnerSignedAt(Instant.now());
        bill.setOwnerSignedBy(request.getSignedBy().trim());
        billRepository.save(bill);
        rollEventService.logPaavuEvent(
                RollEventService.BILL_SIGNED,
                bill.getBillNo(),
                bill.getId(),
                "Bill " + bill.getBillNo() + " signed by " + bill.getOwnerSignedBy());
        return toResponse(bill);
    }

    @Transactional
    public BillResponse approve(String billNo, BillApproveRequest request) {
        Bill bill = requireBill(billNo);
        if (!Bill.ISSUED.equals(bill.getStatus()) && !Bill.APPROVED.equals(bill.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer approval applies to issued bills (after owner print/share).");
        }
        if (!bill.isOwnerSigned()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner must sign the bill before recording customer-approved meters.");
        }
        if (request.getLines() == null || request.getLines().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide approved meters for each bill line.");
        }

        Map<Long, BillLine> byId = billLineRepository.findByBillIdOrderByIdAsc(bill.getId()).stream()
                .collect(Collectors.toMap(BillLine::getId, line -> line));
        if (request.getLines().size() != byId.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Approved meters are required for every line on the bill.");
        }

        for (BillApproveRequest.BillApproveLineRequest item : request.getLines()) {
            if (item.getLineId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each approval needs a line id.");
            }
            BillLine line = byId.get(item.getLineId());
            if (line == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown bill line: " + item.getLineId());
            }
            if (item.getApprovedMeters() == null || item.getApprovedMeters().compareTo(BigDecimal.ZERO) < 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Approved meters must be zero or more for " + line.getPaavuCode() + ".");
            }
            if (item.getApprovedMeters().compareTo(line.getProducedMeters()) > 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Approved meters cannot exceed produced meters for " + line.getPaavuCode() + ".");
            }

            BigDecimal approved = item.getApprovedMeters().setScale(2, RoundingMode.HALF_UP);
            BigDecimal weaving = approved.multiply(line.getRatePerMeter()).setScale(2, RoundingMode.HALF_UP);
            line.setApprovedMeters(approved);
            line.setLineAmount(weaving.add(line.getCutCost()).setScale(2, RoundingMode.HALF_UP));
            billLineRepository.save(line);
        }

        bill.setStatus(Bill.APPROVED);
        bill.setCustomerApprovedAt(Instant.now());
        billRepository.save(bill);
        rollEventService.logPaavuEvent(
                RollEventService.BILL_APPROVED,
                bill.getBillNo(),
                bill.getId(),
                "Customer approved meters on bill " + bill.getBillNo());
        log.info("Bill {} customer-approved", bill.getBillNo());
        return toResponse(bill);
    }

    @Transactional
    public BillResponse addPayment(String billNo, CreateBillPaymentRequest request) {
        Bill bill = requireBill(billNo);
        if (!List.of(Bill.APPROVED, Bill.PARTIAL_PAID, Bill.PAID).contains(bill.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Record payments after customer approval.");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment amount must be greater than zero.");
        }

        Long bankAccountId = request.getBankAccountId();
        if (bankAccountId == null) {
            bankAccountId = bill.getBankAccountId();
        }
        if (bankAccountId == null) {
            bankAccountId = bankAccountRepository.findFirstByDefaultAccountTrue()
                    .map(BankAccount::getId)
                    .orElse(null);
        }
        if (bankAccountId != null) {
            bankAccountRepository.findById(bankAccountId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bank account not found."));
            if (bill.getBankAccountId() == null) {
                bill.setBankAccountId(bankAccountId);
            }
        }

        BillPayment payment = new BillPayment();
        payment.setBillId(bill.getId());
        payment.setBankAccountId(bankAccountId);
        payment.setAmount(request.getAmount().setScale(2, RoundingMode.HALF_UP));
        payment.setPaidOn(request.getPaidOn() == null ? LocalDate.now() : request.getPaidOn());
        payment.setReferenceNo(StringUtils.hasText(request.getReferenceNo()) ? request.getReferenceNo().trim() : null);
        payment.setNotes(StringUtils.hasText(request.getNotes()) ? request.getNotes().trim() : null);
        payment.setReconciled(false);
        payment.setCreatedAt(Instant.now());
        billPaymentRepository.save(payment);

        refreshPaymentStatus(bill);
        billRepository.save(bill);
        rollEventService.logPaavuEvent(
                RollEventService.BILL_PAYMENT,
                bill.getBillNo(),
                bill.getId(),
                "Payment " + payment.getAmount() + " on bill " + bill.getBillNo()
                        + (payment.getReferenceNo() != null ? " ref " + payment.getReferenceNo() : ""));
        return toResponse(bill);
    }

    @Transactional
    public BillResponse reconcilePayment(String billNo, Long paymentId) {
        Bill bill = requireBill(billNo);
        BillPayment payment = billPaymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
        if (!Objects.equals(payment.getBillId(), bill.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment does not belong to this bill.");
        }
        payment.setReconciled(true);
        billPaymentRepository.save(payment);

        List<BillPayment> payments = billPaymentRepository.findByBillIdOrderByPaidOnDescIdDesc(bill.getId());
        boolean allReconciled = !payments.isEmpty() && payments.stream().allMatch(BillPayment::isReconciled);
        BigDecimal paid = billPaymentRepository.sumAmountByBillId(bill.getId());
        BigDecimal total = billLineRepository.findByBillIdOrderByIdAsc(bill.getId()).stream()
                .map(BillLine::getLineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (allReconciled && paid.compareTo(total) >= 0) {
            bill.setStatus(Bill.RECONCILED);
            billRepository.save(bill);
        }
        rollEventService.logPaavuEvent(
                RollEventService.BILL_RECONCILED,
                bill.getBillNo(),
                bill.getId(),
                "Payment #" + paymentId + " reconciled on bill " + bill.getBillNo());
        return toResponse(bill);
    }

    public static String formatBillNo(long id) {
        return String.format("BILL-%03d", id);
    }

    private BillResponse toResponse(Bill bill) {
        List<BillLine> lines = billLineRepository.findByBillIdOrderByIdAsc(bill.getId());
        List<BillPaavu> links = billPaavuRepository.findByBillId(bill.getId());

        BigDecimal totalBillable = BigDecimal.ZERO;
        BigDecimal totalCutCost = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<BillLineResponse> lineResponses = new ArrayList<>();
        for (BillLine line : lines) {
            totalBillable = totalBillable.add(line.getBillableMeters());
            totalCutCost = totalCutCost.add(line.getCutCost());
            totalAmount = totalAmount.add(line.getLineAmount());
            lineResponses.add(toLineResponse(line));
        }

        BillResponse response = new BillResponse();
        response.setId(bill.getId());
        response.setBillNo(bill.getBillNo());
        response.setCustomerId(bill.getCustomerId());
        response.setCustomerName(bill.getCustomerName());
        response.setStatus(bill.getStatus());
        response.setOwnerSigned(bill.isOwnerSigned());
        response.setOwnerSignedAt(bill.getOwnerSignedAt());
        response.setOwnerSignedBy(bill.getOwnerSignedBy());
        response.setBankAccountId(bill.getBankAccountId());
        response.setNotes(bill.getNotes());
        response.setCreatedAt(bill.getCreatedAt());
        response.setIssuedAt(bill.getIssuedAt());
        response.setCustomerApprovedAt(bill.getCustomerApprovedAt());
        response.setTotalBillableMeters(totalBillable);
        response.setTotalCutCost(totalCutCost);
        response.setTotalAmount(totalAmount);

        List<BillPayment> payments = billPaymentRepository.findByBillIdOrderByPaidOnDescIdDesc(bill.getId());
        BigDecimal paidTotal = payments.stream()
                .map(BillPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal balance = totalAmount.subtract(paidTotal);
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            balance = BigDecimal.ZERO;
        }
        response.setPaidTotal(paidTotal);
        response.setBalanceDue(balance);
        response.setPayments(payments.stream().map(this::toPaymentResponse).toList());

        response.setPaavuIds(links.stream().map(BillPaavu::getPaavuId).toList());
        response.setLines(lineResponses);
        return response;
    }

    private BillPaymentResponse toPaymentResponse(BillPayment payment) {
        BillPaymentResponse response = new BillPaymentResponse();
        response.setId(payment.getId());
        response.setBankAccountId(payment.getBankAccountId());
        if (payment.getBankAccountId() != null) {
            bankAccountRepository.findById(payment.getBankAccountId())
                    .ifPresent(account -> response.setBankName(account.getBankName()));
        }
        response.setAmount(payment.getAmount());
        response.setPaidOn(payment.getPaidOn());
        response.setReferenceNo(payment.getReferenceNo());
        response.setNotes(payment.getNotes());
        response.setReconciled(payment.isReconciled());
        response.setCreatedAt(payment.getCreatedAt());
        return response;
    }

    private void refreshPaymentStatus(Bill bill) {
        BigDecimal paid = billPaymentRepository.sumAmountByBillId(bill.getId());
        BigDecimal total = billLineRepository.findByBillIdOrderByIdAsc(bill.getId()).stream()
                .map(BillLine::getLineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (paid.compareTo(BigDecimal.ZERO) <= 0) {
            bill.setStatus(Bill.APPROVED);
        } else if (paid.compareTo(total) >= 0) {
            bill.setStatus(Bill.PAID);
        } else {
            bill.setStatus(Bill.PARTIAL_PAID);
        }
    }

    private BillLineResponse toLineResponse(BillLine line) {
        BillLineResponse response = new BillLineResponse();
        response.setId(line.getId());
        response.setPaavuId(line.getPaavuId());
        response.setPaavuCode(line.getPaavuCode());
        response.setDesignNumber(line.getDesignNumber());
        response.setClothImageUrl(line.getClothImageUrl());
        response.setOrderedMeters(line.getOrderedMeters());
        response.setProducedMeters(line.getProducedMeters());
        response.setDeliveredMeters(line.getDeliveredMeters());
        response.setCutMeters(line.getCutMeters());
        response.setBillableMeters(line.getBillableMeters());
        response.setApprovedMeters(line.getApprovedMeters());
        response.setRatePerMeter(line.getRatePerMeter());
        response.setCutCost(line.getCutCost());
        response.setLineAmount(line.getLineAmount());
        return response;
    }

    private Bill requireBill(String billNo) {
        return billRepository.findByBillNo(billNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bill not found."));
    }

    private long nextBillId() {
        BillIdSequence sequence = billIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Bill ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        billIdSequenceRepository.save(sequence);
        return value;
    }
}
