package com.contractoros.common.storage;

import com.contractoros.common.exception.ApiException;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "png", "jpg", "jpeg"
    );

    private final FileStorageBackend backend;

    public FileStorageService(FileStorageBackend backend) {
        this.backend = backend;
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
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT))) {
            throw new ApiException("File type not allowed: " + extension, HttpStatus.BAD_REQUEST);
        }

        String storedName = UUID.randomUUID() + "." + extension;
        String key = subfolder + "/" + storedName;
        try (InputStream input = file.getInputStream()) {
            backend.put(key, input, file.getSize());
            return new StoredFile(originalName, key, file.getContentType());
        } catch (IOException e) {
            throw new ApiException("Failed to store file", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public Resource load(String relativePath) {
        return backend.get(relativePath);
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
