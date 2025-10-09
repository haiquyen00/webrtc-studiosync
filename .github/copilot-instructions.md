# WebRTC StudioSync - Nền Tảng Cộng Tác Âm Nhạc Thời Gian Thực

## Language
- Luôn sử dụng tiếng Việt trong giao tiếp

## Known Issues & TODOs
- Agora token expiration handling chưa implement (production: token expires sau 24h)
- Network reconnection logic cần cải thiện
- Mobile responsive chưa tối ưu
- AWS S3 file storage chưa setup (hiện tại dùng local storage)
- WebSocket chat chưa implement (UI đã có)
- Session recording chưa integrate Agora Cloud Recording
## ⚠️ Trạng Thái Dự Án
Đây là một nhánh nhỏ của dự án PWB (Producer Workbench) lớn hơn, được tách ra để triển khai riêng biệt tập trung vào tính năng Live Session collaboration giữa producers và clients.

**Dự án chính PWB**: Nền tảng cho phép clients thuê producers để sản xuất âm nhạc, quản lý projects, milestones, payments.

**Phần này (WebRTC StudioSync)**: Module cho phép demo, thảo luận và collaboration thời gian thực trong quá trình sản xuất âm nhạc thông qua video/audio calls và synchronized playback.

**Status**: ✅ **Backend Demo System hoàn thành** - Ready for frontend integration và production deployment.

## Tổng Quan Dự Án
Nền tảng web hỗ trợ cộng tác âm nhạc thời gian thực giữa producers và clients. Cho phép video/audio call chất lượng cao, đồng bộ phát âm thanh, và quản lý live sessions trong projects.

## Tech Stack
- **Backend**: Java Spring Boot 3.5.6, Spring Data JPA, Hibernate
- **Frontend**: React 18, TypeScript, Vite (chưa triển khai)
- **Real-time Communication**: Agora RTC SDK (không tự build WebRTC)
- **Audio Processing**: Web Audio API, Agora Audio Effects (planned)
- **Database**: MySQL 8.x (primary), Redis (planned for caching/sessions)
- **File Storage**: Local storage (demo), AWS S3 (planned for production)
- **Build Tools**: Maven 3.9+ (backend), npm/Vite (frontend)

## Agora Integration
Dự án sử dụng **Agora SDK** cho tất cả tính năng video/audio realtime thay vì tự implement WebRTC từ đầu.

### Agora Services Được Sử Dụng
- **Agora RTC (Video Calling)**: Video/audio calls giữa producers và clients
- **Agora Audio Effects**: Noise suppression, echo cancellation cho audio chất lượng cao
- **Agora Token Authentication**: Secure channel access với Agora tokens
- **Agora Cloud Recording** (planned): Ghi lại sessions để review sau

### Agora Configuration
- App ID: Lưu trong environment variables hoặc application.yml
- Token generation: Backend endpoint `/api/sessions/{sessionId}/token`
- Demo mode: Sử dụng demo_agora_app_id cho testing
- Hỗ trợ 2-8 participants mỗi channel
- Audio profile: MUSIC_STANDARD_STEREO (48kHz) - planned

## Kiến Trúc Hệ Thống
- **Backend**: Layered architecture (Controller → Service → Repository → Entity)
- **Frontend**: Component-based với custom hooks (chưa implement)
- **Database**: PWB-compatible schema với demo data
- **Real-time**: Agora SDK handles peer connections, backend chỉ generate tokens

## Tính Năng Đã Hoàn Thành ✅

### 1. **Demo Authentication System** ✅
- Quick login by role (PRODUCER, CUSTOMER, ADMIN)
- Demo users với pre-seeded data
- No password required (demo mode)
- API endpoints: `/api/demo/login`, `/api/demo/users`

### 2. **Project Management** ✅
- PWB-compatible project schema
- Projects with creator/client relationships
- Project members với roles và permissions
- Demo projects với realistic scenarios
- API endpoints: `/api/projects/*`, `/api/projects/demo`

### 3. **Live Session Management** ✅
- Create demo live sessions
- Session types: PROJECT_KICKOFF, MILESTONE_REVIEW, FEEDBACK_SESSION, etc.
- Session status tracking: SCHEDULED, ACTIVE, ENDED, CANCELLED
- Agora channel integration
- API endpoints: `/api/sessions/*`, `/api/sessions/demo/create`

### 4. **Agora WebRTC Integration** ✅
- Agora token generation service
- Channel name management
- Token expiration handling (basic)
- API endpoint: `/api/sessions/{sessionId}/token`

### 5. **Database Schema** ✅
- Users với roles (PRODUCER, CUSTOMER, ADMIN)
- Projects với PWB workflow support
- Project files với versioning và approval workflow
- Live sessions với Agora integration
- Session participants với permissions
- Session messages cho chat
- File comments với timestamps
- Demo data script với 6 users, 4 projects, 3 sessions

### 6. **Frontend Complete** ✅
- **DemoLoginPage**: Quick login by role, no password
- **ProjectDashboard**: List projects, view details, create sessions
- **LiveSessionRoom**: Video call UI với Agora SDK, mic/camera toggle, chat panel
- **useAgora Hook**: Channel join/leave, track management, error handling
- **Zustand Store**: Global state cho user, projects, sessions
- **API Integration**: Axios với demoAPI, projectAPI, liveSessionAPI

### 7. **Video Call Integration** ✅
- Agora RTC SDK client-side implementation
- Token-based authentication với backend
- Local mic/camera control (mute/unmute)
- Participant grid layout
- React Strict Mode fix (prevent duplicate joins)
- Cleanup logic để avoid memory leaks

## Tính Năng Đang Phát Triển 🚧

### Planned Features 📋
1. **File Upload/Download**: Local storage → AWS S3
2. **Real-time Chat**: WebSocket cho messaging trong sessions
3. **Audio Synchronization**: Web Audio API integration
4. **Session Recording**: Agora Cloud Recording
5. **Notifications**: Real-time notifications cho users
6. **Analytics**: Session duration, participant tracking

*Chú thích: ✅ Hoàn thành | 🚧 Đang làm | 📋 Planned*

## Cấu Trúc Dự Án
```
/backend (WebRTC/) # Spring Boot application
  /src/main/java/com/example/webrtc
    /controller # REST API endpoints
      - DemoController.java # Demo authentication
      - LiveSessionController.java # Session management
      - ProjectController.java # Project operations
      - HealthController.java # Health check
    /service # Business logic
      - DemoAuthService.java # Quick login by role
      - LiveSessionService.java # Session CRUD
      - ProjectService.java # Project management
      - AgoraTokenService.java # Token generation
    /repository # Data access layer
      - UserRepository.java
      - ProjectRepository.java
      - LiveSessionRepository.java
      - ProjectFileRepository.java
      - SessionParticipantRepository.java
      - SessionMessageRepository.java
      - FileCommentRepository.java
    /entity # JPA entities
      - User.java # Multi-role users
      - Project.java # Music projects
      - ProjectFile.java # Audio files
      - LiveSession.java # Real-time sessions
      - SessionParticipant.java # Participants
      - SessionMessage.java # Chat messages
      - FileComment.java # Timeline comments
      - ProjectMember.java # Project team
    /dto # Request/Response DTOs
    /config # Application configuration
      - AgoraConfig.java
      - CorsConfig.java
  /src/main/resources
    - application.yml # Main config
    - application-demo.yml # Demo profile
    - demo-data.sql # Database seed data
  /uploads/tracks # Local file storage (demo)

/frontend # React TypeScript SPA (chưa implement)
  /src
    /components # UI components (planned)
    /hooks # Custom hooks (planned)
    /services # API client (planned)
    /store # Global state (planned)
```
## Agora Integration Flow
1. User tham gia session → Frontend gọi `/api/sessions/{sessionId}/token`
2. Backend generate Agora RTC token với role (publisher/subscriber)
3. Frontend khởi tạo Agora client với token
4. Agora SDK tự động handle peer connections, audio/video streaming
5. Backend không cần maintain WebSocket signaling cho video/audio

## API Endpoints Đã Hoàn Thành ✅

### Demo Authentication
```http
POST /api/demo/login
Body: { "role": "PRODUCER" | "CUSTOMER" | "ADMIN" }
Response: { "id": 1, "username": "demo_producer", "role": "PRODUCER", ... }

GET /api/demo/users
Response: [{ "id": 1, "username": "demo_producer", ... }, ...]
```

### Project Management
```http
GET /api/projects
Response: [{ "id": 1, "title": "Tropical House Summer Mix", ... }, ...]

GET /api/projects/demo
Response: [{ "id": 1, "title": "Tropical House Summer Mix", ... }, ...]

GET /api/projects/{projectId}
Response: { "id": 1, "title": "...", "files": [...], "sessions": [...] }
```

### Live Session Management
```http
GET /api/sessions
Response: [{ "id": 1, "title": "Project Kickoff Discussion", ... }, ...]

POST /api/sessions/demo/create
Body: { "projectId": 1, "type": "PROJECT_KICKOFF" }
Response: { "id": 4, "channelName": "session_...", ... }

GET /api/sessions/{sessionId}
Response: { "id": 1, "title": "...", "participants": [...] }

GET /api/sessions/{sessionId}/token
Query: ?role=publisher|subscriber
Response: { "token": "007eJx...", "channelName": "session_..." }
```

## Quy Chuẩn Code
- **Java**: camelCase cho methods/fields, PascalCase cho classes
- **Database**: snake_case cho column names (user_id, created_at)
- **TypeScript**: Strict mode enabled, PascalCase cho components
- **Agora**: Luôn cleanup Agora client khi unmount components
- **Error Handling**: Try-catch cho Agora SDK calls, log errors chi tiết
- **JSON Serialization**: Sử dụng @JsonIgnoreProperties cho lazy-loaded entities

## Environment Variables Cần Thiết
```properties
# Backend (application.yml)
spring.datasource.url=jdbc:mysql://localhost:3306/webrtc_db
spring.datasource.username=root
spring.datasource.password=your_password
agora.app-id=3a2c847de57846c0bb2e9268d6fe20ea
agora.app-certificate=a4756dbb41124ec39a30443e42692408

# Frontend (.env)
VITE_API_BASE_URL=http://localhost:8080
VITE_AGORA_APP_ID=3a2c847de57846c0bb2e9268d6fe20ea
```
## Lệnh Build & Run
```powershell
# Backend
cd WebRTC
./mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo

# Frontend
cd frontend/WebRTC
npm install
npm run dev

# Tests
./mvnw.cmd test  # Backend unit tests
```

## Ghi Chú Quan Trọng
- Dự án ưu tiên tốc độ phát triển, code có thể chưa tối ưu
- Agora SDK đã handle hầu hết WebRTC complexity
- Tập trung vào business logic thay vì low-level networking
- Documentation đang được cập nhật dần
- Mọi thắc mắc về Agora integration có thể tham khảo tài liệu chính thức của Agora*Chú thích: ✅ Hoàn thành | 🚧 Đang làm | 📋 Planned*

## Cấu Trúc Dự Án
- Dự án ưu tiên tốc độ phát triển, code có thể chưa tối ưu
- Agora SDK đã handle hầu hết WebRTC complexity
- Tập trung vào business logic thay vì low-level networking
- Documentation đang được cập nhật dần
- Mọi thắc mắc về Agora integration có thể tham khảo tài liệu chính thức của Agora