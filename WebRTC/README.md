# WebRTC Backend — Essential API Calls

This file documents the main API calls required to operate sessions, participants, and track uploads.

## Authentication
- JWT in Authorization header for protected endpoints:
  ```
  Authorization: Bearer <token>
  ```
- If your app doesn't use auth, omit the header.

## Base URL
- Example: `http://localhost:3000/api`

## Main endpoints (concise)

### 1) Create session
- **POST** `/api/sessions/create`
- Body (JSON):
  ```json
  {
    "creatorName": "Alice",
    "creatorRole": "host"
  }
  ```
- Example curl:
  ```bash
  curl -X POST http://localhost:3000/api/sessions/create \
    -H "Content-Type: application/json" \
    -d '{"creatorName":"Alice","creatorRole":"host"}'
  ```
- Minimal response:
  ```json
  {
    "sessionId": 1,
    "channelName": "channel-abc123",
    "participantId": 10,
    "uid": 12345,
    "token": "<agora-token>"
  }
  ```

### 2) Join session
- **POST** `/api/sessions/{sessionId}/join`
- Body (JSON):
  ```json
  {
    "username": "Bob",
    "role": "participant"
  }
  ```
- Example curl:
  ```bash
  curl -X POST http://localhost:3000/api/sessions/1/join \
    -H "Content-Type: application/json" \
    -d '{"username":"Bob","role":"participant"}'
  ```
- Minimal response:
  ```json
  {
    "sessionId": 1,
    "channelName": "channel-abc123",
    "participantId": 11,
    "uid": 67890,
    "token": "<agora-token>"
  }
  ```

### 3) Get session info
- **GET** `/api/sessions/{sessionId}`
- Example curl:
  ```bash
  curl http://localhost:3000/api/sessions/1
  ```
- Minimal response:
  ```json
  {
    "id": 1,
    "channelName": "channel-abc123",
    "createdBy": "Alice",
    "startTime": "2025-09-30T10:00:00Z",
    "status": "active"
  }
  ```

### 4) List participants
- **GET** `/api/sessions/{sessionId}/participants`
- Example curl:
  ```bash
  curl http://localhost:3000/api/sessions/1/participants
  ```
- Minimal response (array):
  ```json
  [
    {
      "id": 10,
      "username": "Alice",
      "role": "host",
      "audioEnabled": true,
      "videoEnabled": true,
      "uid": 12345
    },
    {
      "id": 11,
      "username": "Bob",
      "role": "participant",
      "audioEnabled": true,
      "videoEnabled": false,
      "uid": 67890
    }
  ]
  ```

### 5) Toggle audio / video (participant)
- **PUT** `/api/sessions/participants/{participantId}/toggle-audio`
  and
  **PUT** `/api/sessions/participants/{participantId}/toggle-video`
- Example curl:
  ```bash
  curl -X PUT http://localhost:3000/api/sessions/participants/11/toggle-audio
  ```
- Response: `200 OK` (empty body)

### 6) End session
- **PUT** `/api/sessions/{sessionId}/end`
- Example curl:
  ```bash
  curl -X PUT http://localhost:3000/api/sessions/1/end
  ```
- Response: `200 OK` (empty body)

## Tracks (file upload/download)

### 1) Upload track
- **POST** `/api/tracks/{sessionId}/upload`
- Multipart form fields: `title`, `artist`, `file`
- Example curl:
  ```bash
  curl -X POST http://localhost:3000/api/tracks/1/upload \
    -F "title=MySong" -F "artist=ArtistName" -F "file=@/path/to/song.mp3"
  ```
- Minimal response:
  ```json
  {
    "id": 5,
    "title": "MySong",
    "artist": "ArtistName",
    "fileUrl": "/downloads/song.mp3",
    "fileSize": 1234567
  }
  ```

### 2) List tracks by session
- **GET** `/api/tracks/{sessionId}`
- Example curl:
  ```bash
  curl http://localhost:3000/api/tracks/1
  ```
- Response: array of track DTOs

### 3) Download track
- **GET** `/api/tracks/download/{fileName}`
- Example curl:
  ```bash
  curl -O http://localhost:3000/api/tracks/download/song.mp3
  ```

## Error responses
- `400` — validation error
- `401` — unauthorized
- `404` — not found
- `500` — server error
- Recommended error body:
  ```json
  {
    "error": true,
    "message": "Description"
  }
  ```

## Notes
- Replace placeholders (host, ports, tokens) with your environment values.
- The examples show the minimal fields returned by controllers; expand in real implementation as needed.
