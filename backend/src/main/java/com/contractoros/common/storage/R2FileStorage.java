package com.contractoros.common.storage;

import com.contractoros.common.exception.ApiException;
import jakarta.annotation.PreDestroy;
import java.io.InputStream;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Component
@ConditionalOnProperty(name = "app.upload.provider", havingValue = "r2")
class R2FileStorage implements FileStorageBackend {
    private final S3Client client;
    private final String bucket;

    R2FileStorage(@Value("${app.upload.r2.endpoint}") URI endpoint,
                  @Value("${app.upload.r2.bucket}") String bucket,
                  @Value("${app.upload.r2.access-key-id}") String accessKey,
                  @Value("${app.upload.r2.secret-access-key}") String secretKey) {
        if (!"https".equalsIgnoreCase(endpoint.getScheme()) || bucket.isBlank()) {
            throw new IllegalArgumentException("R2 requires an HTTPS endpoint and a bucket");
        }
        this.bucket = bucket;
        client = S3Client.builder()
                .endpointOverride(endpoint)
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                .build();
    }

    @Override
    public void put(String key, InputStream input, long length) {
        try {
            client.putObject(request -> request.bucket(bucket).key(key),
                    RequestBody.fromInputStream(input, length));
        } catch (SdkException e) {
            throw new ApiException("Failed to store file", HttpStatus.BAD_GATEWAY);
        }
    }

    @Override
    public Resource get(String key) {
        try {
            return new InputStreamResource(client.getObject(request -> request.bucket(bucket).key(key)));
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                throw new ApiException("File not found", HttpStatus.NOT_FOUND);
            }
            throw new ApiException("Failed to read file", HttpStatus.BAD_GATEWAY);
        } catch (SdkException e) {
            throw new ApiException("Failed to read file", HttpStatus.BAD_GATEWAY);
        }
    }

    @PreDestroy
    void close() {
        client.close();
    }
}
