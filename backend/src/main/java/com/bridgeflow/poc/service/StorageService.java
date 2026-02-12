package com.bridgeflow.poc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

/**
 * Responsável pelo upload de arquivos para o MinIO via AWS SDK v2.
 * Gera um object_key único com UUID para evitar colisões de nomes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StorageService {

    private final S3Client s3Client;

    @Value("${minio.bucket}")
    private String bucketName;

    public String upload(MultipartFile file) throws IOException {
        String objectKey = UUID.randomUUID() + "_" + file.getOriginalFilename();

        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();

        s3Client.putObject(putRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        log.info("Arquivo '{}' enviado para MinIO: bucket={}, key={}", file.getOriginalFilename(), bucketName, objectKey);
        return objectKey;
    }

    public String getBucketName() {
        return bucketName;
    }
}
