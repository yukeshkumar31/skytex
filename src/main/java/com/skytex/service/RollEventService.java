package com.skytex.service;

import com.skytex.controller.LogsPageResponse;
import com.skytex.entity.Roll;
import com.skytex.entity.RollEvent;
import com.skytex.repository.RollEventRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Service
public class RollEventService {

    public static final String PRODUCTION_CREATED = "PRODUCTION_CREATED";
    public static final String DELIVERY_CONFIRMED = "DELIVERY_CONFIRMED";
    public static final String DELIVERY_CHALLAN = "DELIVERY_CHALLAN";
    public static final String STATUS_UPDATED = "STATUS_UPDATED";
    public static final String PAAVU_CREATED = "PAAVU_CREATED";
    public static final String PAAVU_DELETED = "PAAVU_DELETED";
    public static final String PAAVU_STATUS = "PAAVU_STATUS";
    public static final String LOOM_DELETED = "LOOM_DELETED";
    public static final String EMPLOYEE_DELETED = "EMPLOYEE_DELETED";
    public static final String YARN_RECEIVED = "YARN_RECEIVED";
    public static final String FIRST_PIECE = "FIRST_PIECE";
    public static final String LOOM_LOADED = "LOOM_LOADED";
    public static final String LOOM_UNLOADED = "LOOM_UNLOADED";
    public static final String LOOM_CREATED = "LOOM_CREATED";
    public static final String CUSTOMER_CREATED = "CUSTOMER_CREATED";
    public static final String CUSTOMER_UPDATED = "CUSTOMER_UPDATED";
    public static final String CUSTOMER_DELETED = "CUSTOMER_DELETED";
    public static final String PAAVU_CUT = "PAAVU_CUT";
    public static final String BILL_CREATED = "BILL_CREATED";
    public static final String BILL_ISSUED = "BILL_ISSUED";
    public static final String BILL_SIGNED = "BILL_SIGNED";
    public static final String BILL_APPROVED = "BILL_APPROVED";
    public static final String BILL_PAYMENT = "BILL_PAYMENT";
    public static final String BILL_RECONCILED = "BILL_RECONCILED";
    public static final String EMPLOYEE_CREATED = "EMPLOYEE_CREATED";
    public static final String EMPLOYEE_UPDATED = "EMPLOYEE_UPDATED";
    public static final String ATTENDANCE_MARKED = "ATTENDANCE_MARKED";
    public static final String SHIFT_LOGGED = "SHIFT_LOGGED";
    public static final String SALARY_RUN_CREATED = "SALARY_RUN_CREATED";
    public static final String SALARY_FINALIZED = "SALARY_FINALIZED";

    private final RollEventRepository rollEventRepository;

    public RollEventService(RollEventRepository rollEventRepository) {
        this.rollEventRepository = rollEventRepository;
    }

    public void logProductionCreated(Roll roll) {
        RollEvent event = baseEvent(roll);
        if (roll.isFirstPiece()) {
            event.setEventType(FIRST_PIECE);
            event.setMessage(String.format(
                    "First piece %s checked — warp/weft vs design %s / %s — %.2f m on loom %s for %s",
                    roll.getRollId(),
                    roll.getWeftDesignNumber() == null ? "-" : roll.getWeftDesignNumber(),
                    roll.getDobbyDesignNumber() == null ? "-" : roll.getDobbyDesignNumber(),
                    roll.getMeters(),
                    roll.getLoomNumber() == null ? "-" : roll.getLoomNumber(),
                    roll.getCustomerName() == null ? "-" : roll.getCustomerName()));
        } else {
            event.setEventType(PRODUCTION_CREATED);
            event.setMessage(String.format(
                    "Production recorded for roll %s — %.2f m on loom %s, paavu job %d, design %s for %s",
                    roll.getRollId(),
                    roll.getMeters(),
                    roll.getLoomNumber() == null ? "-" : roll.getLoomNumber(),
                    roll.getJobId(),
                    roll.getDesignNumber() == null ? "-" : roll.getDesignNumber(),
                    roll.getCustomerName() == null ? "-" : roll.getCustomerName()));
        }
        rollEventRepository.save(event);
    }

    public void logStatusUpdated(Roll roll, String previousStatus) {
        RollEvent event = baseEvent(roll);
        if ("DELIVERED".equalsIgnoreCase(roll.getStatus())) {
            event.setEventType(DELIVERY_CONFIRMED);
            event.setMessage(String.format(
                    "Delivery confirmed for roll %s — %.2f m (job %d) to %s",
                    roll.getRollId(),
                    roll.getMeters(),
                    roll.getJobId(),
                    roll.getCustomerName() == null ? "-" : roll.getCustomerName()));
        } else {
            event.setEventType(STATUS_UPDATED);
            event.setMessage(String.format(
                    "Roll %s status changed from %s to %s",
                    roll.getRollId(),
                    previousStatus,
                    roll.getStatus()));
        }
        rollEventRepository.save(event);
    }

    public void logPaavuEvent(String eventType, String paavuCode, Long paavuId, String message) {
        RollEvent event = new RollEvent();
        event.setRollId(paavuCode);
        event.setEventType(eventType);
        event.setJobId(paavuId);
        event.setMessage(message);
        event.setCreatedAt(Instant.now());
        rollEventRepository.save(event);
    }

    public LogsPageResponse search(
            String eventType,
            String rollId,
            Long jobId,
            String status,
            LocalDate dateFrom,
            LocalDate dateTo,
            String search,
            int page,
            int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        Specification<RollEvent> spec = buildSpecification(
                eventType, rollId, jobId, status, dateFrom, dateTo, search);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<RollEvent> result = rollEventRepository.findAll(spec, pageable);

        return new LogsPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    private RollEvent baseEvent(Roll roll) {
        RollEvent event = new RollEvent();
        event.setRollId(roll.getRollId());
        event.setJobId(roll.getJobId());
        event.setMeters(roll.getMeters());
        event.setStatus(roll.getStatus());
        event.setCreatedAt(Instant.now());
        return event;
    }

    private Specification<RollEvent> buildSpecification(
            String eventType,
            String rollId,
            Long jobId,
            String status,
            LocalDate dateFrom,
            LocalDate dateTo,
            String search) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(eventType)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("eventType")),
                        eventType.trim().toUpperCase()));
            }
            if (StringUtils.hasText(rollId)) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("rollId")),
                        "%" + rollId.trim().toLowerCase() + "%"));
            }
            if (jobId != null) {
                predicates.add(criteriaBuilder.equal(root.get("jobId"), jobId));
            }
            if (StringUtils.hasText(status)) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.upper(root.get("status")),
                        status.trim().toUpperCase()));
            }
            if (dateFrom != null) {
                Instant from = dateFrom.atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), from));
            }
            if (dateTo != null) {
                Instant to = dateTo.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
                predicates.add(criteriaBuilder.lessThan(root.get("createdAt"), to));
            }
            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("rollId")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("message")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("eventType")), pattern)));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
