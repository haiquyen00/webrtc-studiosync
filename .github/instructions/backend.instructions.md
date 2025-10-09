---
applyTo: "backend/**/*.java"
---

# Backend Development Guidelines

## Vai Trò Backend Với Agora
Backend **KHÔNG** implement signaling server. Chỉ cần:
1. Generate Agora RTC tokens
2. Manage business logic (projects, users, files)
3. Lưu trữ session metadata (không phải media streams)

## Layer Responsibilities

### Controller Layer
- **AgoraController**: Generate RTC tokens cho channels
- **ProjectController**: CRUD operations cho projects
- **FileController**: Upload/download files từ S3
- **UserController**: User profile, authentication

### Service Layer
- **AgoraService**: Wrapper cho Agora token generation
- **ProjectService**: Business logic cho project management
- **FileService**: S3 file operations, metadata management
- **UserService**: User management, authentication

### Repository Layer
- Spring Data JPA repositories
- Custom queries cho complex operations

## Agora Token Generation
- Sử dụng `RtcTokenBuilder` từ Agora SDK
- Tokens có expiration (24h)
- Lưu `appId` và `appCertificate` trong ENV variables

## Best Practices
- Validate channelName trước khi generate token
- Log tất cả token generation requests để audit
- Set token expiration hợp lý (1-24 hours)
- Không lưu Agora tokens trong database (chỉ lưu metadata)
- Handle token expiration ở frontend, backend chỉ generate mới
## Security
Phầnn authentication hiện tại chưa được triển khai vì đang là bản test, nhưng khi triển khai thực tế cần:
