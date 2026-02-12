import { useEffect, useRef } from "react";

/**
 * Hook que executa polling enquanto a condição shouldPoll for true.
 * Para automaticamente quando shouldPoll retorna false.
 */
export function usePolling(callback, interval, shouldPoll) {
  const savedCallback = useRef(callback);

  useEffect(() => {
    savedCallback.current = callback;
  }, [callback]);

  useEffect(() => {
    if (!shouldPoll) return;

    const tick = () => savedCallback.current();
    const id = setInterval(tick, interval);

    return () => clearInterval(id);
  }, [interval, shouldPoll]);
}
