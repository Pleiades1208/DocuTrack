package com.docutrack.docutrack.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String saveReceipt(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please attach a photo or screenshot of your receipt.");
        }

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String contentType = file.getContentType() == null ? "" : file.getContentType();

        String extension;
        if (original.endsWith(".png") && contentType.equals("image/png")) {
            extension = ".png";
        } else if ((original.endsWith(".jpg") || original.endsWith(".jpeg")) && contentType.equals("image/jpeg")) {
            extension = ".jpg";
        } else {
            throw new IllegalArgumentException("Only PNG or JPG images are accepted.");
        }

        String filename = UUID.randomUUID() + extension;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(filename));
        }
        return filename;
    }

    public Resource load(String filename) {
        Path path = root.resolve(filename).normalize();
        if (!path.startsWith(root)) {
            throw new IllegalArgumentException("Invalid file name");
        }
        return new FileSystemResource(path);
    }
}