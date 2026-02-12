import axios from "axios";

const API_BASE = process.env.REACT_APP_API_URL || "http://localhost:8080";

const api = axios.create({
  baseURL: API_BASE,
});

export const uploadDocument = (file, onUploadProgress) => {
  const formData = new FormData();
  formData.append("file", file);

  return api.post("/api/documents/upload", formData, {
    headers: { "Content-Type": "multipart/form-data" },
    onUploadProgress,
  });
};

export const getDocuments = () => api.get("/api/documents");

export const getDocument = (id) => api.get(`/api/documents/${id}`);
