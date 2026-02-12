package com.bridgeflow.poc.listener;

import com.bridgeflow.poc.dto.QueueResponse;
import com.bridgeflow.poc.entity.Document;
import com.bridgeflow.poc.entity.DocumentStatus;
import com.bridgeflow.poc.repository.DocumentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Listener que consome a fila de saída "queue:documentos:saida" do Redis.
 * Recebe o resultado do processamento Python e atualiza o MySQL.
 * Usa polling com BLPOP (via rightPop com timeout) a cada 2 segundos.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DocumentResultListener {

    private final StringRedisTemplate redisTemplate;
    private final DocumentRepository documentRepository;
    private final ObjectMapper objectMapper;

    @Value("${queue.saida}")
    private String queueSaida;

    @Scheduled(fixedDelay = 2000)
    public void listenForResults() {
        try {
            String json = redisTemplate.opsForList().leftPop(queueSaida, 1, TimeUnit.SECONDS);
            if (json == null) return;

            QueueResponse response = objectMapper.readValue(json, QueueResponse.class);
            log.info("Resposta recebida da fila {}: {}", queueSaida, json);

            Document document = documentRepository.findById(response.getId())
                    .orElse(null);

            if (document == null) {
                log.warn("Documento não encontrado para id={}", response.getId());
                return;
            }

            DocumentStatus newStatus = DocumentStatus.valueOf(response.getStatus());
            document.setStatus(newStatus);
            document.setVectorsCount(response.getVectors_count());
            documentRepository.save(document);

            log.info("Documento atualizado: id={}, status={}, vectors={}",
                    document.getId(), newStatus, response.getVectors_count());

        } catch (Exception e) {
            log.error("Erro ao processar resposta da fila de saída", e);
        }
    }
}
