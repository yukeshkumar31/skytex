package com.skytex.controller;

import com.skytex.entity.ClothImage;
import com.skytex.service.ClothImageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class ClothImageController {

    private final ClothImageService clothImageService;

    public ClothImageController(ClothImageService clothImageService) {
        this.clothImageService = clothImageService;
    }

    @GetMapping("/api/cloth-images")
    public ResponseEntity<List<ClothImage>> list() {
        return ResponseEntity.ok(clothImageService.list());
    }

    @PostMapping(value = "/api/cloth-images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClothImage> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "name", required = false) String name) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clothImageService.saveUpload(file, name));
    }

    @GetMapping("/api/uploads/{storedName}")
    public ResponseEntity<Resource> getFile(@PathVariable String storedName) {
        Resource resource = clothImageService.loadFile(storedName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header("X-Content-Type-Options", "nosniff")
                .contentType(mediaTypeFor(storedName))
                .body(resource);
    }

    private MediaType mediaTypeFor(String storedName) {
        String lower = storedName.toLowerCase();
        if (lower.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (lower.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }
        if (lower.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }
}
