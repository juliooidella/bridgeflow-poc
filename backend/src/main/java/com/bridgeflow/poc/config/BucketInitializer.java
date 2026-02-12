package com.bridgeflow.poc.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;

/**
 * Garante que o bucket "documentos" exista no MinIO ao iniciar a aplicação.
 * Se já existir, apenas loga a informação.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BucketInitializer implements CommandLineRunner {

    private final S3Client s3Client;

    @Value("${minio.bucket}")
    private String bucketName;

    @Override
    public void run(String... args) {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
            log.info("Bucket '{}' já existe no MinIO", bucketName);
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            log.info("Bucket '{}' criado com sucesso no MinIO", bucketName);
        }
    }
}
