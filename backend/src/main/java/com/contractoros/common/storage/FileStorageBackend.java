package com.contractoros.common.storage;

import java.io.IOException;
import java.io.InputStream;
import org.springframework.core.io.Resource;

interface FileStorageBackend {
    void put(String key, InputStream input, long length) throws IOException;

    Resource get(String key);
}
