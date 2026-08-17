package com.skytex.service;

import com.skytex.entity.ClothImage;
import com.skytex.repository.ClothImageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ClothImageService {

    private static final Logger log = LoggerFactory.getLogger(ClothImageService.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif", "svg");

    private final ClothImageRepository clothImageRepository;
    private final Path uploadDir;

    public ClothImageService(
            ClothImageRepository clothImageRepository,
            @Value("${skytex.upload-dir:uploads}") String uploadDir) {
        this.clothImageRepository = clothImageRepository;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public List<ClothImage> list() {
        return clothImageRepository.findAllByOrderByCreatedAtDesc();
    }

    public ClothImage saveUpload(MultipartFile file, String name) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a cloth photo to save.");
        }

        String original = file.getOriginalFilename() == null ? "cloth.jpg" : file.getOriginalFilename();
        String extension = extensionOf(original);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a JPG, PNG, WEBP, GIF, or SVG photo.");
        }

        String storedName = UUID.randomUUID() + "." + extension;
        Path target = uploadDir.resolve(storedName);
        try (InputStream input = file.getInputStream()) {
            Files.createDirectories(uploadDir);
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            log.error("Failed to store cloth image", ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the photo.");
        }

        ClothImage image = new ClothImage();
        image.setName(StringUtils.hasText(name) ? name.trim() : stripExtension(original));
        image.setStoredName(storedName);
        image.setImageUrl("/api/uploads/" + storedName);
        image.setCreatedAt(Instant.now());
        ClothImage saved = clothImageRepository.save(image);
        log.info("Saved cloth image {} as {}", saved.getName(), storedName);
        return saved;
    }

    public Resource loadFile(String storedName) {
        if (!StringUtils.hasText(storedName) || storedName.contains("..") || storedName.contains("/") || storedName.contains("\\")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image name.");
        }
        Path file = uploadDir.resolve(storedName).normalize();
        if (!file.startsWith(uploadDir) || !Files.exists(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found.");
        }
        return new FileSystemResource(file);
    }

    public ClothImage require(Long id) {
        return clothImageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cloth image not found."));
    }

    private String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String stripExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(0, dot) : filename;
    }
}
