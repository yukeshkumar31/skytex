package com.skytex.controller;

import com.skytex.entity.ClothImage;
import com.skytex.service.ClothImageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClothImageController.class)
class ClothImageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClothImageService clothImageService;

    @Test
    void list_returnsSavedPhotos() throws Exception {
        ClothImage image = new ClothImage();
        image.setId(5L);
        image.setName("New paavu cloth");
        image.setImageUrl("/api/uploads/abc.jpg");
        image.setCreatedAt(Instant.parse("2026-08-13T09:00:00Z"));
        when(clothImageService.list()).thenReturn(List.of(image));

        mockMvc.perform(get("/api/cloth-images").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("New paavu cloth"))
                .andExpect(jsonPath("$[0].image_url").value("/api/uploads/abc.jpg"));
    }

    @Test
    void upload_savesPhoto() throws Exception {
        ClothImage saved = new ClothImage();
        saved.setId(6L);
        saved.setName("Ivory weft");
        saved.setImageUrl("/api/uploads/xyz.jpg");
        saved.setCreatedAt(Instant.parse("2026-08-13T09:05:00Z"));
        when(clothImageService.saveUpload(org.mockito.ArgumentMatchers.any(), eq("Ivory weft"))).thenReturn(saved);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "ivory.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[] {1, 2, 3});

        mockMvc.perform(multipart("/api/cloth-images").file(file).param("name", "Ivory weft"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ivory weft"))
                .andExpect(jsonPath("$.image_url").value("/api/uploads/xyz.jpg"));
    }

    @Test
    void getFile_returnsPhoto() throws Exception {
        when(clothImageService.loadFile("abc.jpg")).thenReturn(new ByteArrayResource(new byte[] {9, 8, 7}));

        mockMvc.perform(get("/api/uploads/abc.jpg"))
                .andExpect(status().isOk());
    }

    @Test
    void upload_withoutName_isAllowed() throws Exception {
        ClothImage saved = new ClothImage();
        saved.setId(7L);
        saved.setName("cloth");
        saved.setImageUrl("/api/uploads/def.png");
        when(clothImageService.saveUpload(org.mockito.ArgumentMatchers.any(), isNull())).thenReturn(saved);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cloth.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[] {4, 5, 6});

        mockMvc.perform(multipart("/api/cloth-images").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.image_url").value("/api/uploads/def.png"));
    }
}
