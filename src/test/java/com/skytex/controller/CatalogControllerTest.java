package com.skytex.controller;

import com.skytex.entity.Customer;
import com.skytex.entity.Design;
import com.skytex.service.CatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CatalogController.class)
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogService catalogService;

    @Test
    void getCatalog_returnsLoomsDesignsCustomersAndNextRollId() throws Exception {
        LoomStatusResponse loom = new LoomStatusResponse();
        loom.setLoomNumber("L-01");
        loom.setName("Loom 1");
        loom.setPaavuCode("PAAVU-001");
        loom.setWeftDesignNumber("DSG-101");
        loom.setStatus("LOADED");

        Design design = new Design();
        design.setDesignNumber("DSG-101");
        design.setName("Floral Cotton");
        design.setImageUrl("/designs/dsg-101.svg");

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Southern Textiles");

        when(catalogService.getCatalog()).thenReturn(
                new CatalogResponse(List.of(loom), List.of(design), List.of(customer), List.of(), "ROLL-002"));

        mockMvc.perform(get("/api/catalog").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.next_roll_id").value("ROLL-002"))
                .andExpect(jsonPath("$.looms[0].loom_number").value("L-01"))
                .andExpect(jsonPath("$.looms[0].paavu_code").value("PAAVU-001"))
                .andExpect(jsonPath("$.designs[0].design_number").value("DSG-101"))
                .andExpect(jsonPath("$.customers[0].name").value("Southern Textiles"));
    }
}
