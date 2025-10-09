import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// ==================== DEMO AUTHENTICATION API ====================
export const demoAPI = {
  // Quick login by role (PRODUCER, CUSTOMER, ADMIN)
  login: async (role: 'PRODUCER' | 'CUSTOMER' | 'ADMIN') => {
    const response = await api.post('/demo/login', { role });
    return response.data;
  },

  // Get all demo users
  getUsers: async () => {
    const response = await api.get('/demo/users');
    return response.data;
  },
};

// ==================== PROJECT API ====================
export const projectAPI = {
  // Get all projects
  getAllProjects: async () => {
    const response = await api.get('/projects');
    return response.data;
  },

  // Get demo projects
  getDemoProjects: async () => {
    const response = await api.get('/projects/demo');
    return response.data;
  },

  // Get project by ID with files and sessions
  getProjectById: async (projectId: number) => {
    const response = await api.get(`/projects/${projectId}`);
    return response.data;
  },
};

// ==================== LIVE SESSION API ====================
export const liveSessionAPI = {
  // Get all sessions
  getAllSessions: async () => {
    const response = await api.get('/sessions');
    return response.data;
  },

  // Create demo session
  createDemoSession: async (title: string, projectId: number, hostId: number) => {
    console.log('Creating demo session with:', { title, projectId, hostId });
    const response = await api.post('/sessions/demo/create', null, {
      params: {
        title,
        projectId,
        hostId,
      }
    });
    return response.data;
  },

  // Get session by ID
  getSessionById: async (sessionId: string) => {
    const response = await api.get(`/sessions/${sessionId}`);
    return response.data;
  },

  // Get Agora token for session
  getAgoraToken: async (sessionId: string, role: 'publisher' | 'subscriber' = 'publisher') => {
    const response = await api.get(`/sessions/${sessionId}/token`, {
      params: { role },
    });
    return response.data;
  },
};

// ==================== TRACK API (Legacy - sẽ xóa sau) ====================
export const trackAPI = {
  uploadTrack: async (file: File, title: string, artist: string, sessionId: string) => {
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

  getSessionTracks: async (sessionId: string) => {
    const response = await api.get(`/tracks/session/${sessionId}`);
    return response.data;
  },

  downloadTrack: async (fileName: string) => {
    const response = await api.get(`/tracks/download/${fileName}`, {
      responseType: 'blob',
    });
    return response.data;
  },
};

export default api;
