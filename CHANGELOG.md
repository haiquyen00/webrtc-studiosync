# WebRTC StudioSync - Changelog

## [1.0.0] - 2025-10-09

### ✨ Features Completed

#### Backend
- **Demo Authentication System**: Quick login by role (PRODUCER/CUSTOMER/ADMIN), no password required
- **Project Management**: PWB-compatible schema với projects, members, files
- **Live Session Management**: Create/join sessions, Agora channel integration
- **Agora Token Service**: Generate secure RTC tokens using official RtcTokenBuilder
- **Database Schema**: 8 entities (User, Project, ProjectFile, ProjectMember, LiveSession, SessionParticipant, SessionMessage, FileComment)
- **Demo Data**: Pre-seeded data với 6 users, 4 projects, 3 sessions

#### Frontend
- **DemoLoginPage**: Role-based quick login UI with TailwindCSS
- **ProjectDashboard**: Display projects, files, recent sessions, create demo session
- **LiveSessionRoom**: Full video call UI với Agora SDK integration
- **useAgora Hook**: Custom hook for channel management, track handling
- **Zustand Store**: Global state management cho user, projects, sessions
- **API Integration**: Complete REST client with demoAPI, projectAPI, liveSessionAPI

#### Video Call Features
- Token-based Agora authentication
- Local mic/camera control (mute/unmute)
- Participant grid layout
- Cleanup logic để prevent memory leaks
- React Strict Mode fix để prevent duplicate joins

### 🐛 Bug Fixes
- Fixed Agora App ID configuration (hardcoded trong application.yml)
- Added commons-codec dependency for Base64 encoding
- Fixed React Strict Mode causing duplicate channel joins
- Fixed EntityMapper field mapping issues
- Fixed nested user response structure handling

### 📝 Documentation
- Updated copilot-instructions.md với frontend completion status
- Updated frontend.instructions.md với Agora integration guidelines
- Added detailed API endpoint documentation
- Added environment variables configuration guide

### 🔧 Technical Changes
- Upgraded to React 19.1.1
- Integrated agora-rtc-sdk-ng v4.24.0
- Removed React.StrictMode wrapper to fix video call issues
- Added cleanup logic in useEffect hooks
- Updated API services to match new backend endpoints

### 📦 Dependencies
**Backend:**
- io.agora:authentication:2.0.0
- commons-codec:commons-codec:1.15

**Frontend:**
- agora-rtc-sdk-ng: ^4.24.0
- agora-rtc-react: ^2.5.0
- zustand: latest
- axios: latest
- lucide-react: latest

### 🚀 Next Steps
- [ ] WebSocket chat integration
- [ ] File upload/download với AWS S3
- [ ] Audio synchronization
- [ ] Session recording với Agora Cloud Recording
- [ ] Mobile responsive optimization
- [ ] Production deployment
