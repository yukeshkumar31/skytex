package com.skytex.service;

import com.skytex.controller.CreateDeliveryRequest;
import com.skytex.controller.DeliveryChallanResponse;
import com.skytex.controller.DeliveryLineResponse;
import com.skytex.entity.Delivery;
import com.skytex.entity.DeliveryIdSequence;
import com.skytex.entity.DeliveryRoll;
import com.skytex.entity.Roll;
import com.skytex.repository.DeliveryIdSequenceRepository;
import com.skytex.repository.DeliveryRepository;
import com.skytex.repository.DeliveryRollRepository;
import com.skytex.repository.RollRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DeliveryService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryService.class);

    private final DeliveryRepository deliveryRepository;
    private final DeliveryRollRepository deliveryRollRepository;
    private final DeliveryIdSequenceRepository deliveryIdSequenceRepository;
    private final RollRepository rollRepository;
    private final RollEventService rollEventService;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            DeliveryRollRepository deliveryRollRepository,
            DeliveryIdSequenceRepository deliveryIdSequenceRepository,
            RollRepository rollRepository,
            RollEventService rollEventService) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryRollRepository = deliveryRollRepository;
        this.deliveryIdSequenceRepository = deliveryIdSequenceRepository;
        this.rollRepository = rollRepository;
        this.rollEventService = rollEventService;
    }

    public List<DeliveryChallanResponse> list() {
        return deliveryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toChallan)
                .toList();
    }

    public DeliveryChallanResponse getByChallanNo(String challanNo) {
        Delivery delivery = deliveryRepository.findByChallanNo(challanNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Delivery challan not found."));
        return toChallan(delivery);
    }

    @Transactional
    public DeliveryChallanResponse create(CreateDeliveryRequest request) {
        List<String> requestedIds = request.getRollIds() == null ? List.of() : request.getRollIds().stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
        if (requestedIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select at least one roll to deliver.");
        }

        List<Roll> rolls = rollRepository.findByRollIdIn(requestedIds);
        Map<String, Roll> byId = rolls.stream().collect(Collectors.toMap(Roll::getRollId, roll -> roll));
        List<String> missing = requestedIds.stream().filter(id -> !byId.containsKey(id)).toList();
        if (!missing.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Roll not found: " + String.join(", ", missing));
        }

        List<Roll> ordered = requestedIds.stream().map(byId::get).toList();
        for (Roll roll : ordered) {
            if (!"PRODUCED".equalsIgnoreCase(roll.getStatus())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        roll.getRollId() + " is already " + roll.getStatus() + ".");
            }
        }

        Long customerId = ordered.getFirst().getCustomerId();
        String customerName = ordered.getFirst().getCustomerName();
        boolean mixedCustomer = ordered.stream().anyMatch(roll -> !Objects.equals(customerId, roll.getCustomerId()));
        if (mixedCustomer) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One challan can only include rolls for the same customer.");
        }

        long nextId = nextDeliveryId();
        Delivery delivery = new Delivery();
        delivery.setId(nextId);
        delivery.setChallanNo(formatChallanNo(nextId));
        delivery.setCustomerId(customerId);
        delivery.setCustomerName(customerName);
        delivery.setNotes(StringUtils.hasText(request.getNotes()) ? request.getNotes().trim() : null);
        delivery.setCreatedAt(Instant.now());
        deliveryRepository.save(delivery);

        for (Roll roll : ordered) {
            DeliveryRoll link = new DeliveryRoll();
            link.setDeliveryId(delivery.getId());
            link.setRollId(roll.getRollId());
            deliveryRollRepository.save(link);

            String previous = roll.getStatus();
            roll.setStatus("DELIVERED");
            rollRepository.save(roll);
            rollEventService.logStatusUpdated(roll, previous);
        }

        rollEventService.logPaavuEvent(
                RollEventService.DELIVERY_CHALLAN,
                delivery.getChallanNo(),
                delivery.getId(),
                "Delivery challan " + delivery.getChallanNo() + " — "
                        + ordered.size() + " rolls, "
                        + ordered.stream().map(Roll::getMeters).reduce(BigDecimal.ZERO, BigDecimal::add) + " m to "
                        + customerName);
        log.info("Delivery challan {} created with {} rolls for {}", delivery.getChallanNo(), ordered.size(), customerName);
        return toChallan(delivery, ordered);
    }

    public static String formatChallanNo(long id) {
        return String.format("DC-%03d", id);
    }

    private DeliveryChallanResponse toChallan(Delivery delivery) {
        List<String> rollIds = deliveryRollRepository.findByDeliveryIdOrderByIdAsc(delivery.getId()).stream()
                .map(DeliveryRoll::getRollId)
                .toList();
        Map<String, Roll> rolls = rollRepository.findByRollIdIn(rollIds).stream()
                .collect(Collectors.toMap(Roll::getRollId, roll -> roll));
        List<Roll> ordered = rollIds.stream().map(rolls::get).filter(Objects::nonNull).toList();
        return toChallan(delivery, ordered);
    }

    private DeliveryChallanResponse toChallan(Delivery delivery, List<Roll> rolls) {
        Map<String, DeliveryLineResponse> grouped = new LinkedHashMap<>();
        for (Roll roll : rolls) {
            String design = StringUtils.hasText(roll.getDesignNumber()) ? roll.getDesignNumber() : "UNKNOWN";
            DeliveryLineResponse line = grouped.computeIfAbsent(design, key -> {
                DeliveryLineResponse created = new DeliveryLineResponse();
                created.setDesignNumber(key);
                created.setClothImageUrl(roll.getClothImageUrl());
                created.setRollCount(0);
                created.setTotalMeters(BigDecimal.ZERO);
                created.setRollIds(new ArrayList<>());
                return created;
            });
            line.setRollCount(line.getRollCount() + 1);
            line.setTotalMeters(line.getTotalMeters().add(roll.getMeters() == null ? BigDecimal.ZERO : roll.getMeters()));
            line.getRollIds().add(roll.getRollId());
            if (!StringUtils.hasText(line.getClothImageUrl()) && StringUtils.hasText(roll.getClothImageUrl())) {
                line.setClothImageUrl(roll.getClothImageUrl());
            }
        }

        List<DeliveryLineResponse> lines = grouped.values().stream()
                .sorted(Comparator.comparing(DeliveryLineResponse::getDesignNumber))
                .toList();

        DeliveryChallanResponse response = new DeliveryChallanResponse();
        response.setId(delivery.getId());
        response.setChallanNo(delivery.getChallanNo());
        response.setCustomerId(delivery.getCustomerId());
        response.setCustomerName(delivery.getCustomerName());
        response.setNotes(delivery.getNotes());
        response.setCreatedAt(delivery.getCreatedAt());
        response.setLines(lines);
        response.setTotalRolls(rolls.size());
        response.setTotalMeters(rolls.stream()
                .map(roll -> roll.getMeters() == null ? BigDecimal.ZERO : roll.getMeters())
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return response;
    }

    private long nextDeliveryId() {
        DeliveryIdSequence sequence = deliveryIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Delivery ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        deliveryIdSequenceRepository.save(sequence);
        return value;
    }
}
