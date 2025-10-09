# WebRTC StudioSync - Database Schema

## 📊 Database Schema Overview

Database được thiết kế **PWB-compatible** (Producer Workbench), tập trung vào **Live Session** collaboration module. Schema hỗ trợ:
- ✅ Multi-role users (PRODUCER, CUSTOMER, ADMIN)
- ✅ Project management với file versioning
- ✅ Real-time collaboration sessions với Agora WebRTC
- ✅ Timeline comments trên audio files
- ✅ Session chat và participant management
- ✅ Demo mode với pre-seeded data

## �️ Entity-Relationship Diagram

```
users (8 tables total)
├─ 1. users (Multi-role: PRODUCER, CUSTOMER, ADMIN)
├─ 2. projects (Music production projects)
│   ├─ 3. project_members (Team roles & permissions)
│   ├─ 4. project_files (Audio files với versioning)
│   │   └─ 5. file_comments (Timeline comments)
│   └─ 6. live_sessions (Real-time WebRTC sessions)
│       ├─ 7. session_participants (Who's in the session)
│       └─ 8. session_messages (Chat during sessions)
```

## 📋 Table Details

### 1. `users` - Multi-Role Users
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    full_name VARCHAR(255),
    role ENUM('PRODUCER', 'CUSTOMER', 'ADMIN') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE',
    balance DECIMAL(15,2) DEFAULT 0.00,
    avatar_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_role (role),
    INDEX idx_status (status)
);
```
**Key Features:**
- Hỗ trợ 3 roles: PRODUCER (người sản xuất), CUSTOMER (khách hàng), ADMIN
- `balance`: Số dư tài khoản (PWB payment integration)
- `status`: Account status management

---

### 2. `projects` - Music Production Projects
```sql
CREATE TABLE projects (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    creator_id BIGINT NOT NULL,
    client_id BIGINT,
    status ENUM('PENDING', 'IN_PROGRESS', 'REVISION', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    genre VARCHAR(100),
    bpm INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (creator_id) REFERENCES users(id),
    FOREIGN KEY (client_id) REFERENCES users(id),
    INDEX idx_status (status),
    INDEX idx_creator (creator_id),
    INDEX idx_client (client_id)
);
```
**Key Features:**
- `creator_id`: Producer chịu trách nhiệm chính
- `client_id`: Client thuê producer
- `status`: Workflow tracking (PENDING → IN_PROGRESS → COMPLETED)
- `genre`, `bpm`: Music metadata

---

### 3. `project_members` - Team Collaboration
```sql
CREATE TABLE project_members (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    project_role ENUM('OWNER', 'CLIENT', 'COLLABORATOR') NOT NULL,
    revenue_share_percentage DECIMAL(5,2) DEFAULT 0.00,
    can_host_sessions BOOLEAN DEFAULT FALSE,
    can_upload_files BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_project_user (project_id, user_id),
    INDEX idx_role (project_role)
);
```
**Key Features:**
- `project_role`: OWNER (producer chính), CLIENT, COLLABORATOR
- `revenue_share_percentage`: PWB revenue sharing
- `can_host_sessions`: Permission to host live sessions
- `can_upload_files`: Permission to upload audio files

---

### 4. `project_files` - Audio File Management
```sql
CREATE TABLE project_files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT NOT NULL,
    original_filename VARCHAR(500) NOT NULL,
    stored_filename VARCHAR(500) NOT NULL,
    file_path VARCHAR(1000) NOT NULL,
    mime_type VARCHAR(100),
    file_size BIGINT,
    approval_status ENUM('PENDING', 'APPROVED', 'REJECTED', 'REVISION_NEEDED') DEFAULT 'PENDING',
    uploaded_by_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (uploaded_by_id) REFERENCES users(id),
    INDEX idx_project (project_id),
    INDEX idx_approval_status (approval_status)
);
```
**Key Features:**
- `original_filename`: Tên file gốc từ user
- `stored_filename`: UUID filename trên server
- `file_path`: Đường dẫn lưu trữ (local/S3)
- `approval_status`: Workflow approval (PENDING → APPROVED)

---

### 5. `file_comments` - Timeline Comments
```sql
CREATE TABLE file_comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    comment_text TEXT NOT NULL,
    comment_type ENUM('FEEDBACK', 'REVISION_REQUEST', 'APPROVAL', 'GENERAL') DEFAULT 'GENERAL',
    timestamp_seconds DECIMAL(10,3),
    parent_comment_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (file_id) REFERENCES project_files(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (parent_comment_id) REFERENCES file_comments(id),
    INDEX idx_file (file_id),
    INDEX idx_timestamp (timestamp_seconds)
);
```
**Key Features:**
- `timestamp_seconds`: Gắn comment vào timeline audio (VD: 45.5 giây)
- `comment_type`: Phân loại comment (FEEDBACK, REVISION_REQUEST, etc.)
- `parent_comment_id`: Threading support (reply to comments)

---

### 6. `live_sessions` - Real-time WebRTC Sessions
```sql
CREATE TABLE live_sessions (
    id VARCHAR(50) PRIMARY KEY,
    project_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    session_type ENUM('PROJECT_KICKOFF', 'MILESTONE_REVIEW', 'FEEDBACK_SESSION', 
                      'REVISION_PLANNING', 'FINAL_DELIVERY', 'CASUAL_CHECKIN') NOT NULL,
    status ENUM('SCHEDULED', 'ACTIVE', 'ENDED', 'CANCELLED') DEFAULT 'SCHEDULED',
    agora_channel_name VARCHAR(100) UNIQUE NOT NULL,
    scheduled_start TIMESTAMP,
    actual_start TIMESTAMP,
    actual_end TIMESTAMP,
    max_participants INT DEFAULT 8,
    current_participants INT DEFAULT 0,
    recording_enabled BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    INDEX idx_project (project_id),
    INDEX idx_status (status),
    INDEX idx_scheduled_start (scheduled_start)
);
```
**Key Features:**
- `id`: String UUID (không phải BIGINT auto-increment)
- `agora_channel_name`: Agora WebRTC channel name
- `session_type`: Loại session (KICKOFF, REVIEW, FEEDBACK, etc.)
- `status`: SCHEDULED → ACTIVE → ENDED
- `recording_enabled`: Cloud recording option (planned)

---

### 7. `session_participants` - Who's in the Session
```sql
CREATE TABLE session_participants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(50) NOT NULL,
    user_id BIGINT NOT NULL,
    participant_role ENUM('HOST', 'GUEST', 'OBSERVER') NOT NULL,
    invitation_status ENUM('INVITED', 'ACCEPTED', 'DECLINED', 'JOINED', 'LEFT') DEFAULT 'INVITED',
    agora_uid INT,
    audio_enabled BOOLEAN DEFAULT TRUE,
    video_enabled BOOLEAN DEFAULT TRUE,
    screen_sharing BOOLEAN DEFAULT FALSE,
    joined_at TIMESTAMP,
    left_at TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES live_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    UNIQUE KEY uk_session_user (session_id, user_id),
    INDEX idx_status (invitation_status)
);
```
**Key Features:**
- `participant_role`: HOST (can control session), GUEST, OBSERVER (view only)
- `invitation_status`: INVITED → ACCEPTED → JOINED → LEFT
- `agora_uid`: Agora SDK user ID (Integer, not String)
- Audio/video/screen sharing toggles

---

### 8. `session_messages` - Real-time Chat
```sql
CREATE TABLE session_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(50) NOT NULL,
    sender_id BIGINT NOT NULL,
    message_text TEXT NOT NULL,
    message_type ENUM('TEXT', 'SYSTEM', 'FILE_SHARE', 'TIMESTAMP_LINK', 'ACTION_NOTIFICATION') DEFAULT 'TEXT',
    metadata JSON,
    reply_to_message_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES live_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id),
    FOREIGN KEY (reply_to_message_id) REFERENCES session_messages(id),
    INDEX idx_session (session_id),
    INDEX idx_created_at (created_at)
);
```
**Key Features:**
- `message_text`: Chat content (không phải `content`)
- `message_type`: TEXT, SYSTEM, FILE_SHARE, TIMESTAMP_LINK, etc.
- `metadata`: JSON field cho rich content (file info, timestamp links)
- `reply_to_message_id`: Threading support

---

## 🔧 Setup Instructions

### 1. Database Creation
```sql
-- Create database with UTF-8 support
CREATE DATABASE webrtc_demo 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE webrtc_demo;

-- Tables will be auto-created by Hibernate on first run
-- Or manually run schema from demo-data.sql
```

### 2. Application Configuration
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/webrtc_demo?useSSL=false&serverTimezone=UTC
    username: root
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: update  # or 'validate' in production
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true

# Demo profile
spring.profiles.active: demo

# Agora Configuration
agora:
  app-id: ${AGORA_APP_ID:your_agora_app_id}
  app-certificate: ${AGORA_APP_CERTIFICATE:your_agora_certificate}
```

### 3. Demo Data Seeding
```bash
# Run Spring Boot app with demo profile
cd WebRTC
./mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo

# Demo data auto-seeds on startup:
# - 6 users (2 producers, 2 clients, 1 collaborator, 1 admin)
# - 4 projects (Pop, Lo-Fi, Commercial, Rock)
# - 3 live sessions (SCHEDULED, ENDED, ACTIVE)
# - Multiple audio files với timeline comments
```

### 4. Audio Files Setup (Optional)
```bash
# Create uploads directory
mkdir -p WebRTC/uploads/tracks

# Add sample MP3 files (hoặc upload qua API)
# Files sẽ được lưu với UUID filenames
```

---

## 🎭 Demo Data Overview

### Demo Users (Quick Login - No Password)
| ID | Username | Role | Email | Balance |
|----|----------|------|-------|---------|
| 1 | demo_producer | PRODUCER | alex@studiosync.com | $5,000 |
| 2 | demo_client | CUSTOMER | sarah@musiclabel.com | $10,000 |
| 3 | demo_producer_2 | PRODUCER | mike@beatmaker.com | $3,500 |
| 4 | demo_client_2 | CUSTOMER | emma@brandagency.com | $8,000 |
| 5 | demo_collaborator | PRODUCER | david@studio.com | $2,000 |
| 6 | demo_admin | ADMIN | admin@studiosync.com | $0 |

### Demo Projects
1. **"Tropical House Summer Mix"** - Pop Collaboration (IN_PROGRESS)
   - Producer: demo_producer | Client: demo_client
   - 3 audio files with timeline comments
   - Has SCHEDULED session

2. **"Midnight Lo-Fi Study Beats"** - Lo-Fi Review (REVISION)
   - Producer: demo_producer_2 | Client: demo_client_2  
   - 2 lo-fi tracks needing revision
   - Has ENDED session với chat history

3. **"Corporate Jingle Package"** - Commercial (COMPLETED)
   - Producer: demo_producer | Client: demo_client_2
   - Final approved jingle & background music

4. **"Indie Rock EP Demo"** - Rock Collaboration (IN_PROGRESS)
   - Producer: demo_producer_2 | Client: demo_client
   - Has ACTIVE live session (ready to join!)

### Demo Live Sessions
| Session ID | Project | Type | Status | Participants |
|------------|---------|------|--------|-------------|
| session_xxx_001 | Tropical House | PROJECT_KICKOFF | SCHEDULED | 2 invited |
| session_xxx_002 | Lo-Fi Beats | MILESTONE_REVIEW | ENDED | Chat history |
| session_xxx_003 | Indie Rock EP | FEEDBACK_SESSION | ACTIVE | Join now! |

---

## 🚀 Quick Start Demo Flow

### Scenario 1: Quick Login (No Password)
```sql
-- Create database
CREATE DATABASE studiosync_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE studiosync_demo;

-- Run the complete schema and demo data
SOURCE src/main/resources/demo-data.sql;
```

### 2. Application Properties
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/studiosync_demo
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Settings
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Demo Profile
spring.profiles.active=demo
```

### 3. Demo Audio Files Setup
```bash
# Create demo audio files directory
mkdir -p WebRTC/uploads/demo

# Add sample audio files (you can use any mp3 files for demo)
# Files should match the names in demo-data.sql:
# - demo_001_instrumental.mp3
# - demo_001_vocal.mp3
# - demo_001_reference.mp3
# - demo_002_lofi.mp3
# - demo_002_vinyl.mp3
# - demo_003_jingle.mp3
# - demo_003_background.mp3
# - demo_004_track01.mp3
# - demo_004_guitar.mp3
```

## 🎭 Demo Users & Scenarios

### Demo Users (No Password Required)
| Username | Role | Demo Token | Description |
|----------|------|------------|-------------|
| alex_producer | PRODUCER | PRODUCER_DEMO_001 | Primary producer, hosts sessions |
| sarah_client | CUSTOMER | CLIENT_DEMO_001 | Client for pop project |
| mike_producer | PRODUCER | PRODUCER_DEMO_002 | Secondary producer, lo-fi specialist |
| emma_client | CUSTOMER | CLIENT_DEMO_002 | Client for lo-fi and commercial projects |
| david_collab | PRODUCER | COLLAB_DEMO_001 | Collaborator on various projects |
| admin_demo | ADMIN | ADMIN_DEMO_001 | System administrator |

### Demo Projects
1. **Summer Vibes 2024** (Pop Collaboration)
   - Producer: Alex | Client: Sarah | Status: IN_PROGRESS
   - 3 audio files with timeline comments
   - Active review session available

2. **Midnight Study Beats** (Lo-Fi Review)
   - Producer: Mike | Client: Emma | Status: REVISION
   - 2 lo-fi tracks needing revision
   - Completed review session with chat history

3. **TechStart Brand Music** (Commercial Final)
   - Producer: Alex | Client: Emma | Status: COMPLETED
   - Final approved jingle and background music

4. **Indie Rock EP** (Rock Collaboration)
   - Producer: Mike | Client: Sarah | Status: IN_PROGRESS
   - Currently has active live session

### Demo Live Sessions
| Session ID | Project | Status | Demo Scenario |
|------------|---------|--------|---------------|
| DEMO_SESSION_001 | Summer Vibes | SCHEDULED | Pop collaboration review |
| DEMO_SESSION_002 | Lo-Fi Beats | ENDED | Completed revision planning |
| DEMO_SESSION_003 | Indie Rock | ACTIVE | Live project kickoff |

## 🚀 Quick Start Demo Flow

### Scenario 1: Join Active Session
```bash
# 1. Login as producer
POST /api/demo/login/PRODUCER
# Returns: alex_producer credentials

# 2. Get active projects
GET /api/demo/projects

# 3. Join active session
GET /api/sessions/DEMO_SESSION_003/join
# Returns: Agora token and session config
```

### Scenario 2: Review Session with Audio
```bash
# 1. Login as client
POST /api/demo/login/CLIENT
# Returns: sarah_client credentials

# 2. Get project files
GET /api/projects/1/files
# Returns: Audio files with timeline comments

# 3. Create new review session
POST /api/sessions/create
{
  "projectId": 1,
  "sessionType": "FEEDBACK_SESSION",
  "title": "Final Review Session"
}
```

### Scenario 3: File Upload & Comments
```bash
# 1. Upload new audio file
POST /api/projects/1/files/upload
Content-Type: multipart/form-data
# File + metadata

# 2. Add timeline comment
POST /api/files/{fileId}/comments
{
  "commentText": "Love this section!",
  "timestampSeconds": 45.5,
  "commentType": "FEEDBACK"
}
```

## 📋 API Endpoints Summary

### Authentication (Demo Mode)
- `POST /api/demo/login/{role}` - Quick login without password
- `GET /api/demo/users` - List all demo users

### Projects
- `GET /api/demo/projects` - Get all demo projects with files
- `GET /api/projects/{id}` - Get project details
- `GET /api/projects/{id}/files` - Get project files with comments

### Live Sessions  
- `POST /api/sessions/create` - Create new live session
- `GET /api/sessions/{id}/join` - Join session (get Agora token)
- `GET /api/sessions/{id}/participants` - Get session participants
- `POST /api/sessions/{id}/messages` - Send chat message

### Files & Comments
- `POST /api/projects/{id}/files/upload` - Upload audio file
- `GET /api/files/{id}/comments` - Get timeline comments
- `POST /api/files/{id}/comments` - Add new comment
- `GET /api/files/demo/{filename}` - Serve audio file

## 🎵 Database Features Showcase

### PWB Compatibility
- ✅ Same table structure as production PWB
- ✅ User roles: PRODUCER, CUSTOMER, ADMIN  
- ✅ Project workflow: PENDING → IN_PROGRESS → COMPLETED
- ✅ File versioning and approval system
- ✅ Timeline comments with threading support

### Live Session Features
- ✅ Agora WebRTC integration
- ✅ Real-time participant management
- ✅ Session chat with file sharing
- ✅ Synchronized audio playback control
- ✅ Permission-based access control

### Demo-Specific Features
- ✅ Quick login without passwords
- ✅ Pre-seeded realistic data
- ✅ Multiple collaboration scenarios
- ✅ Active sessions ready to join
- ✅ File serving from local storage

## 🔄 Migration to Production PWB

Khi sẵn sàng migrate về PWB chính:

1. **Add missing PWB tables**: contracts, milestones, transactions, etc.
2. **Populate milestone_id** trong project_files
3. **Link sessions** với contracts/milestones  
4. **Update file storage** từ local sang S3
5. **Add authentication** thay thế demo login
6. **Remove demo flags** và cleanup demo data

Database structure hoàn toàn tương thích, chỉ cần extend thêm tính năng PWB!

## 📞 Support

Nếu có vấn đề với database setup:
1. Check MySQL connection và permissions
2. Verify demo audio files tồn tại trong `/uploads/demo/`
3. Confirm demo-data.sql đã được execute thành công
4. Test demo login endpoints trước khi test live sessions
users (producer/client)
↓ creates/joins
projects (IN_PROGRESS)
↓ has members
project_members (OWNER/COLLABORATOR/CLIENT)
↓ join
🎥 LIVE_SESSIONS (NEW TABLE - CẦN THÊM)
↓ has
session_participants

