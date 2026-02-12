"""
Bridge: escuta a fila Redis "queue:documentos:entrada" via BLPOP
e dispara a task Celery "process_document" para cada mensagem.

Atua como a ponte entre o mundo Java e o ecossistema Python.
"""
import json
import logging
import sys

import redis

import config
from tasks import process_document

# ── Logging ────────────────────────────────────────────────
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [Bridge] %(levelname)s %(message)s",
    stream=sys.stdout,
)
logger = logging.getLogger(__name__)

# ── Redis client ───────────────────────────────────────────
redis_client = redis.Redis(
    host=config.REDIS_HOST,
    port=config.REDIS_PORT,
    db=0,
    decode_responses=True,
)


def main():
    logger.info("Bridge iniciado. Escutando fila: %s", config.QUEUE_ENTRADA)

    while True:
        try:
            # BLPOP bloqueia até que uma mensagem esteja disponível (timeout 0 = infinito)
            result = redis_client.blpop(config.QUEUE_ENTRADA, timeout=0)

            if result is None:
                continue

            queue_name, raw_message = result
            logger.info("Mensagem recebida de %s: %s", queue_name, raw_message)

            payload = json.loads(raw_message)

            # Dispara a task Celery de forma assíncrona
            process_document.delay(payload)
            logger.info("Task Celery disparada para documento id=%s", payload.get("id"))

        except json.JSONDecodeError as e:
            logger.error("Mensagem inválida (JSON): %s", e)
        except redis.ConnectionError as e:
            logger.error("Erro de conexão com Redis: %s. Reconectando...", e)
            import time
            time.sleep(3)
        except Exception as e:
            logger.error("Erro inesperado no Bridge: %s", e)
            import time
            time.sleep(1)


if __name__ == "__main__":
    main()
