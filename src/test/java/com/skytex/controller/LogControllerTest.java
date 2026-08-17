package com.skytex.controller;

import com.skytex.entity.RollEvent;
import com.skytex.service.RollEventService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LogController.class)
class LogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RollEventService rollEventService;

    @Test
    void getLogs_returnsPaginatedEvents() throws Exception {
        RollEvent event = new RollEvent();
        event.setId(1L);
        event.setRollId("ROLL-001");
        event.setEventType("PRODUCTION_CREATED");
        event.setJobId(101L);
        event.setMeters(new BigDecimal("125.50"));
        event.setStatus("PRODUCED");
        event.setMessage("Production recorded for roll ROLL-001");
        event.setCreatedAt(Instant.parse("2026-06-13T10:00:00Z"));

        LogsPageResponse page = new LogsPageResponse(List.of(event), 0, 20, 1, 1);

        when(rollEventService.search(
                isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/api/logs").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].roll_id").value("ROLL-001"))
                .andExpect(jsonPath("$.content[0].event_type").value("PRODUCTION_CREATED"))
                .andExpect(jsonPath("$.total_elements").value(1));
    }

    @Test
    void getLogs_withFilters_passesParametersToService() throws Exception {
        LogsPageResponse page = new LogsPageResponse(List.of(), 0, 20, 0, 0);

        when(rollEventService.search(
                eq("DELIVERY_CONFIRMED"),
                eq("ROLL-001"),
                eq(101L),
                eq("DELIVERED"),
                any(),
                any(),
                eq("delivery"),
                eq(0),
                eq(10)))
                .thenReturn(page);

        mockMvc.perform(get("/api/logs")
                        .param("event_type", "DELIVERY_CONFIRMED")
                        .param("roll_id", "ROLL-001")
                        .param("job_id", "101")
                        .param("status", "DELIVERED")
                        .param("date_from", "2026-06-01")
                        .param("date_to", "2026-06-13")
                        .param("search", "delivery")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_elements").value(0));
    }
}
