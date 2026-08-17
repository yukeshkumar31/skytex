package com.skytex.controller;

import com.skytex.service.DeliveryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeliveryController.class)
class DeliveryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeliveryService deliveryService;

    @Test
    void create_returnsChallanGroupedByDesign() throws Exception {
        when(deliveryService.create(any(CreateDeliveryRequest.class))).thenReturn(sampleChallan());

        mockMvc.perform(post("/api/deliveries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"roll_ids":["ROLL-001","ROLL-002","ROLL-003"],"notes":"Store pickup"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.challan_no").value("DC-001"))
                .andExpect(jsonPath("$.customer_name").value("Southern Textiles"))
                .andExpect(jsonPath("$.total_rolls").value(3))
                .andExpect(jsonPath("$.total_meters").value(330.50))
                .andExpect(jsonPath("$.lines[0].design_number").value("DSG-101"))
                .andExpect(jsonPath("$.lines[0].roll_count").value(2))
                .andExpect(jsonPath("$.lines[0].total_meters").value(235.50));
    }

    @Test
    void list_returnsChallans() throws Exception {
        when(deliveryService.list()).thenReturn(List.of(sampleChallan()));

        mockMvc.perform(get("/api/deliveries").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].challan_no").value("DC-001"));
    }

    @Test
    void get_returnsChallan() throws Exception {
        when(deliveryService.getByChallanNo("DC-001")).thenReturn(sampleChallan());

        mockMvc.perform(get("/api/deliveries/DC-001").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(2));
    }

    private DeliveryChallanResponse sampleChallan() {
        DeliveryLineResponse floral = new DeliveryLineResponse();
        floral.setDesignNumber("DSG-101");
        floral.setRollCount(2);
        floral.setTotalMeters(new BigDecimal("235.50"));
        floral.setRollIds(List.of("ROLL-001", "ROLL-002"));

        DeliveryLineResponse stripe = new DeliveryLineResponse();
        stripe.setDesignNumber("DSG-102");
        stripe.setRollCount(1);
        stripe.setTotalMeters(new BigDecimal("95.00"));
        stripe.setRollIds(List.of("ROLL-003"));

        DeliveryChallanResponse challan = new DeliveryChallanResponse();
        challan.setId(1L);
        challan.setChallanNo("DC-001");
        challan.setCustomerId(1L);
        challan.setCustomerName("Southern Textiles");
        challan.setCreatedAt(Instant.parse("2026-08-13T10:00:00Z"));
        challan.setTotalRolls(3);
        challan.setTotalMeters(new BigDecimal("330.50"));
        challan.setLines(List.of(floral, stripe));
        return challan;
    }
}
