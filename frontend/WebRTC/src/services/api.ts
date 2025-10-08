import axios from 'axios';

// Sử dụng import.meta.env thay vì process.env cho Vite
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const sessionAPI = {
  createSession: async (creatorName, creatorRole) => {
    const response = await api.post('/sessions/create', {
      creatorName,
      creatorRole,
    });
    return response.data;
  },

  joinSession: async (sessionId, username, role) => {
    const response = await api.post(`/sessions/${sessionId}/join`, {
      username,
      role,
    });
    return response.data;
  },

  getSession: async (sessionId) => {
    const response = await api.get(`/sessions/${sessionId}`);
    return response.data;
  },

  getParticipants: async (sessionId) => {
    const response = await api.get(`/sessions/${sessionId}/participants`);
    return response.data;
  },

  toggleAudio: async (participantId) => {
    await api.put(`/sessions/participants/${participantId}/toggle-audio`);
  },

  toggleVideo: async (participantId) => {
    await api.put(`/sessions/participants/${participantId}/toggle-video`);
  },

  endSession: async (sessionId) => {
    await api.put(`/sessions/${sessionId}/end`);
  },
};

export const trackAPI = {
  uploadTrack: async (file, title, artist, sessionId) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('title', title);
    formData.append('artist', artist);

    const response = await api.post(`/tracks/${sessionId}/upload`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getSessionTracks: async (sessionId) => {
    const response = await api.get(`/tracks/session/${sessionId}`);
    return response.data;
  },

  downloadTrack: async (fileName) => {
    const response = await api.get(`/tracks/download/${fileName}`, {
      responseType: 'blob',
    });
    return response.data;
  },
};

export default api;