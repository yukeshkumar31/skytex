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
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class ClothImageService {

    private static final Logger log = LoggerFactory.getLogger(ClothImageService.class);
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif", "application/octet-stream");
    private static final Map<String, String> EXT_BY_KIND = Map.of(
            "jpeg", "jpg",
            "png", "png",
            "gif", "gif",
            "webp", "webp");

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
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo is too large. Use a file under 5 MB.");
        }

        String contentType = file.getContentType() == null
                ? ""
                : file.getContentType().toLowerCase(Locale.ROOT).split(";")[0].trim();
        if (StringUtils.hasText(contentType) && !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a JPG, PNG, WEBP, or GIF photo.");
        }

        String original = file.getOriginalFilename() == null ? "cloth.jpg" : file.getOriginalFilename();
        String claimedExt = extensionOf(original);
        if (StringUtils.hasText(claimedExt) && !ALLOWED_EXTENSIONS.contains(claimedExt)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a JPG, PNG, WEBP, or GIF photo.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            log.error("Failed to read cloth image upload", ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the photo.");
        }
        if (bytes.length == 0 || bytes.length > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo is too large. Use a file under 5 MB.");
        }

        String kind = detectImageKind(bytes);
        if (kind == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is not a valid cloth photo.");
        }
        String extension = EXT_BY_KIND.get(kind);

        String storedName = UUID.randomUUID() + "." + extension;
        Path target = uploadDir.resolve(storedName).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image name.");
        }
        try {
            Files.createDirectories(uploadDir);
            Files.write(target, bytes);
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
        log.info("Saved cloth image id={} as {}", saved.getId(), storedName);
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

    static String detectImageKind(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return null;
        }
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "jpeg";
        }
        if ((bytes[0] & 0xFF) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47
                && bytes[4] == 0x0D && bytes[5] == 0x0A && bytes[6] == 0x1A && bytes[7] == 0x0A) {
            return "png";
        }
        if (bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == '8'
                && (bytes[4] == '7' || bytes[4] == '9') && bytes[5] == 'a') {
            return "gif";
        }
        if (bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return "webp";
        }
        return null;
    }

    private String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String stripExtension(String filename) {
        int slash = Math.max(filename.lastIndexOf('/'), filename.lastIndexOf('\\'));
        String base = slash >= 0 ? filename.substring(slash + 1) : filename;
        int dot = base.lastIndexOf('.');
        return dot > 0 ? base.substring(0, dot) : base;
    }
}
