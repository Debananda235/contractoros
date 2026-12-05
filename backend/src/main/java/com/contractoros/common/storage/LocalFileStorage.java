package com.contractoros.common.storage;

import com.contractoros.common.exception.ApiException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.upload.provider", havingValue = "local", matchIfMissing = true)
class LocalFileStorage implements FileStorageBackend {
    private final Path root;

    LocalFileStorage(@Value("${app.upload.dir:uploads}") String directory) throws IOException {
        root = Path.of(directory).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    @Override
    public void put(String key, InputStream input, long length) throws IOException {
        Path target = resolve(key);
        Files.createDirectories(target.getParent());
        Files.copy(input, target);
    }

    @Override
    public Resource get(String key) {
        Path path = resolve(key);
        if (!Files.isRegularFile(path)) {
            throw new ApiException("File not found", HttpStatus.NOT_FOUND);
        }
        return new FileSystemResource(path);
    }

    private Path resolve(String key) {
        Path path = root.resolve(key).normalize();
        if (!path.startsWith(root)) {
            throw new ApiException("Invalid file path", HttpStatus.BAD_REQUEST);
        }
        return path;
    }
}
