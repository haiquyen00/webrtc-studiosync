import { create } from 'zustand';

export const useSessionStore = create((set) => ({
  sessionId: null,
  channelName: null,
  token: null,
  uid: null,
  currentUser: null,
  participants: [],
  tracks: [],
  currentTrack: null,
  isPlaying: false,

  setSession: (sessionData) => set({
    sessionId: sessionData.sessionId,
    channelName: sessionData.channelName,
    token: sessionData.token,
    uid: sessionData.uid,
  }),

  setCurrentUser: (user) => set({ currentUser: user }),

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

  setTracks: (tracks) => set({ tracks }),

  addTrack: (track) => set((state) => ({
    tracks: [...state.tracks, track],
  })),

  removeTrack: (trackId) => set((state) => ({
    tracks: state.tracks.filter(t => t.id !== trackId),
  })),

  setCurrentTrack: (track) => set({ currentTrack: track }),

  setIsPlaying: (isPlaying) => set({ isPlaying }),

  reset: () => set({
    sessionId: null,
    channelName: null,
    token: null,
    uid: null,
    currentUser: null,
    participants: [],
    tracks: [],
    currentTrack: null,
    isPlaying: false,
  }),
}));