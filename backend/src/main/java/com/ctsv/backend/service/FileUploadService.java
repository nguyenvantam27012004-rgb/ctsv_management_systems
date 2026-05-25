package com.ctsv.backend.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadService {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    @Value("${app.upload.dir}")
    private String uploadDir;

    public String storeFile(MultipartFile file, String targetFileName) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File upload khong duoc de trong");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Chi chap nhan file anh JPG, PNG hoac WEBP");
        }

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getAllowedExtension(originalFilename);
        String customFilename = targetFileName + fileExtension;
        Path targetLocation = uploadPath.resolve(customFilename).normalize();

        if (!targetLocation.startsWith(uploadPath)) {
            throw new IllegalArgumentException("Ten file khong hop le");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
        }

        return customFilename;
    }

    public void deleteFile(String filename) {
        if (filename == null || filename.isEmpty()) {
            return;
        }

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path fileToDelete = uploadPath.resolve(filename).normalize();
            if (!fileToDelete.startsWith(uploadPath)) {
                return;
            }
            Files.deleteIfExists(fileToDelete);
        } catch (IOException e) {
            throw new IllegalStateException("Khong the xoa file vat ly: " + filename, e);
        }
    }

    private String getAllowedExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new IllegalArgumentException("File anh phai co phan mo rong");
        }

        String extension = filename.substring(filename.lastIndexOf(".")).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Phan mo rong file khong hop le");
        }

        return extension;
    }
}
