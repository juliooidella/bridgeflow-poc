package com.bridgeflow.poc.service;

import com.bridgeflow.poc.dto.DocumentResponse;
import com.bridgeflow.poc.dto.QueueMessage;
import com.bridgeflow.poc.entity.Document;
import com.bridgeflow.poc.entity.DocumentStatus;
import com.bridgeflow.poc.producer.DocumentProducer;
import com.bridgeflow.poc.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final StorageService storageService;
    private final DocumentRepository documentRepository;
    private final DocumentProducer documentProducer;

    /**
     * 1. Faz upload do arquivo para o MinIO
     * 2. Persiste metadados no MySQL com status PENDING
     * 3. Envia mensagem para a fila Redis de entrada
     */
    public DocumentResponse upload(MultipartFile file) throws IOException {
        // Upload para MinIO
        String objectKey = storageService.upload(file);
        String bucketName = storageService.getBucketName();

        // Persistir no MySQL
        Document document = Document.builder()
                .originalName(file.getOriginalFilename())
                .bucketName(bucketName)
                .objectKey(objectKey)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .status(DocumentStatus.PENDING)
                .build();

        document = documentRepository.save(document);
        log.info("Documento salvo no MySQL: id={}, key={}", document.getId(), objectKey);

        // Enviar para a fila Redis
        QueueMessage message = QueueMessage.builder()
                .id(document.getId())
                .bucket(bucketName)
                .key(objectKey)
                .build();

        documentProducer.send(message);

        return DocumentResponse.from(document);
    }

    public List<DocumentResponse> findAll() {
        return documentRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    public DocumentResponse findById(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Documento não encontrado: " + id));
        return DocumentResponse.from(document);
    }
}
