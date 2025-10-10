declare module 'socket.io-client';
declare module 'wavesurfer.js';

// Vite environment variables
interface ImportMetaEnv {
  readonly VITE_API_URL: string;
  readonly VITE_AGORA_APP_ID: string;
  readonly VITE_WS_URL: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}

// Audio Player Remote Controls (for WebSocket sync)
interface AudioPlayerControls {
  play: (time: number) => void;
  pause: (time: number) => void;
  seekTo: (time: number) => void;
}

declare global {
  interface Window {
    audioPlayerControls?: AudioPlayerControls;
  }
}

// ProjectFile DTO from backend
export interface ProjectFileDTO {
  id: number;
  projectId: number;
  projectTitle: string;
  
  // File information
  originalFilename: string;
  storedFilename: string;
  filePath: string;
  fileSize: number;
  mimeType: string;
  
  // Audio metadata
  durationSeconds: number;
  sampleRate?: number;
  bitRate?: number;
  
  // Versioning
  version: number;
  isLatestVersion: boolean;
  
  // Approval
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED' | 'REVISION_NEEDED';
  fileCategory: 'INSTRUMENTAL' | 'VOCAL' | 'MIX' | 'REFERENCE' | 'DEMO';
  
  // User info
  uploadedById: number;
  uploadedByUsername: string;
  
  createdAt: string;
  
  // File availability
  fileExists: boolean;
  downloadUrl?: string;
}
