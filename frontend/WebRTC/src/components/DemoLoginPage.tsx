import { useState } from 'react';
import { demoAPI } from '../services/api';
import { User, Music, Headphones, Shield } from 'lucide-react';

interface DemoLoginPageProps {
  onLoginSuccess: (user: any) => void;
}

export default function DemoLoginPage({ onLoginSuccess }: DemoLoginPageProps) {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleQuickLogin = async (role: 'PRODUCER' | 'CUSTOMER' | 'ADMIN') => {
    setLoading(true);
    setError(null);

    try {
      const response = await demoAPI.login(role);
      console.log('Login response:', response);
      
      // Extract user object from response
      const user = response.user || response;
      console.log('User extracted:', user);
      
      onLoginSuccess(user);
    } catch (err: any) {
      console.error('Login failed:', err);
      setError(err.response?.data?.message || 'Đăng nhập thất bại. Vui lòng kiểm tra backend.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-900 via-indigo-900 to-blue-900 flex items-center justify-center p-4">
      <div className="max-w-4xl w-full">
        {/* Header */}
        <div className="text-center mb-12">
          <div className="flex items-center justify-center gap-3 mb-4">
            <Music className="w-12 h-12 text-purple-400" />
            <h1 className="text-5xl font-bold text-white">WebRTC StudioSync</h1>
          </div>
          <p className="text-xl text-purple-200">
            Nền tảng cộng tác âm nhạc thời gian thực
          </p>
          <p className="text-sm text-purple-300 mt-2">
            🎵 Demo System - Quick Login by Role
          </p>
        </div>

        {/* Error Message */}
        {error && (
          <div className="bg-red-500/20 border border-red-500 text-red-200 px-4 py-3 rounded-lg mb-6">
            <p className="font-semibold">Lỗi đăng nhập:</p>
            <p className="text-sm">{error}</p>
          </div>
        )}

        {/* Role Selection Cards */}
        <div className="grid md:grid-cols-3 gap-6">
          {/* Producer Card */}
          <button
            onClick={() => handleQuickLogin('PRODUCER')}
            disabled={loading}
            className="bg-gradient-to-br from-purple-600 to-purple-800 hover:from-purple-500 hover:to-purple-700 
                     disabled:opacity-50 disabled:cursor-not-allowed
                     text-white rounded-xl p-8 shadow-2xl transform transition-all duration-200 
                     hover:scale-105 hover:shadow-purple-500/50 active:scale-95"
          >
            <div className="flex flex-col items-center gap-4">
              <div className="bg-white/20 rounded-full p-4">
                <Headphones className="w-12 h-12" />
              </div>
              <h2 className="text-2xl font-bold">Producer</h2>
              <p className="text-purple-200 text-sm text-center">
                Nhà sản xuất âm nhạc<br/>
                Host sessions, upload files
              </p>
              <div className="mt-4 text-xs bg-white/10 px-3 py-1 rounded-full">
                demo_producer
              </div>
            </div>
          </button>

          {/* Customer Card */}
          <button
            onClick={() => handleQuickLogin('CUSTOMER')}
            disabled={loading}
            className="bg-gradient-to-br from-blue-600 to-blue-800 hover:from-blue-500 hover:to-blue-700 
                     disabled:opacity-50 disabled:cursor-not-allowed
                     text-white rounded-xl p-8 shadow-2xl transform transition-all duration-200 
                     hover:scale-105 hover:shadow-blue-500/50 active:scale-95"
          >
            <div className="flex flex-col items-center gap-4">
              <div className="bg-white/20 rounded-full p-4">
                <User className="w-12 h-12" />
              </div>
              <h2 className="text-2xl font-bold">Customer</h2>
              <p className="text-blue-200 text-sm text-center">
                Khách hàng<br/>
                Tạo projects, join sessions
              </p>
              <div className="mt-4 text-xs bg-white/10 px-3 py-1 rounded-full">
                demo_customer
              </div>
            </div>
          </button>

          {/* Admin Card */}
          <button
            onClick={() => handleQuickLogin('ADMIN')}
            disabled={loading}
            className="bg-gradient-to-br from-indigo-600 to-indigo-800 hover:from-indigo-500 hover:to-indigo-700 
                     disabled:opacity-50 disabled:cursor-not-allowed
                     text-white rounded-xl p-8 shadow-2xl transform transition-all duration-200 
                     hover:scale-105 hover:shadow-indigo-500/50 active:scale-95"
          >
            <div className="flex flex-col items-center gap-4">
              <div className="bg-white/20 rounded-full p-4">
                <Shield className="w-12 h-12" />
              </div>
              <h2 className="text-2xl font-bold">Admin</h2>
              <p className="text-indigo-200 text-sm text-center">
                Quản trị viên<br/>
                Full access, manage system
              </p>
              <div className="mt-4 text-xs bg-white/10 px-3 py-1 rounded-full">
                demo_admin
              </div>
            </div>
          </button>
        </div>

        {/* Loading Spinner */}
        {loading && (
          <div className="text-center mt-8">
            <div className="inline-block animate-spin rounded-full h-8 w-8 border-4 border-purple-500 border-t-transparent"></div>
            <p className="text-purple-200 mt-2">Đang đăng nhập...</p>
          </div>
        )}

        {/* Footer Info */}
        <div className="mt-12 text-center text-purple-300 text-sm">
          <p>✨ Demo Mode - Không cần mật khẩu</p>
          <p className="mt-2">
            Backend API: <code className="bg-white/10 px-2 py-1 rounded">http://localhost:8080/api</code>
          </p>
        </div>
      </div>
    </div>
  );
}
