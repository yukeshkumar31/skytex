package com.skytex.controller;

import com.skytex.entity.YarnReceipt;
import com.skytex.service.PaavuCutService;
import com.skytex.service.PaavuService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaavuController.class)
class PaavuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaavuService paavuService;

    @MockitoBean
    private PaavuCutService paavuCutService;

    @Test
    void list_returnsPaavus() throws Exception {
        PaavuSummaryResponse summary = new PaavuSummaryResponse();
        summary.setId(1L);
        summary.setPaavuCode("PAAVU-001");
        summary.setStatus("RUNNING");
        when(paavuService.list()).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/paavus").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paavu_code").value("PAAVU-001"));
    }

    @Test
    void updateStatus_returnsUpdatedPaavu() throws Exception {
        PaavuDetailResponse detail = new PaavuDetailResponse();
        detail.setId(1L);
        detail.setPaavuCode("PAAVU-001");
        detail.setStatus("KNOTTING");
        when(paavuService.updateStatus(eq(1L), eq("KNOTTING"))).thenReturn(detail);

        mockMvc.perform(patch("/api/paavus/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"KNOTTING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("KNOTTING"));
    }

    @Test
    void create_returnsCreatedPaavu() throws Exception {
        PaavuDetailResponse detail = new PaavuDetailResponse();
        detail.setId(4L);
        detail.setPaavuCode("PAAVU-004");
        detail.setStatus("OPEN");
        when(paavuService.create(any(CreatePaavuRequest.class))).thenReturn(detail);

        mockMvc.perform(post("/api/paavus")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer_id":1,"weft_design_number":"DSG-101","dobby_design_number":"DSG-102",
                                 "order_meters":200,"required_woven_meters":180,
                                 "yarns":[{"role":"WEFT","color":"Ivory","yarn_size":"40s","required_kg":40}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paavu_code").value("PAAVU-004"));
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        doNothing().when(paavuService).delete(4L);

        mockMvc.perform(delete("/api/paavus/4"))
                .andExpect(status().isNoContent());
    }

    @Test
    void addReceipt_returnsCreatedReceipt() throws Exception {
        YarnReceipt receipt = new YarnReceipt();
        receipt.setId(9L);
        receipt.setPaavuId(1L);
        receipt.setReceivedOn(LocalDate.of(2026, 8, 13));
        receipt.setKgReceived(new BigDecimal("12.50"));
        receipt.setExtraKg(new BigDecimal("1.00"));
        when(paavuService.addReceipt(eq(1L), any(YarnReceiptRequest.class))).thenReturn(receipt);

        mockMvc.perform(post("/api/paavus/1/yarn-receipts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"received_on":"2026-08-13","kg_received":12.50,"extra_kg":1.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kg_received").value(12.50))
                .andExpect(jsonPath("$.extra_kg").value(1.00));
    }
}
