import { create } from 'zustand';

interface User {
  id: number;
  username: string;
  fullName: string;
  email: string;
  role: 'PRODUCER' | 'CUSTOMER' | 'ADMIN';
  avatarUrl?: string;
}

interface Project {
  id: number;
  title: string;
  description: string;
  status: string;
  genre?: string;
  bpm?: number;
  creatorUsername: string;
  clientUsername?: string;
  files?: any[];
  sessions?: any[];
}

interface LiveSession {
  id: string;
  title: string;
  description?: string;
  type: string;
  status: 'SCHEDULED' | 'ACTIVE' | 'ENDED' | 'CANCELLED';
  channelName: string;
  scheduledStart?: string;
  actualStart?: string;
  actualEnd?: string;
  maxParticipants: number;
  currentParticipants: number;
  participants?: any[];
  messages?: any[];
}

interface AgoraSession {
  token: string;
  channelName: string;
}

interface SessionStore {
  // Authentication
  currentUser: User | null;
  setCurrentUser: (user: User | null) => void;
  
  // Project
  selectedProject: Project | null;
  setSelectedProject: (project: Project | null) => void;
  
  // Live Session
  liveSession: LiveSession | null;
  agoraSession: AgoraSession | null;
  setLiveSession: (session: LiveSession | null) => void;
  setAgoraSession: (session: AgoraSession | null) => void;
  
  // Participants
  participants: any[];
  setParticipants: (participants: any[]) => void;
  addParticipant: (participant: any) => void;
  removeParticipant: (participantId: number) => void;
  updateParticipant: (participantId: number, updates: any) => void;
  
  // Messages (chat)
  messages: any[];
  setMessages: (messages: any[]) => void;
  addMessage: (message: any) => void;
  
  // Project Files
  projectFiles: any[];
  setProjectFiles: (files: any[]) => void;
  addProjectFile: (file: any) => void;
  
  // Audio playback state
  currentTrack: any | null;
  isPlaying: boolean;
  setCurrentTrack: (track: any | null) => void;
  setIsPlaying: (isPlaying: boolean) => void;
  
  // Reset
  reset: () => void;
  logout: () => void;
}

export const useSessionStore = create<SessionStore>((set) => ({
  // Authentication
  currentUser: null,
  setCurrentUser: (user) => set({ currentUser: user }),
  
  // Project
  selectedProject: null,
  setSelectedProject: (project) => set({ selectedProject: project }),
  
  // Live Session
  liveSession: null,
  agoraSession: null,
  setLiveSession: (session) => set({ liveSession: session }),
  setAgoraSession: (session) => set({ agoraSession: session }),
  
  // Participants
  participants: [],
  setParticipants: (participants) => set({ participants }),
  addParticipant: (participant) => set((state) => ({
    participants: [...state.participants, participant],
  })),
  removeParticipant: (participantId) => set((state) => ({
    participants: state.participants.filter(p => p.id !== participantId),
  })),
  updateParticipant: (participantId, updates) => set((state) => ({
    participants: state.participants.map(p =>
      p.id === participantId ? { ...p, ...updates } : p
    ),
  })),
  
  // Messages
  messages: [],
  setMessages: (messages) => set({ messages }),
  addMessage: (message) => set((state) => ({
    messages: [...state.messages, message],
  })),
  
  // Project Files
  projectFiles: [],
  setProjectFiles: (files) => set({ projectFiles: files }),
  addProjectFile: (file) => set((state) => ({
    projectFiles: [...state.projectFiles, file],
  })),
  
  // Audio playback
  currentTrack: null,
  isPlaying: false,
  setCurrentTrack: (track) => set({ currentTrack: track }),
  setIsPlaying: (isPlaying) => set({ isPlaying }),
  
  // Reset session only (keep user logged in)
  reset: () => set({
    selectedProject: null,
    liveSession: null,
    agoraSession: null,
    participants: [],
    messages: [],
    projectFiles: [],
    currentTrack: null,
    isPlaying: false,
  }),
  
  // Complete logout
  logout: () => set({
    currentUser: null,
    selectedProject: null,
    liveSession: null,
    agoraSession: null,
    participants: [],
    messages: [],
    projectFiles: [],
    currentTrack: null,
    isPlaying: false,
  }),
}));
