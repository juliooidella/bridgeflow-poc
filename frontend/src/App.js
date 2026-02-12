import React, { useState, useEffect, useCallback } from "react";
import FileUpload from "./components/FileUpload";
import DocumentList from "./components/DocumentList";
import { getDocuments } from "./services/api";
import { usePolling } from "./hooks/usePolling";

export default function App() {
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchDocuments = useCallback(async () => {
    try {
      const response = await getDocuments();
      setDocuments(response.data);
    } catch (err) {
      console.error("Erro ao buscar documentos:", err);
    } finally {
      setLoading(false);
    }
  }, []);

  // Carrega documentos ao montar
  useEffect(() => {
    fetchDocuments();
  }, [fetchDocuments]);

  // Polling: verifica se há documentos pendentes/processando e faz polling a cada 3s
  const hasPending = documents.some(
    (d) => d.status === "PENDING" || d.status === "PROCESSING"
  );
  usePolling(fetchDocuments, 3000, hasPending);

  const handleUploadComplete = (newDoc) => {
    setDocuments((prev) => [newDoc, ...prev]);
  };

  return (
    <div style={styles.app}>
      <header style={styles.header}>
        <h1 style={styles.logo}>BridgeFlow</h1>
        <span style={styles.subtitle}>MinIO Document Processor</span>
      </header>

      <main style={styles.main}>
        <FileUpload onUploadComplete={handleUploadComplete} />

        {loading ? (
          <p style={styles.loading}>Carregando documentos...</p>
        ) : (
          <DocumentList documents={documents} />
        )}
      </main>
    </div>
  );
}

const styles = {
  app: {
    minHeight: "100vh",
    background: "#f3f4f6",
    fontFamily:
      '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif',
  },
  header: {
    background: "#4f46e5",
    color: "#fff",
    padding: "20px 32px",
    display: "flex",
    alignItems: "center",
    gap: 16,
  },
  logo: {
    margin: 0,
    fontSize: 24,
    fontWeight: 700,
  },
  subtitle: {
    fontSize: 14,
    opacity: 0.8,
  },
  main: {
    maxWidth: 960,
    margin: "32px auto",
    padding: "0 16px",
  },
  loading: {
    textAlign: "center",
    color: "#6b7280",
    padding: 40,
  },
};
