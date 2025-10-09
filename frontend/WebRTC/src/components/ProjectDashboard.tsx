import { useState, useEffect } from 'react';
import { projectAPI, liveSessionAPI } from '../services/api';
import { Music, Calendar, Users, Video, Play, Clock, User, LogOut } from 'lucide-react';

interface ProjectDashboardProps {
  currentUser: any;
  onLogout: () => void;
  onJoinSession: (sessionId: string, project: any) => void;
}

export default function ProjectDashboard({ currentUser, onLogout, onJoinSession }: ProjectDashboardProps) {
  const [projects, setProjects] = useState<any[]>([]);
  const [selectedProject, setSelectedProject] = useState<any | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Debug: Log currentUser on every render
  console.log('ProjectDashboard rendered with currentUser:', currentUser);

  useEffect(() => {
    loadProjects();
  }, []);

  const loadProjects = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await projectAPI.getDemoProjects();
      setProjects(data);
      console.log('Projects loaded:', data);
    } catch (err: any) {
      console.error('Failed to load projects:', err);
      setError('Không thể tải danh sách projects. Vui lòng kiểm tra backend.');
    } finally {
      setLoading(false);
    }
  };

  const loadProjectDetail = async (projectId: number) => {
    try {
      const data = await projectAPI.getProjectById(projectId);
      setSelectedProject(data);
      console.log('Project detail loaded:', data);
    } catch (err: any) {
      console.error('Failed to load project detail:', err);
      setError('Không thể tải chi tiết project.');
    }
  };

  const handleJoinSession = (sessionId: string) => {
    onJoinSession(sessionId, selectedProject);
  };

  const createDemoSession = async () => {
    if (!selectedProject || !currentUser) {
      console.log('Missing data:', { selectedProject, currentUser });
      return;
    }
    
    // Extract user ID from nested structure
    const userId = currentUser.user?.id || currentUser.id;
    
    console.log('Creating session for:', {
      title: `Demo Session - ${selectedProject.title}`,
      projectId: selectedProject.id,
      hostId: userId,
      currentUser
    });
    
    setLoading(true);
    try {
      const newSession = await liveSessionAPI.createDemoSession(
        `Demo Session - ${selectedProject.title}`,
        selectedProject.id,
        userId
      );
      console.log('Demo session created:', newSession);
      // Reload project detail to get updated sessions
      await loadProjectDetail(selectedProject.id);
      alert('✅ Demo session đã được tạo! Bây giờ bạn có thể tham gia.');
    } catch (err: any) {
      console.error('Failed to create demo session:', err);
      alert('❌ Không thể tạo demo session: ' + (err.message || 'Unknown error'));
    } finally {
      setLoading(false);
    }
  };

  const getSessionStatusBadge = (status: string) => {
    const styles = {
      SCHEDULED: 'bg-yellow-500/20 text-yellow-300 border-yellow-500',
      ACTIVE: 'bg-green-500/20 text-green-300 border-green-500',
      ENDED: 'bg-gray-500/20 text-gray-300 border-gray-500',
      CANCELLED: 'bg-red-500/20 text-red-300 border-red-500',
    };
    return styles[status as keyof typeof styles] || styles.SCHEDULED;
  };

  const getSessionTypeLabel = (type: string) => {
    const labels: Record<string, string> = {
      PROJECT_KICKOFF: '🚀 Khởi động',
      MILESTONE_REVIEW: '📊 Review Milestone',
      FEEDBACK_SESSION: '💬 Feedback',
      MIXING_SESSION: '🎚️ Mixing',
      MASTERING_SESSION: '✨ Mastering',
      GENERAL_DISCUSSION: '💡 Thảo luận',
    };
    return labels[type] || type;
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-purple-900 via-indigo-900 to-blue-900 flex items-center justify-center">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-12 w-12 border-4 border-purple-500 border-t-transparent"></div>
          <p className="text-purple-200 mt-4">Đang tải projects...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-900 via-indigo-900 to-blue-900 p-6">
      {/* Header */}
      <div className="max-w-7xl mx-auto mb-8">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-4">
            <Music className="w-10 h-10 text-purple-400" />
            <div>
              <h1 className="text-3xl font-bold text-white">My Projects</h1>
              <p className="text-purple-200">
                Chào mừng, {currentUser.user?.fullName || currentUser.fullName || currentUser.user?.username || currentUser.username}
              </p>
            </div>
          </div>
          <button
            onClick={onLogout}
            className="flex items-center gap-2 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg transition-colors"
          >
            <LogOut className="w-4 h-4" />
            Đăng xuất
          </button>
        </div>
      </div>

      {/* Error Message */}
      {error && (
        <div className="max-w-7xl mx-auto mb-6">
          <div className="bg-red-500/20 border border-red-500 text-red-200 px-4 py-3 rounded-lg">
            {error}
          </div>
        </div>
      )}

      <div className="max-w-7xl mx-auto grid lg:grid-cols-3 gap-6">
        {/* Projects List */}
        <div className="lg:col-span-1 space-y-4">
          <h2 className="text-xl font-bold text-white mb-4">📁 Danh sách Projects</h2>
          {projects.map((project) => (
            <div
              key={project.id}
              onClick={() => loadProjectDetail(project.id)}
              className={`bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl p-4 cursor-pointer
                         transition-all duration-200 hover:bg-white/20 hover:scale-105
                         ${selectedProject?.id === project.id ? 'ring-2 ring-purple-400' : ''}`}
            >
              <h3 className="text-lg font-semibold text-white mb-2">{project.title}</h3>
              <p className="text-purple-200 text-sm mb-3 line-clamp-2">{project.description}</p>
              <div className="flex items-center gap-4 text-xs text-purple-300">
                <span className="flex items-center gap-1">
                  <Music className="w-3 h-3" />
                  {project.genre || 'N/A'}
                </span>
                <span className="flex items-center gap-1">
                  <Users className="w-3 h-3" />
                  {project.memberCount || 0} members
                </span>
              </div>
              <div className="mt-2">
                <span className={`text-xs px-2 py-1 rounded-full ${
                  project.status === 'ACTIVE' ? 'bg-green-500/20 text-green-300' :
                  project.status === 'COMPLETED' ? 'bg-blue-500/20 text-blue-300' :
                  'bg-yellow-500/20 text-yellow-300'
                }`}>
                  {project.status}
                </span>
              </div>
            </div>
          ))}
        </div>

        {/* Project Detail */}
        <div className="lg:col-span-2">
          {selectedProject ? (
            <div className="space-y-6">
              {/* Project Info */}
              <div className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl p-6">
                <h2 className="text-2xl font-bold text-white mb-4">{selectedProject.title}</h2>
                <p className="text-purple-200 mb-4">{selectedProject.description}</p>
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <span className="text-purple-300">Status:</span>
                    <span className="ml-2 text-white font-semibold">{selectedProject.status}</span>
                  </div>
                  <div>
                    <span className="text-purple-300">Genre:</span>
                    <span className="ml-2 text-white font-semibold">{selectedProject.genre || 'N/A'}</span>
                  </div>
                  <div>
                    <span className="text-purple-300">BPM:</span>
                    <span className="ml-2 text-white font-semibold">{selectedProject.bpm || 'N/A'}</span>
                  </div>
                  <div>
                    <span className="text-purple-300">Creator:</span>
                    <span className="ml-2 text-white font-semibold">{selectedProject.creatorUsername}</span>
                  </div>
                </div>
              </div>

              {/* Live Sessions */}
              <div className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl p-6">
                <div className="flex items-center justify-between mb-4">
                  <h3 className="text-xl font-bold text-white flex items-center gap-2">
                    <Video className="w-5 h-5 text-purple-400" />
                    Live Sessions ({selectedProject.recentSessions?.length || 0})
                  </h3>
                  <button
                    onClick={createDemoSession}
                    disabled={loading}
                    className="flex items-center gap-2 bg-green-600 hover:bg-green-700 disabled:bg-gray-600 
                             text-white px-4 py-2 rounded-lg transition-colors text-sm"
                  >
                    <Play className="w-4 h-4" />
                    Tạo Demo Session
                  </button>
                </div>
                {selectedProject.recentSessions && selectedProject.recentSessions.length > 0 ? (
                  <div className="space-y-3">
                    {selectedProject.recentSessions.map((session: any) => (
                      <div
                        key={session.id}
                        className="bg-white/5 border border-white/10 rounded-lg p-4 hover:bg-white/10 transition-colors"
                      >
                        <div className="flex items-start justify-between mb-3">
                          <div className="flex-1">
                            <h4 className="text-white font-semibold mb-1">{session.title}</h4>
                            <p className="text-purple-200 text-sm mb-2">{session.description}</p>
                            <div className="flex items-center gap-3 text-xs text-purple-300">
                              <span>{getSessionTypeLabel(session.sessionType || session.type)}</span>
                              <span className="flex items-center gap-1">
                                <Users className="w-3 h-3" />
                                {session.currentParticipants || 0}/{session.maxParticipants || 8}
                              </span>
                              {session.scheduledStart && (
                                <span className="flex items-center gap-1">
                                  <Clock className="w-3 h-3" />
                                  {new Date(session.scheduledStart).toLocaleString('vi-VN')}
                                </span>
                              )}
                            </div>
                          </div>
                          <span className={`text-xs px-3 py-1 rounded-full border ${getSessionStatusBadge(session.status)}`}>
                            {session.status}
                          </span>
                        </div>
                        <button
                          onClick={() => handleJoinSession(session.id)}
                          disabled={session.status === 'ENDED' || session.status === 'CANCELLED'}
                          className="w-full flex items-center justify-center gap-2 bg-purple-600 hover:bg-purple-700 
                                   disabled:bg-gray-600 disabled:cursor-not-allowed
                                   text-white px-4 py-2 rounded-lg transition-colors"
                        >
                          <Play className="w-4 h-4" />
                          {session.status === 'ACTIVE' ? 'Tham gia ngay' : 
                           session.status === 'SCHEDULED' ? 'Tham gia (Đã lên lịch)' : 
                           'Session đã kết thúc'}
                        </button>
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-purple-300 text-center py-8">Chưa có live session nào</p>
                )}
              </div>

              {/* Project Files */}
              <div className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl p-6">
                <h3 className="text-xl font-bold text-white mb-4 flex items-center gap-2">
                  <Music className="w-5 h-5 text-purple-400" />
                  Project Files ({selectedProject.files?.length || 0})
                </h3>
                {selectedProject.files && selectedProject.files.length > 0 ? (
                  <div className="space-y-2">
                    {selectedProject.files.map((file: any) => (
                      <div
                        key={file.id}
                        className="bg-white/5 border border-white/10 rounded-lg p-3 flex items-center justify-between"
                      >
                        <div className="flex items-center gap-3">
                          <Music className="w-4 h-4 text-purple-400" />
                          <div>
                            <p className="text-white text-sm font-medium">{file.originalFilename}</p>
                            <p className="text-purple-300 text-xs">
                              {file.uploaderUsername} • {file.approvalStatus} • {new Date(file.createdAt).toLocaleDateString('vi-VN')}
                            </p>
                          </div>
                        </div>
                        <span className={`text-xs px-2 py-1 rounded-full ${
                          file.approvalStatus === 'APPROVED' ? 'bg-green-500/20 text-green-300' :
                          file.approvalStatus === 'PENDING' ? 'bg-yellow-500/20 text-yellow-300' :
                          'bg-red-500/20 text-red-300'
                        }`}>
                          {file.approvalStatus}
                        </span>
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-purple-300 text-center py-8">Chưa có file nào</p>
                )}
              </div>
            </div>
          ) : (
            <div className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl p-12 text-center">
              <Music className="w-16 h-16 text-purple-400 mx-auto mb-4 opacity-50" />
              <p className="text-purple-200 text-lg">Chọn một project để xem chi tiết</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
