package com.contractoros.common.storage;

import com.contractoros.common.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "png", "jpg", "jpeg"
    );

    private final Path uploadDir;

    public FileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) throws IOException {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    public StoredFile store(MultipartFile file, String subfolder) {
        if (file == null || file.isEmpty()) {
            throw new ApiException("File is empty", HttpStatus.BAD_REQUEST);
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new ApiException("Invalid file name", HttpStatus.BAD_REQUEST);
        }

        String extension = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new ApiException("File type not allowed: " + extension, HttpStatus.BAD_REQUEST);
        }

        String storedName = UUID.randomUUID() + "." + extension;
        Path targetDir = uploadDir.resolve(subfolder);
        try {
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(storedName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return new StoredFile(originalName, subfolder + "/" + storedName, file.getContentType());
        } catch (IOException e) {
            throw new ApiException("Failed to store file", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public Path resolve(String relativePath) {
        Path resolved = uploadDir.resolve(relativePath).normalize();
        if (!resolved.startsWith(uploadDir)) {
            throw new ApiException("Invalid file path", HttpStatus.BAD_REQUEST);
        }
        if (!Files.exists(resolved)) {
            throw new ApiException("File not found", HttpStatus.NOT_FOUND);
        }
        return resolved;
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0) {
            throw new ApiException("File must have an extension", HttpStatus.BAD_REQUEST);
        }
        return filename.substring(dot + 1);
    }

    public record StoredFile(String originalName, String relativePath, String contentType) {
    }
}
