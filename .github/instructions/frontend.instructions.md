---
applyTo: "frontend/**/*.{ts,tsx}"
---

# Frontend Development Guidelines - WebRTC StudioSync

## Tech Stack
- **React 19.1.1** + TypeScript + Vite
- **Agora SDK**: agora-rtc-sdk-ng v4.24.0, agora-rtc-react v2.5.0
- **Audio Playback**: WaveSurfer.js v7+ (waveform visualization)
- **WebSocket**: STOMP over SockJS (real-time audio synchronization)
- **State Management**: Zustand
- **HTTP Client**: Axios
- **UI**: TailwindCSS v4 + Lucide Icons

## Installation
```bash
npm install agora-rtc-react agora-rtc-sdk-ng wavesurfer.js @stomp/stompjs sockjs-client zustand axios lucide-react
npm install -D @types/sockjs-client
```

## Component Structure ✅

### **DemoLoginPage** ✅
- Quick login by role (PRODUCER/CUSTOMER/ADMIN)
- No password required (demo mode)
- API: `POST /api/demo/login` with role in body
- Returns user object with id, username, email, role

### **ProjectDashboard** ✅
- Display user's projects with creator/client info
- Show project files (audio tracks) with approval status
- Recent live sessions list
- Create demo session button → navigates to LiveSessionRoom
- API: `GET /api/projects`, `GET /api/projects/demo`, `POST /api/sessions/demo/create`

### **LiveSessionRoom** ✅
- **Video Call Integration**: Agora RTC SDK with token authentication
- **Participant Grid**: Display local + remote video streams
- **Audio Player Panel**: Synchronized audio playback with WaveSurfer
- **Chat Panel**: UI ready (WebSocket implementation pending)
- **Role-based Controls**: Host vs Client permissions
- **Session Info**: Display session title, project name, participants count

### **AudioPlayer** ✅
- **WaveSurfer Integration**: Waveform visualization for audio tracks
- **Track Selector**: Dropdown to choose audio files from project
- **Synchronized Playback**: Real-time sync via WebSocket STOMP
  - Host controls: Play, Pause, Seek
  - Clients: Auto-sync to host's playback state
  - Role-based UI: Non-host users see disabled controls
- **Track Info Display**: Filename, category, uploader, approval status
- **Playback Controls**: Play/Pause button, seek bar, time display
- **Props**:
  - `projectId`: Project containing audio files
  - `isHost`: Boolean for role-based control access
  - `userId`, `username`: For WebSocket authentication

## Custom Hooks ✅

### **useAgora** ✅
- Manage Agora RTC client lifecycle
- Join/leave video channels with token authentication
- Local tracks management (microphone + camera)
- Mute/unmute audio and video
- Track remote users joining/leaving
- Cleanup on component unmount
- **Usage**: `const { localVideoTrack, remoteUsers, isMicOn, isCameraOn, toggleMic, toggleCamera } = useAgora(channelName, token, userId)`

### **useAudioSync** ✅
- WebSocket STOMP connection for audio synchronization
- Subscribe to session-specific audio topics: `/topic/session/{sessionId}/audio`
- Send sync commands: `sendPlay(time)`, `sendPause(time)`, `sendSeek(time)`
- Receive remote commands: `onRemotePlay`, `onRemotePause`, `onRemoteSeek` callbacks
- Auto-reconnect on disconnect
- Cleanup on unmount
- **Usage**: `const { isConnected, sendPlay, sendPause, sendSeek } = useAudioSync(sessionId, username, { onRemotePlay, onRemotePause, onRemoteSeek })`

### **useWebSocketChat** 📋
- Planned: Real-time chat messages via STOMP
- Subscribe to `/topic/session/{sessionId}/chat`
- Send/receive messages with username and timestamp

## API Integration ✅

### **Axios Services** (src/services/api.ts)
```typescript
// Demo Authentication
demoAPI.login(role: 'PRODUCER' | 'CUSTOMER' | 'ADMIN')
demoAPI.getUsers()

// Project Management
projectAPI.getProjects()
projectAPI.getProjectById(projectId)
projectAPI.getDemoProjects()
projectAPI.getProjectFiles(projectId)

// Live Session Management
liveSessionAPI.getSessions()
liveSessionAPI.getSessionById(sessionId)
liveSessionAPI.createDemoSession(projectId, type)
liveSessionAPI.getAgoraToken(sessionId, role)
```

### **Zustand Store** (src/store/sessionStore.ts)
- Global state management cho user, projects, sessions
- Actions: `setUser()`, `setProjects()`, `addProject()`, `setCurrentSession()`

## Best Practices ✅

### **Agora SDK**
- Always cleanup client on component unmount
- Use try-catch for Agora SDK calls
- Log errors với chi tiết context
- Token expiration: Request new token từ backend khi cần

### **WaveSurfer**
- **Critical**: Luôn render waveform div (không conditional rendering) để ref được attach
- Use loading overlay thay vì conditional rendering
- Cleanup: Call `wavesurfer.destroy()` khi unmount
- Dependencies: Chỉ include `[selectedTrack]` trong useEffect deps, không include callbacks

### **WebSocket STOMP**
- Connect on component mount, disconnect on unmount
- Subscribe to session-specific topics với sessionId
- Handle reconnection automatically
- Send commands chỉ khi isHost === true

### **TypeScript**
- Strict mode enabled
- Define proper interfaces cho API responses
- Use `IAgoraRTCRemoteUser` type from agora-rtc-sdk-ng
- Avoid `any`, use `unknown` cho error types

### **Error Handling**
```typescript
try {
  await agoraClient.join(appId, channel, token, uid);
} catch (error) {
  console.error('[Agora] Join failed:', error);
  // Handle error appropriately
}
```

## Known Issues & Workarounds ✅

### **WaveSurfer Ref Null Issue** - FIXED ✅
- **Problem**: waveformRef.current null khi useEffect chạy do conditional rendering
- **Solution**: Luôn render waveform div, dùng absolute positioned overlay cho loading spinner
- **Code**:
```tsx
<div className="relative">
  {isLoading && (
    <div className="absolute inset-0 flex items-center justify-center bg-gray-900/80 z-10">
      <Spinner />
    </div>
  )}
  <div ref={waveformRef} className="w-full" style={{ minHeight: '80px' }} />
</div>
```

### **React StrictMode Double Mounting**
- Not an issue in current setup (StrictMode not enabled in main.tsx)
- If enabled: Use cleanup logic in useEffect để avoid duplicate connections

### **Agora Token Expiration**
- Production tokens expire sau 24h
- TODO: Implement token refresh logic
- Current: Demo mode không enforce expiration

## Environment Variables

```env
# .env
VITE_API_BASE_URL=http://localhost:8080
VITE_AGORA_APP_ID=your_agora_app_id
```

## Development Commands

```bash
# Install dependencies
npm install

# Start dev server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Lint
npm run lint
```

## File Structure

```
src/
├── components/
│   ├── DemoLoginPage.tsx       # Authentication UI
│   ├── ProjectDashboard.tsx    # Project list & management
│   ├── LiveSessionRoom.tsx     # Main collaboration room
│   ├── AudioPlayer.tsx         # Synchronized audio playback
│   ├── VideoPlayer.tsx         # Agora video grid
│   └── StudioSyncApp.tsx       # Root app component
├── hooks/
│   ├── useAgora.ts             # Agora RTC client management
│   ├── useAudioSync.ts         # WebSocket audio synchronization
│   └── useWebSocketChat.ts     # Chat messaging (planned)
├── services/
│   └── api.ts                  # Axios API clients
├── store/
│   └── sessionStore.ts         # Zustand global state
└── types.d.ts                  # TypeScript type definitions
```

## Testing Synchronized Playback

1. Open 2 browser windows/tabs
2. Login as different users (PRODUCER and CUSTOMER)
3. Join same live session
4. Producer (host) controls audio playback
5. Customer (client) should auto-sync to producer's actions
6. Verify: Play, Pause, Seek all synchronized in real-time

---

*Last Updated: October 10, 2025*
*Status: Synchronized audio playback feature complete ✅*

