package com.bridgeflow.poc.producer;

import com.bridgeflow.poc.dto.QueueMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Envia mensagem JSON para a fila Redis "queue:documentos:entrada".
 * O Python Bridge consome essa fila via BLPOP.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DocumentProducer {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${queue.entrada}")
    private String queueEntrada;

    public void send(QueueMessage message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            redisTemplate.opsForList().rightPush(queueEntrada, json);
            log.info("Mensagem enviada para {}: {}", queueEntrada, json);
        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar mensagem para Redis", e);
            throw new RuntimeException("Falha ao enviar mensagem para fila", e);
        }
    }
}
