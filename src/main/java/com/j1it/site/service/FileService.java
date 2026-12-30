package com.j1it.site.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Stores uploaded files under {app.upload-dir}/uploads and exposes them at /uploads/**.
 */
@Slf4j
@Service
public class FileService {

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    private static final Set<String> IMAGE_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp", "svg", "bmp", "ico");
    private static final Set<String> ALLOWED_EXT = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp", "svg", "bmp", "ico",
            "pdf", "zip", "hwp", "hwpx", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "csv", "json", "mp4", "mp3"));

    public Path getRoot() {
        return Paths.get(uploadDir).toAbsolutePath().normalize().resolve("uploads");
    }

    public boolean isImage(String filename) {
        return IMAGE_EXT.contains(ext(filename));
    }

    public boolean isAllowed(String filename) {
        return ALLOWED_EXT.contains(ext(filename));
    }

    public String ext(String filename) {
        if (filename == null) return "";
        int i = filename.lastIndexOf('.');
        return i >= 0 ? filename.substring(i + 1).toLowerCase(Locale.ROOT) : "";
    }

    /** Saves the file and returns its stored name (URL is /uploads/{storedName}). */
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        String original = Optional.ofNullable(file.getOriginalFilename()).orElse("file");
        if (!isAllowed(original)) {
            throw new IOException("허용되지 않는 파일 형식입니다: " + original);
        }
        String ext = ext(original);
        String stored = UUID.randomUUID().toString().replace("-", "") + (ext.isEmpty() ? "" : "." + ext);
        Path root = getRoot();
        Files.createDirectories(root);
        Path target = root.resolve(stored).normalize();
        if (!target.startsWith(root)) throw new IOException("Invalid path");
        file.transferTo(target.toFile());
        return stored;
    }

    public void deleteStored(String storedName) {
        if (storedName == null || storedName.isBlank()) return;
        try {
            Path p = getRoot().resolve(storedName).normalize();
            if (p.startsWith(getRoot())) Files.deleteIfExists(p);
        } catch (Exception e) {
            log.warn("Failed to delete file {}: {}", storedName, e.getMessage());
        }
    }

    public long size(Path path) {
        try { return Files.size(path); } catch (IOException e) { return 0; }
    }

    public List<String> listUploads() {
        List<String> names = new ArrayList<>();
        try (Stream<Path> s = Files.list(getRoot())) {
            s.filter(Files::isRegularFile).forEach(p -> names.add(p.getFileName().toString()));
        } catch (IOException ignored) {}
        names.sort(Comparator.reverseOrder());
        return names;
    }

    public String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / 1024.0 / 1024.0);
    }
}
