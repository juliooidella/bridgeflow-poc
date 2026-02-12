package com.bridgeflow.poc.dto;

import com.bridgeflow.poc.entity.Document;
import com.bridgeflow.poc.entity.DocumentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DocumentResponse {
    private Long id;
    private String originalName;
    private String bucketName;
    private String objectKey;
    private String contentType;
    private Long fileSize;
    private DocumentStatus status;
    private Integer vectorsCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DocumentResponse from(Document doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .originalName(doc.getOriginalName())
                .bucketName(doc.getBucketName())
                .objectKey(doc.getObjectKey())
                .contentType(doc.getContentType())
                .fileSize(doc.getFileSize())
                .status(doc.getStatus())
                .vectorsCount(doc.getVectorsCount())
                .createdAt(doc.getCreatedAt())
                .updatedAt(doc.getUpdatedAt())
                .build();
    }
}
