"""
Celery tasks para processamento de documentos.
O worker recebe o JSON, baixa o arquivo do MinIO via boto3,
simula a geração de embeddings (10s) e devolve o resultado
para a fila Redis de saída.
"""
import json
import logging
import tempfile
import time

import boto3
import redis
from botocore.config import Config as BotoConfig
from celery import Celery

import config

logger = logging.getLogger(__name__)

# ── Celery App ─────────────────────────────────────────────
app = Celery("bridgeflow")
app.conf.broker_url = config.CELERY_BROKER_URL
app.conf.result_backend = config.CELERY_RESULT_BACKEND
app.conf.task_serializer = "json"
app.conf.result_serializer = "json"
app.conf.accept_content = ["json"]

# ── Redis client (para devolver resultado na fila de saída) ─
redis_client = redis.Redis(
    host=config.REDIS_HOST,
    port=config.REDIS_PORT,
    db=0,
    decode_responses=True,
)

# ── S3/MinIO client via boto3 ──────────────────────────────
s3_client = boto3.client(
    "s3",
    endpoint_url=config.MINIO_ENDPOINT,
    aws_access_key_id=config.MINIO_ACCESS_KEY,
    aws_secret_access_key=config.MINIO_SECRET_KEY,
    region_name="us-east-1",
    config=BotoConfig(signature_version="s3v4"),
)


@app.task(name="process_document", bind=True, max_retries=3)
def process_document(self, payload: dict):
    """
    Processa um documento:
    1. Baixa o arquivo do MinIO
    2. Simula geração de embeddings (10 segundos)
    3. Publica resultado na fila Redis de saída
    """
    doc_id = payload["id"]
    bucket = payload["bucket"]
    key = payload["key"]

    logger.info(f"[Worker] Iniciando processamento: id={doc_id}, bucket={bucket}, key={key}")

    try:
        # 1. Baixar o arquivo do MinIO para um diretório temporário
        with tempfile.NamedTemporaryFile(delete=True) as tmp:
            s3_client.download_file(bucket, key, tmp.name)
            file_size = tmp.seek(0, 2)  # seek to end para obter tamanho
            logger.info(f"[Worker] Arquivo baixado: {key} ({file_size} bytes)")

        # 2. Simular geração de embeddings (10 segundos)
        logger.info(f"[Worker] Simulando geração de embeddings para id={doc_id}...")
        time.sleep(10)

        # 3. Montar resposta e enviar para fila de saída
        result = {
            "id": doc_id,
            "status": "COMPLETED",
            "vectors_count": 128,
        }

        redis_client.rpush(config.QUEUE_SAIDA, json.dumps(result))
        logger.info(f"[Worker] Resultado enviado para {config.QUEUE_SAIDA}: {result}")

        return result

    except Exception as exc:
        logger.error(f"[Worker] Erro ao processar id={doc_id}: {exc}")

        # Em caso de falha, notificar com status FAILED
        error_result = {
            "id": doc_id,
            "status": "FAILED",
            "vectors_count": 0,
        }
        redis_client.rpush(config.QUEUE_SAIDA, json.dumps(error_result))

        raise self.retry(exc=exc, countdown=5)
