package com.skytex.controller;

import com.skytex.entity.Roll;
import com.skytex.service.RollService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RollController.class)
class RollControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RollService rollService;

    @Test
    void listRolls_returnsProducedRolls() throws Exception {
        when(rollService.list("PRODUCED")).thenReturn(List.of(sampleRoll("PRODUCED")));

        mockMvc.perform(get("/api/rolls").param("status", "PRODUCED").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roll_id").value("ROLL-001"))
                .andExpect(jsonPath("$[0].status").value("PRODUCED"));
    }

    @Test
    void getRoll_returnsRollDetails() throws Exception {
        when(rollService.findByRollId("ROLL-001")).thenReturn(Optional.of(sampleRoll("PRODUCED")));

        mockMvc.perform(get("/api/rolls/ROLL-001").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roll_id").value("ROLL-001"))
                .andExpect(jsonPath("$.job_id").value(101))
                .andExpect(jsonPath("$.meters").value(125.50))
                .andExpect(jsonPath("$.status").value("PRODUCED"))
                .andExpect(jsonPath("$.loom_number").value("L-01"))
                .andExpect(jsonPath("$.design_number").value("DSG-101"))
                .andExpect(jsonPath("$.customer_name").value("Southern Textiles"));
    }

    @Test
    void getRoll_whenNotFound_returns404() throws Exception {
        when(rollService.findByRollId("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/rolls/UNKNOWN").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void createRoll_returnsCreatedRoll() throws Exception {
        Roll roll = sampleRoll("PRODUCED");
        roll.setRollId("ROLL-002");
        roll.setMeters(new BigDecimal("80.00"));

        when(rollService.createRoll(any(CreateRollRequest.class))).thenReturn(roll);

        mockMvc.perform(post("/api/rolls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loom_number":"L-01","meters":80.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roll_id").value("ROLL-002"))
                .andExpect(jsonPath("$.job_id").value(101))
                .andExpect(jsonPath("$.status").value("PRODUCED"));
    }

    @Test
    void updateRollStatus_returnsUpdatedRoll() throws Exception {
        Roll roll = sampleRoll("DELIVERED");
        when(rollService.updateStatus("ROLL-001", "DELIVERED")).thenReturn(Optional.of(roll));

        mockMvc.perform(patch("/api/rolls/ROLL-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
    }

    private Roll sampleRoll(String status) {
        Roll roll = new Roll();
        roll.setRollId("ROLL-001");
        roll.setJobId(101L);
        roll.setMeters(new BigDecimal("125.50"));
        roll.setStatus(status);
        roll.setLoomNumber("L-01");
        roll.setDesignNumber("DSG-101");
        roll.setCustomerId(1L);
        roll.setCustomerName("Southern Textiles");
        return roll;
    }
}
