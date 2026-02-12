import React from "react";

const STATUS_CONFIG = {
  PENDING: { label: "Pendente", color: "#f59e0b", bg: "#fef3c7" },
  PROCESSING: { label: "Processando", color: "#3b82f6", bg: "#dbeafe" },
  COMPLETED: { label: "Concluído", color: "#10b981", bg: "#d1fae5" },
  FAILED: { label: "Falhou", color: "#ef4444", bg: "#fee2e2" },
};

function StatusBadge({ status }) {
  const config = STATUS_CONFIG[status] || STATUS_CONFIG.PENDING;
  return (
    <span
      style={{
        background: config.bg,
        color: config.color,
        padding: "4px 12px",
        borderRadius: 12,
        fontSize: 12,
        fontWeight: 600,
      }}
    >
      {config.label}
    </span>
  );
}

function formatSize(bytes) {
  if (!bytes) return "-";
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(1)} KB`;
  return `${(kb / 1024).toFixed(1)} MB`;
}

function formatDate(dateStr) {
  if (!dateStr) return "-";
  return new Date(dateStr).toLocaleString("pt-BR");
}

export default function DocumentList({ documents }) {
  if (!documents.length) {
    return (
      <div style={styles.empty}>
        Nenhum documento enviado ainda. Use o formulário acima para começar.
      </div>
    );
  }

  return (
    <div style={styles.container}>
      <h2 style={styles.title}>Documentos</h2>
      <table style={styles.table}>
        <thead>
          <tr>
            <th style={styles.th}>ID</th>
            <th style={styles.th}>Arquivo</th>
            <th style={styles.th}>Tamanho</th>
            <th style={styles.th}>Status</th>
            <th style={styles.th}>Vetores</th>
            <th style={styles.th}>Criado em</th>
          </tr>
        </thead>
        <tbody>
          {documents.map((doc) => (
            <tr key={doc.id} style={styles.tr}>
              <td style={styles.td}>{doc.id}</td>
              <td style={{ ...styles.td, maxWidth: 200, overflow: "hidden", textOverflow: "ellipsis" }}>
                {doc.originalName}
              </td>
              <td style={styles.td}>{formatSize(doc.fileSize)}</td>
              <td style={styles.td}>
                <StatusBadge status={doc.status} />
              </td>
              <td style={styles.td}>{doc.vectorsCount ?? "-"}</td>
              <td style={styles.td}>{formatDate(doc.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

const styles = {
  container: {
    background: "#fff",
    borderRadius: 8,
    padding: 24,
    boxShadow: "0 2px 8px rgba(0,0,0,0.1)",
  },
  title: {
    margin: "0 0 16px",
    fontSize: 18,
    color: "#333",
  },
  table: {
    width: "100%",
    borderCollapse: "collapse",
  },
  th: {
    textAlign: "left",
    padding: "10px 12px",
    borderBottom: "2px solid #e5e7eb",
    fontSize: 13,
    color: "#6b7280",
    fontWeight: 600,
    textTransform: "uppercase",
  },
  tr: {
    borderBottom: "1px solid #f3f4f6",
  },
  td: {
    padding: "12px",
    fontSize: 14,
    color: "#374151",
    whiteSpace: "nowrap",
  },
  empty: {
    textAlign: "center",
    color: "#9ca3af",
    padding: 40,
    fontSize: 15,
  },
};
