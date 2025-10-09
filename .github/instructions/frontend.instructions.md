---
applyTo: "frontend/**/*.{ts,tsx}"
---

# Frontend Development Guidelines - Agora Integration

## Tech Stack
- **React 19.1.1** + TypeScript + Vite
- **Agora SDK**: agora-rtc-sdk-ng v4.24.0, agora-rtc-react v2.5.0
- **State Management**: Zustand
- **HTTP Client**: Axios
- **UI**: TailwindCSS + Lucide Icons

## Installation
```bash
npm install agora-rtc-react agora-rtc-sdk-ng zustand axios lucide-react
```

## Component Structure ✅
- **DemoLoginPage**: Quick login by role (PRODUCER/CUSTOMER/ADMIN), no password
- **ProjectDashboard**: Display projects, files, recentSessions, create demo session
- **LiveSessionRoom**: Video call UI với Agora SDK, participant grid, chat panel

## Custom Hooks ✅
- **useAgora**: Manage Agora client, join/leave channel, local tracks (mic/camera)

