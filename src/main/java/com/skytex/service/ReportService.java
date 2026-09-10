package com.skytex.service;

import com.skytex.controller.BillingReportResponse;
import com.skytex.controller.DeliveryReportResponse;
import com.skytex.controller.LoomReportResponse;
import com.skytex.controller.OverviewReportResponse;
import com.skytex.controller.PaavuProgressReportResponse;
import com.skytex.controller.ProductionReportResponse;
import com.skytex.controller.ShiftReportResponse;
import com.skytex.entity.Bill;
import com.skytex.entity.BillLine;
import com.skytex.entity.Delivery;
import com.skytex.entity.DeliveryRoll;
import com.skytex.entity.Employee;
import com.skytex.entity.EmployeeShift;
import com.skytex.entity.EmployeeShiftLoom;
import com.skytex.entity.Loom;
import com.skytex.entity.LoomAssignment;
import com.skytex.entity.Paavu;
import com.skytex.entity.PaavuCut;
import com.skytex.entity.Roll;
import com.skytex.entity.RollEvent;
import com.skytex.repository.BillLineRepository;
import com.skytex.repository.BillPaymentRepository;
import com.skytex.repository.BillRepository;
import com.skytex.repository.DeliveryRepository;
import com.skytex.repository.DeliveryRollRepository;
import com.skytex.repository.EmployeeRepository;
import com.skytex.repository.EmployeeShiftLoomRepository;
import com.skytex.repository.EmployeeShiftRepository;
import com.skytex.repository.LoomAssignmentRepository;
import com.skytex.repository.LoomRepository;
import com.skytex.repository.PaavuCutRepository;
import com.skytex.repository.PaavuRepository;
import com.skytex.repository.RollEventRepository;
import com.skytex.repository.RollRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final RollEventRepository rollEventRepository;
    private final RollRepository rollRepository;
    private final PaavuRepository paavuRepository;
    private final PaavuCutRepository paavuCutRepository;
    private final DeliveryRepository deliveryRepository;
    private final DeliveryRollRepository deliveryRollRepository;
    private final BillRepository billRepository;
    private final BillLineRepository billLineRepository;
    private final BillPaymentRepository billPaymentRepository;
    private final LoomRepository loomRepository;
    private final LoomAssignmentRepository loomAssignmentRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeShiftRepository shiftRepository;
    private final EmployeeShiftLoomRepository shiftLoomRepository;

    public ReportService(
            RollEventRepository rollEventRepository,
            RollRepository rollRepository,
            PaavuRepository paavuRepository,
            PaavuCutRepository paavuCutRepository,
            DeliveryRepository deliveryRepository,
            DeliveryRollRepository deliveryRollRepository,
            BillRepository billRepository,
            BillLineRepository billLineRepository,
            BillPaymentRepository billPaymentRepository,
            LoomRepository loomRepository,
            LoomAssignmentRepository loomAssignmentRepository,
            EmployeeRepository employeeRepository,
            EmployeeShiftRepository shiftRepository,
            EmployeeShiftLoomRepository shiftLoomRepository) {
        this.rollEventRepository = rollEventRepository;
        this.rollRepository = rollRepository;
        this.paavuRepository = paavuRepository;
        this.paavuCutRepository = paavuCutRepository;
        this.deliveryRepository = deliveryRepository;
        this.deliveryRollRepository = deliveryRollRepository;
        this.billRepository = billRepository;
        this.billLineRepository = billLineRepository;
        this.billPaymentRepository = billPaymentRepository;
        this.loomRepository = loomRepository;
        this.loomAssignmentRepository = loomAssignmentRepository;
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
        this.shiftLoomRepository = shiftLoomRepository;
    }

    public OverviewReportResponse overview(LocalDate from, LocalDate to) {
        DateRange range = requireRange(from, to);
        OverviewReportResponse response = new OverviewReportResponse();
        response.setFrom(range.from());
        response.setTo(range.to());

        List<Loom> looms = loomRepository.findAll();
        int loaded = (int) looms.stream().filter(loom -> loom.getCurrentPaavuId() != null).count();
        response.setLoomCount(looms.size());
        response.setLoomsLoaded(loaded);
        response.setLoomsIdle(looms.size() - loaded);

        List<Paavu> paavus = paavuRepository.findAllByOrderByCreatedAtDesc();
        response.setOpenPaavuCount((int) paavus.stream()
                .filter(paavu -> !Paavu.COMPLETED.equals(paavu.getStatus()))
                .count());
        response.setOnLoomPaavuCount((int) paavus.stream()
                .filter(paavu -> Paavu.isOnLoom(paavu.getStatus()))
                .count());

        ProductionSnapshot production = productionSnapshot(range);
        response.setProducedMeters(production.totalMeters());
        response.setProducedRolls(production.totalRolls());

        DeliverySnapshot delivery = deliverySnapshot(range);
        response.setDeliveredMeters(delivery.totalMeters());
        response.setDeliveryChallans(delivery.challanCount());

        List<PaavuCut> cuts = paavuCutRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(
                range.startInstant(), range.endInstant());
        BigDecimal cutMeters = BigDecimal.ZERO;
        BigDecimal cutCost = BigDecimal.ZERO;
        for (PaavuCut cut : cuts) {
            cutMeters = cutMeters.add(nullSafe(cut.getMeters()));
            cutCost = cutCost.add(nullSafe(cut.getCutCost()));
        }
        response.setCutMeters(cutMeters);
        response.setCutCost(cutCost);

        BillingSnapshot billing = billingSnapshot(range);
        response.setBilledAmount(billing.totalAmount());
        response.setPaidAmount(billing.paidAmount());
        response.setBalanceDue(billing.balanceDue());

        List<EmployeeShift> shifts = shiftRepository
                .findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(range.from(), range.to());
        BigDecimal shiftHours = shifts.stream()
                .map(shift -> EmployeeShiftService.hoursBetween(shift.getStartTime(), shift.getEndTime()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        response.setShiftCount(shifts.size());
        response.setShiftHours(shiftHours);
        response.setEmployeesOnShift((int) shifts.stream().map(EmployeeShift::getEmployeeId).distinct().count());
        return response;
    }

    public ProductionReportResponse production(LocalDate from, LocalDate to) {
        DateRange range = requireRange(from, to);
        ProductionSnapshot snapshot = productionSnapshot(range);

        ProductionReportResponse response = new ProductionReportResponse();
        response.setFrom(range.from());
        response.setTo(range.to());
        response.setTotalMeters(snapshot.totalMeters());
        response.setTotalRolls(snapshot.totalRolls());
        response.setRolls(snapshot.rolls());
        response.setByDay(toDailyRows(snapshot.rolls()));
        response.setByLoom(toGroupRows(snapshot.rolls(), roll -> blank(roll.getLoomNumber(), "Unassigned")));
        response.setByCustomer(toGroupRows(snapshot.rolls(), roll -> blank(roll.getCustomerName(), "Unknown")));
        response.setByDesign(toGroupRows(snapshot.rolls(), roll -> blank(roll.getDesignNumber(), "Unknown")));
        return response;
    }

    public PaavuProgressReportResponse paavuProgress() {
        PaavuProgressReportResponse response = new PaavuProgressReportResponse();
        List<Paavu> paavus = paavuRepository.findAllByOrderByCreatedAtDesc();
        Map<String, Integer> statusCounts = new LinkedHashMap<>();
        for (String status : Paavu.ALL) {
            statusCounts.put(status, 0);
        }

        BigDecimal ordered = BigDecimal.ZERO;
        BigDecimal produced = BigDecimal.ZERO;
        BigDecimal delivered = BigDecimal.ZERO;
        BigDecimal cut = BigDecimal.ZERO;
        BigDecimal billable = BigDecimal.ZERO;
        List<PaavuProgressReportResponse.PaavuRow> rows = new ArrayList<>();

        for (Paavu paavu : paavus) {
            statusCounts.merge(paavu.getStatus(), 1, Integer::sum);
            BigDecimal producedMeters = nullSafe(rollRepository.sumMetersByPaavuId(paavu.getId()));
            BigDecimal deliveredMeters = nullSafe(rollRepository.sumDeliveredMetersByPaavuId(paavu.getId()));
            BigDecimal cutMeters = nullSafe(paavuCutRepository.sumMetersByPaavuId(paavu.getId()));
            BigDecimal billableMeters = producedMeters.subtract(cutMeters).max(BigDecimal.ZERO);

            ordered = ordered.add(nullSafe(paavu.getOrderMeters()));
            produced = produced.add(producedMeters);
            delivered = delivered.add(deliveredMeters);
            cut = cut.add(cutMeters);
            billable = billable.add(billableMeters);

            PaavuProgressReportResponse.PaavuRow row = new PaavuProgressReportResponse.PaavuRow();
            row.setPaavuId(paavu.getId());
            row.setPaavuCode(paavu.getPaavuCode());
            row.setCustomerName(paavu.getCustomerName());
            row.setStatus(paavu.getStatus());
            row.setWeftDesignNumber(paavu.getWeftDesignNumber());
            row.setDobbyDesignNumber(paavu.getDobbyDesignNumber());
            row.setOrderedMeters(nullSafe(paavu.getOrderMeters()));
            row.setProducedMeters(producedMeters);
            row.setDeliveredMeters(deliveredMeters);
            row.setCutMeters(cutMeters);
            row.setBillableMeters(billableMeters);
            row.setRollCount(rollRepository.countByPaavuId(paavu.getId()));
            rows.add(row);
        }

        List<PaavuProgressReportResponse.StatusCount> byStatus = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            if (entry.getValue() == 0) {
                continue;
            }
            PaavuProgressReportResponse.StatusCount count = new PaavuProgressReportResponse.StatusCount();
            count.setStatus(entry.getKey());
            count.setCount(entry.getValue());
            byStatus.add(count);
        }

        response.setTotalPaavus(paavus.size());
        response.setTotalOrderedMeters(ordered);
        response.setTotalProducedMeters(produced);
        response.setTotalDeliveredMeters(delivered);
        response.setTotalCutMeters(cut);
        response.setTotalBillableMeters(billable);
        response.setByStatus(byStatus);
        response.setRows(rows);
        return response;
    }

    public DeliveryReportResponse deliveries(LocalDate from, LocalDate to) {
        DateRange range = requireRange(from, to);
        DeliverySnapshot snapshot = deliverySnapshot(range);

        DeliveryReportResponse response = new DeliveryReportResponse();
        response.setFrom(range.from());
        response.setTo(range.to());
        response.setChallanCount(snapshot.challanCount());
        response.setTotalRolls(snapshot.totalRolls());
        response.setTotalMeters(snapshot.totalMeters());
        response.setChallans(snapshot.challans());

        Map<String, DeliveryReportResponse.GroupRow> byCustomer = new LinkedHashMap<>();
        for (DeliveryReportResponse.ChallanRow challan : snapshot.challans()) {
            DeliveryReportResponse.GroupRow group = byCustomer.computeIfAbsent(challan.getCustomerName(), name -> {
                DeliveryReportResponse.GroupRow row = new DeliveryReportResponse.GroupRow();
                row.setCustomerName(name);
                return row;
            });
            group.setChallanCount(group.getChallanCount() + 1);
            group.setRollCount(group.getRollCount() + challan.getRollCount());
            group.setMeters(group.getMeters().add(challan.getMeters()));
        }
        response.setByCustomer(new ArrayList<>(byCustomer.values()));
        return response;
    }

    public BillingReportResponse billing(LocalDate from, LocalDate to) {
        DateRange range = requireRange(from, to);
        BillingSnapshot snapshot = billingSnapshot(range);

        BillingReportResponse response = new BillingReportResponse();
        response.setFrom(range.from());
        response.setTo(range.to());
        response.setBillCount(snapshot.bills().size());
        response.setTotalAmount(snapshot.totalAmount());
        response.setPaidAmount(snapshot.paidAmount());
        response.setBalanceDue(snapshot.balanceDue());
        response.setBills(snapshot.bills());

        Map<String, BillingReportResponse.StatusCount> byStatus = new LinkedHashMap<>();
        Map<String, BillingReportResponse.CustomerRow> byCustomer = new LinkedHashMap<>();
        for (BillingReportResponse.BillRow bill : snapshot.bills()) {
            BillingReportResponse.StatusCount status = byStatus.computeIfAbsent(bill.getStatus(), key -> {
                BillingReportResponse.StatusCount row = new BillingReportResponse.StatusCount();
                row.setStatus(key);
                return row;
            });
            status.setCount(status.getCount() + 1);
            status.setAmount(status.getAmount().add(bill.getTotalAmount()));

            BillingReportResponse.CustomerRow customer = byCustomer.computeIfAbsent(bill.getCustomerName(), name -> {
                BillingReportResponse.CustomerRow row = new BillingReportResponse.CustomerRow();
                row.setCustomerName(name);
                return row;
            });
            customer.setBillCount(customer.getBillCount() + 1);
            customer.setTotalAmount(customer.getTotalAmount().add(bill.getTotalAmount()));
            customer.setPaidAmount(customer.getPaidAmount().add(bill.getPaidAmount()));
            customer.setBalanceDue(customer.getBalanceDue().add(bill.getBalanceDue()));
        }
        response.setByStatus(new ArrayList<>(byStatus.values()));
        response.setByCustomer(new ArrayList<>(byCustomer.values()));
        return response;
    }

    public ShiftReportResponse shifts(LocalDate from, LocalDate to) {
        DateRange range = requireRange(from, to);
        List<EmployeeShift> rows = shiftRepository
                .findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(range.from(), range.to());
        Map<Long, Employee> employees = employeeRepository.findAll().stream()
                .collect(Collectors.toMap(Employee::getId, employee -> employee));
        Map<Long, List<String>> loomsByShift = rows.isEmpty()
                ? Map.of()
                : shiftLoomRepository.findByShiftIdInOrderByLoomNumberAsc(
                                rows.stream().map(EmployeeShift::getId).toList())
                        .stream()
                        .collect(Collectors.groupingBy(
                                EmployeeShiftLoom::getShiftId,
                                Collectors.mapping(EmployeeShiftLoom::getLoomNumber, Collectors.toList())));

        Map<Long, ShiftReportResponse.EmployeeRow> byEmployee = new LinkedHashMap<>();
        BigDecimal totalHours = BigDecimal.ZERO;

        for (EmployeeShift shift : rows) {
            BigDecimal hours = EmployeeShiftService.hoursBetween(shift.getStartTime(), shift.getEndTime());
            totalHours = totalHours.add(hours);

            ShiftReportResponse.EmployeeRow employeeRow = byEmployee.computeIfAbsent(shift.getEmployeeId(), id -> {
                ShiftReportResponse.EmployeeRow row = new ShiftReportResponse.EmployeeRow();
                Employee employee = employees.get(id);
                row.setEmployeeId(id);
                row.setEmployeeCode(employee != null ? employee.getEmployeeCode() : "EMP-?");
                row.setEmployeeName(employee != null ? employee.getName() : "Unknown");
                row.setRole(employee != null ? employee.getRole() : null);
                return row;
            });
            employeeRow.setShiftCount(employeeRow.getShiftCount() + 1);
            employeeRow.setHoursWorked(employeeRow.getHoursWorked().add(hours));
            for (String loom : loomsByShift.getOrDefault(shift.getId(), List.of())) {
                if (!employeeRow.getLooms().contains(loom)) {
                    employeeRow.getLooms().add(loom);
                }
            }
        }

        List<ShiftReportResponse.EmployeeRow> employeeRows = new ArrayList<>(byEmployee.values());
        employeeRows.sort(Comparator.comparing(ShiftReportResponse.EmployeeRow::getEmployeeName));

        ShiftReportResponse response = new ShiftReportResponse();
        response.setFrom(range.from());
        response.setTo(range.to());
        response.setShiftCount(rows.size());
        response.setTotalHours(totalHours);
        response.setEmployeesWithShifts(employeeRows.size());
        response.setByEmployee(employeeRows);
        return response;
    }

    public LoomReportResponse looms(LocalDate from, LocalDate to) {
        DateRange range = requireRange(from, to);
        Instant periodStart = range.startInstant();
        Instant periodEnd = range.endInstant();

        List<Loom> looms = loomRepository.findAll();
        Map<Long, Paavu> paavuById = paavuRepository.findAll().stream()
                .collect(Collectors.toMap(Paavu::getId, paavu -> paavu));
        List<LoomAssignment> assignments = loomAssignmentRepository.findAllByOrderByStartedAtDesc();

        List<LoomReportResponse.LoomRow> rows = new ArrayList<>();
        int loaded = 0;
        for (Loom loom : looms) {
            LoomReportResponse.LoomRow row = new LoomReportResponse.LoomRow();
            row.setLoomNumber(loom.getLoomNumber());
            row.setName(loom.getName());
            boolean isLoaded = loom.getCurrentPaavuId() != null;
            row.setLoaded(isLoaded);
            if (isLoaded) {
                loaded++;
                Paavu paavu = paavuById.get(loom.getCurrentPaavuId());
                if (paavu != null) {
                    row.setCurrentPaavuCode(paavu.getPaavuCode());
                    row.setCurrentCustomerName(paavu.getCustomerName());
                    row.setCurrentStatus(paavu.getStatus());
                }
            }

            long seconds = 0;
            long assignmentCount = 0;
            Instant lastStarted = null;
            Instant lastEnded = null;
            for (LoomAssignment assignment : assignments) {
                if (!Objects.equals(assignment.getLoomNumber(), loom.getLoomNumber())) {
                    continue;
                }
                Instant start = assignment.getStartedAt();
                Instant end = assignment.getEndedAt() != null ? assignment.getEndedAt() : Instant.now();
                if (end.isBefore(periodStart) || start.isAfter(periodEnd)) {
                    continue;
                }
                Instant overlapStart = start.isBefore(periodStart) ? periodStart : start;
                Instant overlapEnd = end.isAfter(periodEnd) ? periodEnd : end;
                if (overlapEnd.isAfter(overlapStart)) {
                    seconds += Duration.between(overlapStart, overlapEnd).getSeconds();
                    assignmentCount++;
                }
                if (lastStarted == null || start.isAfter(lastStarted)) {
                    lastStarted = start;
                    lastEnded = assignment.getEndedAt();
                }
            }
            row.setAssignmentCount(assignmentCount);
            row.setHoursLoaded(BigDecimal.valueOf(seconds)
                    .divide(BigDecimal.valueOf(3600), 2, RoundingMode.HALF_UP));
            row.setLastStartedAt(lastStarted);
            row.setLastEndedAt(lastEnded);
            rows.add(row);
        }
        rows.sort(Comparator.comparing(LoomReportResponse.LoomRow::getLoomNumber));

        LoomReportResponse response = new LoomReportResponse();
        response.setFrom(range.from());
        response.setTo(range.to());
        response.setLoomCount(looms.size());
        response.setLoadedCount(loaded);
        response.setIdleCount(looms.size() - loaded);
        response.setLooms(rows);
        return response;
    }

    private ProductionSnapshot productionSnapshot(DateRange range) {
        List<RollEvent> events = rollEventRepository.findByEventTypeAndCreatedAtBetweenOrderByCreatedAtAsc(
                RollEventService.PRODUCTION_CREATED, range.startInstant(), range.endInstant());
        Set<String> rollIds = events.stream().map(RollEvent::getRollId).collect(Collectors.toSet());
        Map<String, Roll> rollsById = rollRepository.findByRollIdIn(rollIds).stream()
                .collect(Collectors.toMap(Roll::getRollId, roll -> roll));

        List<ProductionReportResponse.RollRow> rows = new ArrayList<>();
        BigDecimal totalMeters = BigDecimal.ZERO;
        for (RollEvent event : events) {
            Roll roll = rollsById.get(event.getRollId());
            BigDecimal meters = roll != null ? nullSafe(roll.getMeters()) : nullSafe(event.getMeters());
            totalMeters = totalMeters.add(meters);

            ProductionReportResponse.RollRow row = new ProductionReportResponse.RollRow();
            row.setRollId(event.getRollId());
            row.setProducedOn(event.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate());
            row.setMeters(meters);
            if (roll != null) {
                row.setLoomNumber(roll.getLoomNumber());
                row.setCustomerName(roll.getCustomerName());
                row.setDesignNumber(roll.getDesignNumber());
                row.setStatus(roll.getStatus());
                row.setFirstPiece(roll.isFirstPiece());
            } else {
                row.setStatus(event.getStatus());
            }
            rows.add(row);
        }
        return new ProductionSnapshot(totalMeters, rows.size(), rows);
    }

    private DeliverySnapshot deliverySnapshot(DateRange range) {
        List<Delivery> deliveries = deliveryRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(
                range.startInstant(), range.endInstant());
        List<DeliveryReportResponse.ChallanRow> challans = new ArrayList<>();
        BigDecimal totalMeters = BigDecimal.ZERO;
        int totalRolls = 0;

        for (Delivery delivery : deliveries) {
            List<DeliveryRoll> deliveryRolls = deliveryRollRepository.findByDeliveryIdOrderByIdAsc(delivery.getId());
            List<String> rollIds = deliveryRolls.stream().map(DeliveryRoll::getRollId).toList();
            List<Roll> rolls = rollRepository.findByRollIdIn(rollIds);
            BigDecimal meters = rolls.stream()
                    .map(roll -> nullSafe(roll.getMeters()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            DeliveryReportResponse.ChallanRow row = new DeliveryReportResponse.ChallanRow();
            row.setChallanNo(delivery.getChallanNo());
            row.setCustomerName(delivery.getCustomerName());
            row.setCreatedAt(delivery.getCreatedAt());
            row.setRollCount(rolls.size());
            row.setMeters(meters);
            challans.add(row);

            totalMeters = totalMeters.add(meters);
            totalRolls += rolls.size();
        }
        return new DeliverySnapshot(deliveries.size(), totalRolls, totalMeters, challans);
    }

    private BillingSnapshot billingSnapshot(DateRange range) {
        List<Bill> bills = billRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(
                range.startInstant(), range.endInstant());
        List<BillingReportResponse.BillRow> rows = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal paidAmount = BigDecimal.ZERO;
        BigDecimal balanceDue = BigDecimal.ZERO;

        for (Bill bill : bills) {
            List<BillLine> lines = billLineRepository.findByBillIdOrderByIdAsc(bill.getId());
            BigDecimal amount = lines.stream()
                    .map(line -> nullSafe(line.getLineAmount()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal paid = nullSafe(billPaymentRepository.sumAmountByBillId(bill.getId()));
            BigDecimal balance = amount.subtract(paid);

            BillingReportResponse.BillRow row = new BillingReportResponse.BillRow();
            row.setBillNo(bill.getBillNo());
            row.setCustomerName(bill.getCustomerName());
            row.setStatus(bill.getStatus());
            row.setCreatedAt(bill.getCreatedAt());
            row.setIssuedAt(bill.getIssuedAt());
            row.setTotalAmount(amount);
            row.setPaidAmount(paid);
            row.setBalanceDue(balance);
            rows.add(row);

            totalAmount = totalAmount.add(amount);
            paidAmount = paidAmount.add(paid);
            balanceDue = balanceDue.add(balance);
        }
        return new BillingSnapshot(totalAmount, paidAmount, balanceDue, rows);
    }

    private List<ProductionReportResponse.DailyRow> toDailyRows(List<ProductionReportResponse.RollRow> rolls) {
        Map<LocalDate, ProductionReportResponse.DailyRow> byDay = new LinkedHashMap<>();
        for (ProductionReportResponse.RollRow roll : rolls) {
            ProductionReportResponse.DailyRow row = byDay.computeIfAbsent(roll.getProducedOn(), date -> {
                ProductionReportResponse.DailyRow daily = new ProductionReportResponse.DailyRow();
                daily.setDate(date);
                return daily;
            });
            row.setRollCount(row.getRollCount() + 1);
            row.setMeters(row.getMeters().add(nullSafe(roll.getMeters())));
        }
        return new ArrayList<>(byDay.values());
    }

    private List<ProductionReportResponse.GroupRow> toGroupRows(
            List<ProductionReportResponse.RollRow> rolls,
            java.util.function.Function<ProductionReportResponse.RollRow, String> keyFn) {
        Map<String, ProductionReportResponse.GroupRow> groups = new HashMap<>();
        for (ProductionReportResponse.RollRow roll : rolls) {
            String key = keyFn.apply(roll);
            ProductionReportResponse.GroupRow row = groups.computeIfAbsent(key, value -> {
                ProductionReportResponse.GroupRow group = new ProductionReportResponse.GroupRow();
                group.setKey(value);
                group.setLabel(value);
                return group;
            });
            row.setRollCount(row.getRollCount() + 1);
            row.setMeters(row.getMeters().add(nullSafe(roll.getMeters())));
        }
        return groups.values().stream()
                .sorted(Comparator.comparing(ProductionReportResponse.GroupRow::getMeters).reversed())
                .toList();
    }

    private DateRange requireRange(LocalDate from, LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now(ZoneOffset.UTC);
        LocalDate start = from != null ? from : end.minusDays(29);
        if (start.isAfter(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from must be on or before to.");
        }
        return new DateRange(start, end);
    }

    private static BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private static String blank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private record DateRange(LocalDate from, LocalDate to) {
        Instant startInstant() {
            return from.atStartOfDay().toInstant(ZoneOffset.UTC);
        }

        Instant endInstant() {
            return to.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        }
    }

    private record ProductionSnapshot(
            BigDecimal totalMeters, int totalRolls, List<ProductionReportResponse.RollRow> rolls) {
    }

    private record DeliverySnapshot(
            int challanCount,
            int totalRolls,
            BigDecimal totalMeters,
            List<DeliveryReportResponse.ChallanRow> challans) {
    }

    private record BillingSnapshot(
            BigDecimal totalAmount,
            BigDecimal paidAmount,
            BigDecimal balanceDue,
            List<BillingReportResponse.BillRow> bills) {
    }
}
