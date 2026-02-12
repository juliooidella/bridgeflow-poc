import React, { useState } from "react";
import { uploadDocument } from "../services/api";

export default function FileUpload({ onUploadComplete }) {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const [error, setError] = useState(null);

  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
    setError(null);
    setUploadProgress(0);
  };

  const handleUpload = async () => {
    if (!file) {
      setError("Selecione um arquivo.");
      return;
    }

    setUploading(true);
    setError(null);

    try {
      const response = await uploadDocument(file, (event) => {
        const percent = Math.round((event.loaded * 100) / event.total);
        setUploadProgress(percent);
      });

      setFile(null);
      setUploadProgress(0);
      if (onUploadComplete) onUploadComplete(response.data);
    } catch (err) {
      setError("Erro ao enviar arquivo: " + (err.response?.data?.message || err.message));
    } finally {
      setUploading(false);
    }
  };

  return (
    <div style={styles.container}>
      <h2 style={styles.title}>Upload de Documento</h2>

      <div style={styles.inputGroup}>
        <input
          type="file"
          onChange={handleFileChange}
          disabled={uploading}
          style={styles.fileInput}
        />
        <button
          onClick={handleUpload}
          disabled={uploading || !file}
          style={{
            ...styles.button,
            opacity: uploading || !file ? 0.6 : 1,
          }}
        >
          {uploading ? "Enviando..." : "Enviar"}
        </button>
      </div>

      {uploading && (
        <div style={styles.progressContainer}>
          <div style={{ ...styles.progressBar, width: `${uploadProgress}%` }}>
            {uploadProgress}%
          </div>
        </div>
      )}

      {error && <p style={styles.error}>{error}</p>}
    </div>
  );
}

const styles = {
  container: {
    background: "#fff",
    borderRadius: 8,
    padding: 24,
    marginBottom: 24,
    boxShadow: "0 2px 8px rgba(0,0,0,0.1)",
  },
  title: {
    margin: "0 0 16px",
    fontSize: 18,
    color: "#333",
  },
  inputGroup: {
    display: "flex",
    gap: 12,
    alignItems: "center",
    flexWrap: "wrap",
  },
  fileInput: {
    flex: 1,
    minWidth: 200,
  },
  button: {
    background: "#4f46e5",
    color: "#fff",
    border: "none",
    borderRadius: 6,
    padding: "10px 24px",
    fontSize: 14,
    cursor: "pointer",
    fontWeight: 600,
  },
  progressContainer: {
    marginTop: 12,
    background: "#e5e7eb",
    borderRadius: 8,
    overflow: "hidden",
    height: 24,
  },
  progressBar: {
    background: "#4f46e5",
    height: "100%",
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
    color: "#fff",
    fontSize: 12,
    fontWeight: 600,
    transition: "width 0.3s ease",
  },
  error: {
    color: "#dc2626",
    marginTop: 8,
    fontSize: 14,
  },
};
