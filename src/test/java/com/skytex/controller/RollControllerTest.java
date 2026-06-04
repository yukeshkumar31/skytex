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
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RollController.class)
class RollControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RollService rollService;

    @Test
    void getRoll_returnsRollDetails() throws Exception {
        Roll roll = new Roll();
        roll.setRollId("ROLL-001");
        roll.setJobId(101L);
        roll.setMeters(new BigDecimal("125.50"));
        roll.setStatus("PRODUCED");

        when(rollService.findByRollId("ROLL-001")).thenReturn(Optional.of(roll));

        mockMvc.perform(get("/api/rolls/ROLL-001").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roll_id").value("ROLL-001"))
                .andExpect(jsonPath("$.job_id").value(101))
                .andExpect(jsonPath("$.meters").value(125.50))
                .andExpect(jsonPath("$.status").value("PRODUCED"));
    }

    @Test
    void getRoll_whenNotFound_returns404() throws Exception {
        when(rollService.findByRollId("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/rolls/UNKNOWN").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
