# Hướng dẫn push code lên repository

## Sau khi tạo repository trên GitHub/GitLab:

### 1. Thêm remote repository:
```bash
git remote add origin [URL_REPOSITORY_CỦA_BẠN]
```

Ví dụ:
```bash
git remote add origin https://github.com/username/webrtc-studiosync.git
```

### 2. Đổi tên branch chính thành main (khuyến nghị):
```bash
git branch -M main
```

### 3. Push code lên repository:
```bash
git push -u origin main
```

## Lưu ý quan trọng:
✅ File .env đã được loại trừ khỏi commit
✅ Các thư mục target/, node_modules/ cũng được ignore
✅ Code đã sẵn sàng để push

## Cấu trúc dự án được commit:
- Backend (Spring Boot): WebRTC/
- Frontend (React): frontend/WebRTC/
- Configuration files và source code
- Không bao gồm file .env và các file build

Cung cấp URL repository để tôi giúp bạn hoàn tất việc push!
