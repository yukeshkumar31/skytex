package com.skytex.controller;

import com.skytex.service.LoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoomController.class)
class LoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoomService loomService;

    @Test
    void list_returnsLoomStatuses() throws Exception {
        LoomStatusResponse loom = new LoomStatusResponse();
        loom.setLoomNumber("L-01");
        loom.setPaavuCode("PAAVU-001");
        loom.setStatus("LOADED");
        when(loomService.list()).thenReturn(List.of(loom));

        mockMvc.perform(get("/api/looms").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].loom_number").value("L-01"))
                .andExpect(jsonPath("$[0].paavu_code").value("PAAVU-001"));
    }

    @Test
    void create_returnsNewLoom() throws Exception {
        LoomStatusResponse loom = new LoomStatusResponse();
        loom.setLoomNumber("L-05");
        loom.setName("Loom 5");
        loom.setStatus("IDLE");
        when(loomService.create(any(CreateLoomRequest.class))).thenReturn(loom);

        mockMvc.perform(post("/api/looms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Loom 5\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loom_number").value("L-05"))
                .andExpect(jsonPath("$.status").value("IDLE"));
    }

    @Test
    void load_returnsUpdatedLoom() throws Exception {
        LoomStatusResponse loom = new LoomStatusResponse();
        loom.setLoomNumber("L-02");
        loom.setPaavuCode("PAAVU-002");
        loom.setStatus("LOADED");
        when(loomService.load("L-02", 2L)).thenReturn(loom);

        mockMvc.perform(post("/api/looms/L-02/load")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paavu_id\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paavu_code").value("PAAVU-002"));
    }

    @Test
    void unload_returnsIdleLoom() throws Exception {
        LoomStatusResponse loom = new LoomStatusResponse();
        loom.setLoomNumber("L-01");
        loom.setStatus("IDLE");
        when(loomService.unload("L-01")).thenReturn(loom);

        mockMvc.perform(post("/api/looms/L-01/unload"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IDLE"));
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        doNothing().when(loomService).delete("L-05");

        mockMvc.perform(delete("/api/looms/L-05"))
                .andExpect(status().isNoContent());
    }
}
