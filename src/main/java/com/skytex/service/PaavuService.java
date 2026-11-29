package com.skytex.service;

import com.skytex.controller.CreatePaavuRequest;
import com.skytex.controller.PaavuDetailResponse;
import com.skytex.controller.PaavuSummaryResponse;
import com.skytex.controller.YarnLineRequest;
import com.skytex.controller.YarnReceiptRequest;
import com.skytex.entity.ClothImage;
import com.skytex.entity.Customer;
import com.skytex.entity.Design;
import com.skytex.entity.Loom;
import com.skytex.entity.Paavu;
import com.skytex.entity.PaavuIdSequence;
import com.skytex.entity.PaavuYarn;
import com.skytex.entity.YarnReceipt;
import com.skytex.repository.BillLineRepository;
import com.skytex.repository.BillPaavuRepository;
import com.skytex.repository.CustomerRepository;
import com.skytex.repository.DesignRepository;
import com.skytex.repository.LoomAssignmentRepository;
import com.skytex.repository.LoomRepository;
import com.skytex.repository.PaavuCutRepository;
import com.skytex.repository.PaavuIdSequenceRepository;
import com.skytex.repository.PaavuRepository;
import com.skytex.repository.PaavuYarnRepository;
import com.skytex.repository.RollRepository;
import com.skytex.repository.YarnReceiptRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class PaavuService {

    private static final Logger log = LoggerFactory.getLogger(PaavuService.class);

    private final PaavuRepository paavuRepository;
    private final PaavuYarnRepository paavuYarnRepository;
    private final YarnReceiptRepository yarnReceiptRepository;
    private final PaavuIdSequenceRepository paavuIdSequenceRepository;
    private final CustomerRepository customerRepository;
    private final DesignRepository designRepository;
    private final ClothImageService clothImageService;
    private final RollRepository rollRepository;
    private final LoomRepository loomRepository;
    private final LoomAssignmentRepository loomAssignmentRepository;
    private final PaavuCutRepository paavuCutRepository;
    private final BillPaavuRepository billPaavuRepository;
    private final BillLineRepository billLineRepository;
    private final RollEventService rollEventService;

    public PaavuService(
            PaavuRepository paavuRepository,
            PaavuYarnRepository paavuYarnRepository,
            YarnReceiptRepository yarnReceiptRepository,
            PaavuIdSequenceRepository paavuIdSequenceRepository,
            CustomerRepository customerRepository,
            DesignRepository designRepository,
            ClothImageService clothImageService,
            RollRepository rollRepository,
            LoomRepository loomRepository,
            LoomAssignmentRepository loomAssignmentRepository,
            PaavuCutRepository paavuCutRepository,
            BillPaavuRepository billPaavuRepository,
            BillLineRepository billLineRepository,
            RollEventService rollEventService) {
        this.paavuRepository = paavuRepository;
        this.paavuYarnRepository = paavuYarnRepository;
        this.yarnReceiptRepository = yarnReceiptRepository;
        this.paavuIdSequenceRepository = paavuIdSequenceRepository;
        this.customerRepository = customerRepository;
        this.designRepository = designRepository;
        this.clothImageService = clothImageService;
        this.rollRepository = rollRepository;
        this.loomRepository = loomRepository;
        this.loomAssignmentRepository = loomAssignmentRepository;
        this.paavuCutRepository = paavuCutRepository;
        this.billPaavuRepository = billPaavuRepository;
        this.billLineRepository = billLineRepository;
        this.rollEventService = rollEventService;
    }

    public List<PaavuSummaryResponse> list() {
        return paavuRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toSummary)
                .toList();
    }

    public List<PaavuSummaryResponse> listLoadable() {
        return paavuRepository.findByStatusIn(Paavu.LOADABLE).stream()
                .map(this::toSummary)
                .toList();
    }

    public PaavuDetailResponse getDetail(Long id) {
        Paavu paavu = paavuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paavu not found."));
        PaavuDetailResponse detail = new PaavuDetailResponse();
        copySummary(paavu, detail);
        detail.setYarns(paavuYarnRepository.findByPaavuIdOrderByIdAsc(id));
        detail.setReceipts(yarnReceiptRepository.findByPaavuIdOrderByReceivedOnDescIdDesc(id));
        return detail;
    }

    @Transactional
    public PaavuDetailResponse updateStatus(Long id, String status) {
        if (!StringUtils.hasText(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required.");
        }
        String next = status.trim().toUpperCase();
        if (!Paavu.ALL.contains(next) && !Paavu.LOADED.equals(next)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown paavu status: " + status);
        }
        if (Paavu.LOADED.equals(next)) {
            next = Paavu.MOUNTED;
        }

        Paavu paavu = paavuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paavu not found."));
        String previous = paavu.getStatus();

        if (Paavu.isOnLoom(next)) {
            if (loomRepository.findByCurrentPaavuId(paavu.getId()).isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Mount the paavu on a loom before setting status to " + next + ".");
            }
        } else if (List.of(Paavu.OPEN, Paavu.IN_GROUND, Paavu.UNLOADED, Paavu.COMPLETED).contains(next)
                && loomRepository.findByCurrentPaavuId(paavu.getId()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unload the paavu from the loom before setting status to " + next + ".");
        }

        paavu.setStatus(next);
        paavuRepository.save(paavu);
        rollEventService.logPaavuEvent(
                RollEventService.PAAVU_STATUS,
                paavu.getPaavuCode(),
                paavu.getId(),
                "Paavu " + paavu.getPaavuCode() + " status " + previous + " → " + next);
        log.info("Paavu {} status {} → {}", paavu.getPaavuCode(), previous, next);
        return getDetail(paavu.getId());
    }

    @Transactional
    public void delete(Long id) {
        Paavu paavu = paavuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paavu not found."));
        if (loomRepository.findByCurrentPaavuId(paavu.getId()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unload this paavu from the loom before deleting it.");
        }
        long rolls = rollRepository.countByPaavuId(paavu.getId());
        if (rolls > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a paavu that already has rolls.");
        }
        if (billPaavuRepository.findFirstByPaavuId(paavu.getId()).isPresent()
                || billLineRepository.existsByPaavuId(paavu.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a paavu that is on a bill.");
        }

        paavuCutRepository.deleteByPaavuId(paavu.getId());
        yarnReceiptRepository.deleteByPaavuId(paavu.getId());
        paavuYarnRepository.deleteByPaavuId(paavu.getId());
        loomAssignmentRepository.deleteByPaavuId(paavu.getId());
        paavuRepository.delete(paavu);
        rollEventService.logPaavuEvent(
                RollEventService.PAAVU_DELETED,
                paavu.getPaavuCode(),
                paavu.getId(),
                "Paavu " + paavu.getPaavuCode() + " deleted");
        log.info("Paavu deleted: {}", paavu.getPaavuCode());
    }

    @Transactional
    public PaavuDetailResponse create(CreatePaavuRequest request) {
        if (request.getCustomerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer is required.");
        }
        if (request.getOrderMeters() == null || request.getOrderMeters().compareTo(BigDecimal.ZERO) <= 0
                || request.getRequiredWovenMeters() == null || request.getRequiredWovenMeters().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order meters and required woven meters are required.");
        }
        if (request.getYarns() == null || request.getYarns().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one yarn line is required.");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found."));
        ClothChoice weftCloth = resolveCloth(request.getWeftImageId(), request.getWeftDesignNumber(), "Weft");
        ClothChoice dobbyCloth = resolveCloth(request.getDobbyImageId(), request.getDobbyDesignNumber(), "Dobby");

        long nextId = nextPaavuId();
        Paavu paavu = new Paavu();
        paavu.setId(nextId);
        paavu.setPaavuCode(formatPaavuCode(nextId));
        paavu.setCustomerId(customer.getId());
        paavu.setCustomerName(customer.getName());
        paavu.setWeftDesignNumber(weftCloth.designNumber());
        paavu.setDobbyDesignNumber(dobbyCloth.designNumber());
        paavu.setWeftImageUrl(weftCloth.imageUrl());
        paavu.setDobbyImageUrl(dobbyCloth.imageUrl());
        paavu.setClothImageUrl(weftCloth.imageUrl());
        paavu.setOrderMeters(request.getOrderMeters());
        paavu.setRequiredWovenMeters(request.getRequiredWovenMeters());
        paavu.setStatus(Paavu.OPEN);
        paavu.setCreatedAt(Instant.now());
        paavuRepository.save(paavu);

        for (YarnLineRequest line : request.getYarns()) {
            PaavuYarn yarn = new PaavuYarn();
            yarn.setPaavuId(paavu.getId());
            yarn.setRole(StringUtils.hasText(line.getRole()) ? line.getRole().trim().toUpperCase() : "WEFT");
            yarn.setColor(requiredText(line.getColor(), "Yarn color is required."));
            yarn.setYarnSize(requiredText(line.getYarnSize(), "Yarn size is required."));
            if (line.getRequiredKg() == null || line.getRequiredKg().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Yarn required kg is required.");
            }
            yarn.setRequiredKg(line.getRequiredKg());
            paavuYarnRepository.save(yarn);
        }

        rollEventService.logPaavuEvent(
                RollEventService.PAAVU_CREATED,
                paavu.getPaavuCode(),
                paavu.getId(),
                "Paavu " + paavu.getPaavuCode() + " created for " + paavu.getCustomerName()
                        + " — weft " + paavu.getWeftDesignNumber()
                        + ", dobby " + paavu.getDobbyDesignNumber()
                        + ", " + paavu.getRequiredWovenMeters() + " m required");
        log.info("Paavu created: {} for {}", paavu.getPaavuCode(), paavu.getCustomerName());
        return getDetail(paavu.getId());
    }

    @Transactional
    public YarnReceipt addReceipt(Long paavuId, YarnReceiptRequest request) {
        Paavu paavu = paavuRepository.findById(paavuId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paavu not found."));
        if (request.getKgReceived() == null || request.getKgReceived().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kg received is required.");
        }

        YarnReceipt receipt = new YarnReceipt();
        receipt.setPaavuId(paavuId);
        receipt.setReceivedOn(request.getReceivedOn() == null ? LocalDate.now() : request.getReceivedOn());
        receipt.setKgReceived(request.getKgReceived());
        receipt.setExtraKg(request.getExtraKg() == null ? BigDecimal.ZERO : request.getExtraKg());
        receipt.setNotes(request.getNotes());
        YarnReceipt saved = yarnReceiptRepository.save(receipt);

        rollEventService.logPaavuEvent(
                RollEventService.YARN_RECEIVED,
                paavu.getPaavuCode(),
                paavu.getId(),
                "Yarn received for " + paavu.getPaavuCode() + " — "
                        + saved.getKgReceived() + " kg"
                        + (saved.getExtraKg().compareTo(BigDecimal.ZERO) > 0
                        ? " (+" + saved.getExtraKg() + " kg extra)"
                        : ""));
        log.info("Yarn receipt for {}: {} kg extra {}", paavu.getPaavuCode(), saved.getKgReceived(), saved.getExtraKg());
        return saved;
    }

    public PaavuSummaryResponse toSummary(Paavu paavu) {
        PaavuSummaryResponse summary = new PaavuSummaryResponse();
        copySummary(paavu, summary);
        return summary;
    }

    public static String formatPaavuCode(long id) {
        return String.format("PAAVU-%03d", id);
    }

    private void copySummary(Paavu paavu, PaavuSummaryResponse summary) {
        List<PaavuYarn> yarns = paavuYarnRepository.findByPaavuIdOrderByIdAsc(paavu.getId());
        List<YarnReceipt> receipts = yarnReceiptRepository.findByPaavuIdOrderByReceivedOnDescIdDesc(paavu.getId());

        summary.setId(paavu.getId());
        summary.setPaavuCode(paavu.getPaavuCode());
        summary.setCustomerId(paavu.getCustomerId());
        summary.setCustomerName(paavu.getCustomerName());
        summary.setWeftDesignNumber(paavu.getWeftDesignNumber());
        summary.setDobbyDesignNumber(paavu.getDobbyDesignNumber());
        summary.setClothImageUrl(paavu.getClothImageUrl());
        summary.setWeftImageUrl(paavu.getWeftImageUrl());
        summary.setDobbyImageUrl(paavu.getDobbyImageUrl());
        summary.setOrderMeters(paavu.getOrderMeters());
        summary.setRequiredWovenMeters(paavu.getRequiredWovenMeters());
        summary.setWovenMeters(rollRepository.sumMetersByPaavuId(paavu.getId()));
        summary.setRequiredYarnKg(yarns.stream()
                .map(PaavuYarn::getRequiredKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setReceivedYarnKg(receipts.stream()
                .map(YarnReceipt::getKgReceived)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setExtraYarnKg(receipts.stream()
                .map(YarnReceipt::getExtraKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setStatus(paavu.getStatus());
        summary.setCreatedAt(paavu.getCreatedAt());
        summary.setLoadedLoomNumber(loomRepository.findByCurrentPaavuId(paavu.getId())
                .map(Loom::getLoomNumber)
                .orElse(null));
    }

    private ClothChoice resolveCloth(Long imageId, String designNumber, String role) {
        if (imageId != null) {
            ClothImage image = clothImageService.require(imageId);
            return new ClothChoice("CLOTH-" + image.getId(), image.getImageUrl());
        }
        if (StringUtils.hasText(designNumber)) {
            Design design = designRepository.findById(designNumber.trim())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, role + " cloth image not found."));
            return new ClothChoice(design.getDesignNumber(), design.getImageUrl());
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Add or tap the " + role.toLowerCase() + " cloth photo.");
    }

    private record ClothChoice(String designNumber, String imageUrl) {
    }

    private String requiredText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private long nextPaavuId() {
        PaavuIdSequence sequence = paavuIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Paavu ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        paavuIdSequenceRepository.save(sequence);
        return value;
    }
}
