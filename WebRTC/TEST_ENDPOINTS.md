# API Testing Guide - WebRTC StudioSync

## 🎯 Base URL
```
http://localhost:8080
```

## 📋 API Endpoints Overview

### 1️⃣ Demo Authentication APIs

#### **POST** `/api/demo/login` 
Quick login by role - Main demo endpoint

**Request:**
```json
{
  "role": "PRODUCER"
}
```

**Response:**
```json
{
  "success": true,
  "user": {
    "id": 1,
    "email": "producer@demo.com",
    "username": "demo_producer",
    "fullName": "Demo Producer",
    "role": "PRODUCER",
    "status": "ACTIVE",
    "balance": 50000.00,
    "phoneNumber": null,
    "avatarUrl": null,
    "bio": "Professional music producer",
    "createdAt": "2024-01-15T10:00:00",
    "lastLoginAt": null
  },
  "token": "demo_token_1",
  "message": "Demo login successful for role: PRODUCER"
}
```

**Available Roles:**
- `PRODUCER`
- `CUSTOMER`
- `ADMIN`

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/demo/login \
  -H "Content-Type: application/json" \
  -d '{"role": "PRODUCER"}'
```

---

#### **GET** `/api/demo/users`
Get all demo users

**Response:**
```json
{
  "success": true,
  "users": [
    {
      "id": 1,
      "email": "producer@demo.com",
      "username": "demo_producer",
      "fullName": "Demo Producer",
      "role": "PRODUCER",
      "status": "ACTIVE",
      "balance": 50000.00,
      ...
    },
    {
      "id": 2,
      "email": "client@demo.com",
      "username": "demo_client",
      "fullName": "Demo Client",
      "role": "CUSTOMER",
      "status": "ACTIVE",
      "balance": 100000.00,
      ...
    }
  ],
  "total": 6
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/demo/users
```

---

#### **GET** `/api/demo/users/{role}`
Get demo users by role

**Example:** `/api/demo/users/PRODUCER`

**Response:**
```json
{
  "success": true,
  "role": "PRODUCER",
  "users": [
    {
      "id": 1,
      "username": "demo_producer",
      "fullName": "Demo Producer",
      "role": "PRODUCER",
      ...
    },
    {
      "id": 3,
      "username": "alex_producer",
      "fullName": "Alex Rodriguez",
      "role": "PRODUCER",
      ...
    }
  ],
  "total": 2
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/demo/users/PRODUCER
```

---

### 2️⃣ Project Management APIs

#### **GET** `/api/projects`
Get all projects (summary view)

**Response:**
```json
[
  {
    "id": 1,
    "title": "Tropical House Summer Mix",
    "description": "Upbeat tropical house track for summer campaign",
    "genre": "Tropical House",
    "bpm": 128,
    "status": "IN_PROGRESS",
    "budget": 5000.00,
    "deadline": "2024-03-01T00:00:00",
    "creatorId": 1,
    "creatorUsername": "demo_producer",
    "creatorFullName": "Demo Producer",
    "clientId": 2,
    "clientUsername": "demo_client",
    "clientFullName": "Demo Client",
    "createdAt": "2024-01-20T10:00:00",
    "updatedAt": "2024-01-20T10:00:00",
    "fileCount": 3,
    "sessionCount": 2,
    "memberCount": 0
  }
]
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/projects
```

---

#### **GET** `/api/projects/demo`
Get demo projects only

**Response:** Same as `/api/projects` but filtered for demo data

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/projects/demo
```

---

#### **GET** `/api/projects/{id}`
Get project details by ID (detailed view with files, sessions, members)

**Example:** `/api/projects/1`

**Response:**
```json
{
  "id": 1,
  "title": "Tropical House Summer Mix",
  "description": "Upbeat tropical house track for summer campaign",
  "genre": "Tropical House",
  "bpm": 128,
  "status": "IN_PROGRESS",
  "budget": 5000.00,
  "deadline": "2024-03-01T00:00:00",
  "creator": {
    "id": 1,
    "username": "demo_producer",
    "fullName": "Demo Producer",
    "role": "PRODUCER",
    ...
  },
  "client": {
    "id": 2,
    "username": "demo_client",
    "fullName": "Demo Client",
    "role": "CUSTOMER",
    ...
  },
  "createdAt": "2024-01-20T10:00:00",
  "updatedAt": "2024-01-20T10:00:00",
  "files": [
    {
      "id": 1,
      "fileName": "tropical_house_v1.mp3",
      "fileType": "audio/mpeg",
      "fileSize": 5242880,
      "filePath": "/uploads/tracks/...",
      "version": 1,
      "status": "APPROVED",
      "durationSeconds": 180,
      "sampleRate": 44100,
      "bitRate": 320,
      "uploaderId": 1,
      "uploaderUsername": "demo_producer",
      "uploadedAt": "2024-01-20T11:00:00",
      "commentCount": 0
    }
  ],
  "recentSessions": [
    {
      "id": 1,
      "title": "Project Kickoff Discussion",
      "type": "PROJECT_KICKOFF",
      "status": "ENDED",
      ...
    }
  ],
  "members": []
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/projects/1
```

---

#### **GET** `/api/projects/user/{userId}`
Get projects by user ID

**Example:** `/api/projects/user/1`

**Response:** Array of project summaries

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/projects/user/1
```

---

#### **POST** `/api/projects/demo/create`
Create a demo project

**Request Parameters:**
- `title` (string): Project title
- `description` (string): Project description
- `creatorId` (long): Producer user ID
- `clientId` (long): Client user ID

**Response:** Project detail DTO

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/projects/demo/create?title=New+EDM+Track&description=High+energy+EDM&creatorId=1&clientId=2"
```

---

### 3️⃣ Live Session APIs

#### **GET** `/api/sessions/demo`
Get all demo live sessions (summary view)

**Response:**
```json
[
  {
    "id": 1,
    "title": "Project Kickoff Discussion",
    "description": "Initial project discussion and requirements gathering",
    "type": "PROJECT_KICKOFF",
    "status": "ENDED",
    "channelName": "session_tropical_kickoff",
    "scheduledStartTime": "2024-01-20T14:00:00",
    "actualStartTime": "2024-01-20T14:05:00",
    "endTime": "2024-01-20T15:30:00",
    "maxParticipants": 8,
    "currentParticipants": 0,
    "projectId": 1,
    "projectTitle": "Tropical House Summer Mix",
    "hostId": 1,
    "hostUsername": "demo_producer",
    "createdAt": "2024-01-20T13:00:00",
    "participantCount": 2,
    "messageCount": 0
  }
]
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/sessions/demo
```

---

#### **GET** `/api/sessions/{sessionId}`
Get session details by ID (detailed view with participants, messages)

**Example:** `/api/sessions/1`

**Response:**
```json
{
  "id": 1,
  "title": "Project Kickoff Discussion",
  "description": "Initial project discussion and requirements gathering",
  "type": "PROJECT_KICKOFF",
  "status": "ENDED",
  "channelName": "session_tropical_kickoff",
  "scheduledStartTime": "2024-01-20T14:00:00",
  "actualStartTime": "2024-01-20T14:05:00",
  "endTime": "2024-01-20T15:30:00",
  "maxParticipants": 8,
  "currentParticipants": 0,
  "recordingEnabled": true,
  "recordingUrl": null,
  "projectId": 1,
  "projectTitle": "Tropical House Summer Mix",
  "host": {
    "id": 1,
    "username": "demo_producer",
    "fullName": "Demo Producer",
    ...
  },
  "createdAt": "2024-01-20T13:00:00",
  "updatedAt": "2024-01-20T15:30:00",
  "participants": [
    {
      "id": 1,
      "userId": 1,
      "username": "demo_producer",
      "fullName": "Demo Producer",
      "avatarUrl": null,
      "role": "HOST",
      "status": "LEFT",
      "agoraUid": "agora_producer_001",
      "audioEnabled": true,
      "videoEnabled": true,
      "screenSharing": false,
      "joinedAt": "2024-01-20T14:05:00",
      "leftAt": "2024-01-20T15:30:00"
    }
  ],
  "recentMessages": []
}
```

**cURL Example:**
```bash
curl -X GET http://localhost:8080/api/sessions/1
```

---

#### **POST** `/api/sessions/demo/create`
Create a demo live session

**Request Parameters:**
- `title` (string): Session title
- `projectId` (long): Project ID
- `hostId` (long): Host user ID

**Response:** Session detail DTO

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/sessions/demo/create?title=Quick+Feedback+Session&projectId=1&hostId=1"
```

---

#### **POST** `/api/sessions/{sessionId}/start`
Start a session and get Agora token

**Example:** `/api/sessions/1/start`

**Response:**
```json
{
  "session": {
    "id": 1,
    "title": "Project Kickoff Discussion",
    "status": "ACTIVE",
    ...
  },
  "agoraToken": "007eJxSYBBbsMMnKrXx+ey...",
  "channelName": "session_tropical_kickoff"
}
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/sessions/1/start
```

---

#### **POST** `/api/sessions/{sessionId}/end`
End a session

**Example:** `/api/sessions/1/end`

**Response:** Session detail DTO with status = "ENDED"

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/sessions/1/end
```

---

#### **GET** `/api/sessions/{sessionId}/token`
Get Agora RTC token for joining session

**Example:** `/api/sessions/1/token`

**Query Parameters (optional):**
- `role` (string): `publisher` or `subscriber` (default: publisher)

**Response:**
```json
{
  "token": "007eJxSYBBbsMMnKrXx+ey...",
  "channelName": "session_tropical_kickoff"
}
```

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/sessions/1/token?role=publisher"
```

---

## 🧪 Testing Workflow

### 1. Login as Producer
```bash
curl -X POST http://localhost:8080/api/demo/login \
  -H "Content-Type: application/json" \
  -d '{"role": "PRODUCER"}'
```

### 2. Get All Projects
```bash
curl -X GET http://localhost:8080/api/projects/demo
```

### 3. Get Project Details
```bash
curl -X GET http://localhost:8080/api/projects/1
```

### 4. Get All Sessions
```bash
curl -X GET http://localhost:8080/api/sessions/demo
```

### 5. Get Session Details
```bash
curl -X GET http://localhost:8080/api/sessions/1
```

### 6. Create New Session
```bash
curl -X POST "http://localhost:8080/api/sessions/demo/create?title=New+Session&projectId=1&hostId=1"
```

### 7. Get Agora Token
```bash
curl -X GET "http://localhost:8080/api/sessions/1/token?role=publisher"
```

---

## 📊 Response Size Optimization

### ✅ Before (Entity Response)
- User entity: ~2KB with all relationships
- Project entity: ~15KB with nested files, sessions, members
- Session entity: ~10KB with all participants and messages

### ✅ After (DTO Response)
- UserResponseDto: ~500 bytes (no password, no relationships)
- ProjectSummaryDto: ~800 bytes (counts only, no nested data)
- ProjectDetailDto: ~5KB (controlled nested data)
- SessionSummaryDto: ~600 bytes (counts only)
- SessionDetailDto: ~3KB (limited to 50 recent messages)

**Average reduction: ~60-70% smaller responses** 🎉

---

## 🔍 Testing Tips

1. **Use Postman Collection**: Import these cURL commands into Postman for easier testing
2. **Check Response Size**: Compare old vs new API responses
3. **Test Pagination**: For large datasets, responses are now manageable
4. **Validate Required Fields**: Only essential data is exposed
5. **Security Check**: No passwordHash in responses ✅

---

## 🐛 Troubleshooting

### Issue: 404 Not Found
- Check if backend is running on port 8080
- Verify endpoint URL is correct

### Issue: 400 Bad Request
- Check request parameters format
- Ensure required fields are provided

### Issue: Empty Response
- Check if demo data is seeded in database
- Run `demo-data.sql` script if needed

### Issue: Compilation Error
- Rebuild project: `./mvnw.cmd clean install`
- Check if all DTOs are compiled

---

## 📝 Demo Data Available

### Users (6 total)
- ID 1: demo_producer (PRODUCER)
- ID 2: demo_client (CUSTOMER)
- ID 3: alex_producer (PRODUCER)
- ID 4: sarah_client (CUSTOMER)
- ID 5: mike_collaborator (CUSTOMER)
- ID 6: admin_user (ADMIN)

### Projects (4 total)
- ID 1: Tropical House Summer Mix
- ID 2: Deep House Night Club
- ID 3: Future Bass Anthem
- ID 4: Chill Lo-Fi Beats

### Sessions (3 total)
- ID 1: Project Kickoff Discussion (Project 1)
- ID 2: First Draft Review Session (Project 1)
- ID 3: Deep House Feedback Call (Project 2)

---

## ✅ API Optimization Summary

**Changes Made:**
1. ✅ Created 9 Response DTOs (UserResponseDto, ProjectSummaryDto, ProjectDetailDto, etc.)
2. ✅ Created EntityMapper utility with manual mapping
3. ✅ Updated DemoController to return UserResponseDto
4. ✅ Updated ProjectController to return ProjectSummaryDto/ProjectDetailDto
5. ✅ Updated LiveSessionController to return SessionSummaryDto/SessionDetailDto
6. ✅ Removed sensitive data (passwordHash)
7. ✅ Removed unnecessary nested relationships
8. ✅ Added counts instead of full collections
9. ✅ Limited messages/sessions to recent only

**Result:** Clean, lightweight API responses ready for frontend integration! 🚀
