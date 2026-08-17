package com.skytex.controller;

import com.skytex.logging.AppLogEntry;
import com.skytex.service.AppLogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppLogController.class)
class AppLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppLogService appLogService;

    @Test
    void getAppLogs_returnsPaginatedEntries() throws Exception {
        AppLogEntry entry = new AppLogEntry(
                1L,
                Instant.parse("2026-06-13T10:00:00Z"),
                "INFO",
                "com.skytex.service.RollService",
                "Roll created: ROLL-001",
                null);

        AppLogsPageResponse page = new AppLogsPageResponse(List.of(entry), 0, 20, 1, 1);

        when(appLogService.search(isNull(), isNull(), isNull(), isNull(), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/api/app-logs").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].level").value("INFO"))
                .andExpect(jsonPath("$.content[0].logger").value("com.skytex.service.RollService"))
                .andExpect(jsonPath("$.content[0].message").value("Roll created: ROLL-001"))
                .andExpect(jsonPath("$.total_elements").value(1));
    }

    @Test
    void getAppLogs_withFilters_passesParametersToService() throws Exception {
        AppLogsPageResponse page = new AppLogsPageResponse(List.of(), 0, 20, 0, 0);

        when(appLogService.search(
                eq("ERROR"),
                any(),
                any(),
                eq("failed"),
                eq(0),
                eq(10)))
                .thenReturn(page);

        mockMvc.perform(get("/api/app-logs")
                        .param("level", "ERROR")
                        .param("date_from", "2026-06-01")
                        .param("date_to", "2026-06-13")
                        .param("search", "failed")
                        .param("size", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_elements").value(0));
    }
}
