import { useState, useEffect } from 'react';
import { useAgora } from '../hooks/useAgora';
import { liveSessionAPI } from '../services/api';
import { useSessionStore } from '../store/sessionStore';
import { VideoPlayer } from './VideoPlayer';
import {
  Video, VideoOff, Mic, MicOff, PhoneOff, Users, MessageCircle,
  Music, Maximize, Minimize, Send
} from 'lucide-react';

interface LiveSessionRoomProps {
  sessionId: string;
  project: any;
  onLeave: () => void;
}

export default function LiveSessionRoom({ sessionId, project, onLeave }: LiveSessionRoomProps) {
  const { currentUser } = useSessionStore();
  const [sessionDetail, setSessionDetail] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showChat, setShowChat] = useState(true);
  const [chatMessage, setChatMessage] = useState('');
  const [isFullscreen, setIsFullscreen] = useState(false);

  const {
    localTracks,
    remoteUsers,
    isJoined,
    localAudioEnabled,
    localVideoEnabled,
    joinChannel,
    leaveChannel,
    toggleMicrophone,
    toggleCamera,
  } = useAgora();

  // Load session detail and join Agora
  useEffect(() => {
    let isSubscribed = true; // Prevent state updates after unmount
    
    const loadAndJoin = async () => {
      if (!isSubscribed) return;
      
      setLoading(true);
      setError(null);

      try {
        // Get session detail
        const detail = await liveSessionAPI.getSessionById(sessionId);
        if (!isSubscribed) return;
        setSessionDetail(detail);
        console.log('Session detail loaded:', detail);

        // Get Agora token
        const tokenData = await liveSessionAPI.getAgoraToken(sessionId, 'publisher');
        if (!isSubscribed) return;
        console.log('Agora token received:', tokenData);

        // Join Agora channel only if not already joined
        if (!isJoined && isSubscribed) {
          const agoraAppId = import.meta.env.VITE_AGORA_APP_ID || '3a2c847de57846c0bb2e9268d6fe20ea';
          await joinChannel(
            agoraAppId,
            tokenData.channelName,
            tokenData.token,
            0 // Let Agora assign UID automatically
          );

          console.log('Joined Agora channel successfully');
        }
      } catch (err: any) {
        console.error('Failed to load session or join Agora:', err);
        if (isSubscribed) {
          setError('Không thể tham gia session. Vui lòng kiểm tra backend.');
        }
      } finally {
        if (isSubscribed) {
          setLoading(false);
        }
      }
    };

    loadAndJoin();

    return () => {
      isSubscribed = false;
      if (isJoined) {
        console.log('Cleaning up: leaving channel');
        leaveChannel().catch(console.error);
      }
    };
  }, [sessionId]); // Only depend on sessionId, not isJoined

  const loadSessionAndJoin = async () => {
    setLoading(true);
    setError(null);

    try {
      // Get session detail
      const detail = await liveSessionAPI.getSessionById(sessionId);
      setSessionDetail(detail);
      console.log('Session detail loaded:', detail);

      // Get Agora token
      const tokenData = await liveSessionAPI.getAgoraToken(sessionId, 'publisher');
      console.log('Agora token received:', tokenData);

      // Join Agora channel
      const agoraAppId = import.meta.env.VITE_AGORA_APP_ID || '3a2c847de57846c0bb2e9268d6fe20ea';
      await joinChannel(
        agoraAppId,
        tokenData.channelName,
        tokenData.token,
        0 // Let Agora assign UID automatically
      );

      console.log('Joined Agora channel successfully');
    } catch (err: any) {
      console.error('Failed to load session or join Agora:', err);
      setError('Không thể tham gia session. Vui lòng kiểm tra backend.');
    } finally {
      setLoading(false);
    }
  };

  const handleLeave = async () => {
    if (isJoined) {
      await leaveChannel();
    }
    onLeave();
  };

  const handleSendMessage = () => {
    if (!chatMessage.trim()) return;
    
    // TODO: Send message via WebSocket or REST API
    console.log('Sending message:', chatMessage);
    setChatMessage('');
  };

  const toggleFullscreen = () => {
    if (!document.fullscreenElement) {
      document.documentElement.requestFullscreen();
      setIsFullscreen(true);
    } else {
      document.exitFullscreen();
      setIsFullscreen(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-purple-900 via-indigo-900 to-blue-900 flex items-center justify-center">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-12 w-12 border-4 border-purple-500 border-t-transparent"></div>
          <p className="text-purple-200 mt-4">Đang tham gia session...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-purple-900 via-indigo-900 to-blue-900 flex items-center justify-center">
        <div className="max-w-md w-full bg-red-500/20 border border-red-500 rounded-xl p-6">
          <h2 className="text-xl font-bold text-red-200 mb-4">Lỗi kết nối</h2>
          <p className="text-red-300 mb-6">{error}</p>
          <button
            onClick={onLeave}
            className="w-full bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg"
          >
            Quay lại
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-900 via-indigo-900 to-blue-900 p-4">
      {/* Header */}
      <div className="max-w-7xl mx-auto mb-4">
        <div className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl p-4 flex items-center justify-between">
          <div className="flex items-center gap-4">
            <div className="bg-red-500 rounded-full w-3 h-3 animate-pulse"></div>
            <div>
              <h1 className="text-xl font-bold text-white">{sessionDetail?.title || 'Live Session'}</h1>
              <p className="text-sm text-purple-200">
                {project?.title} • {sessionDetail?.currentParticipants || 0}/{sessionDetail?.maxParticipants || 8} participants
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={toggleFullscreen}
              className="p-2 bg-white/10 hover:bg-white/20 rounded-lg transition-colors"
              title={isFullscreen ? 'Exit fullscreen' : 'Fullscreen'}
            >
              {isFullscreen ? <Minimize className="w-5 h-5 text-white" /> : <Maximize className="w-5 h-5 text-white" />}
            </button>
            <button
              onClick={() => setShowChat(!showChat)}
              className="flex items-center gap-2 px-4 py-2 bg-purple-600 hover:bg-purple-700 rounded-lg transition-colors"
            >
              <MessageCircle className="w-4 h-4 text-white" />
              <span className="text-white text-sm">Chat</span>
            </button>
          </div>
        </div>
      </div>

      {/* Main Content */}
      <div className="max-w-7xl mx-auto grid grid-cols-1 lg:grid-cols-4 gap-4">
        {/* Video Grid */}
        <div className={`${showChat ? 'lg:col-span-3' : 'lg:col-span-4'} space-y-4`}>
          {/* Remote Users Grid */}
          {remoteUsers.length > 0 && (
            <div className={`grid ${
              remoteUsers.length === 1 ? 'grid-cols-1' :
              remoteUsers.length === 2 ? 'grid-cols-2' :
              remoteUsers.length <= 4 ? 'grid-cols-2' :
              'grid-cols-3'
            } gap-4`}>
              {remoteUsers.map((user) => (
                <div
                  key={user.uid}
                  className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl overflow-hidden aspect-video"
                >
                  <VideoPlayer 
                    videoTrack={user.videoTrack}
                    audioTrack={user.audioTrack}
                    uid={user.uid}
                    isLocal={false}
                  />
                </div>
              ))}
            </div>
          )}

          {/* Local Video (Picture-in-Picture style) */}
          <div className="relative">
            <div className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl overflow-hidden aspect-video">
              {localTracks.video && (
                <VideoPlayer 
                  videoTrack={localTracks.video}
                  audioTrack={localTracks.audio}
                  uid="local"
                  isLocal={true}
                />
              )}
              {!localVideoEnabled && (
                <div className="absolute inset-0 flex flex-col items-center justify-center bg-gradient-to-br from-purple-900 to-indigo-900">
                  <VideoOff className="w-16 h-16 text-white/50 mb-2" />
                  <p className="text-white/70">Camera đã tắt</p>
                  <p className="text-sm text-white/50">{currentUser?.fullName || 'You'}</p>
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Chat Panel */}
        {showChat && (
          <div className="lg:col-span-1 flex flex-col bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl overflow-hidden">
            {/* Chat Header */}
            <div className="p-4 border-b border-white/20">
              <h3 className="text-lg font-bold text-white flex items-center gap-2">
                <MessageCircle className="w-5 h-5" />
                Chat
              </h3>
            </div>

            {/* Messages List */}
            <div className="flex-1 overflow-y-auto p-4 space-y-3">
              {sessionDetail?.messages && sessionDetail.messages.length > 0 ? (
                sessionDetail.messages.map((msg: any) => (
                  <div
                    key={msg.id}
                    className={`${
                      msg.isSystemMessage
                        ? 'bg-yellow-500/20 text-yellow-200 text-center text-sm py-2 px-3 rounded-lg'
                        : 'bg-white/10 p-3 rounded-lg'
                    }`}
                  >
                    {!msg.isSystemMessage && (
                      <>
                        <p className="text-purple-300 text-xs font-semibold mb-1">
                          {msg.senderFullName || msg.senderUsername}
                        </p>
                        <p className="text-white text-sm">{msg.content}</p>
                        <p className="text-purple-400 text-xs mt-1">
                          {new Date(msg.sentAt).toLocaleTimeString('vi-VN')}
                        </p>
                      </>
                    )}
                    {msg.isSystemMessage && <p>{msg.content}</p>}
                  </div>
                ))
              ) : (
                <p className="text-purple-300 text-center text-sm py-8">
                  Chưa có tin nhắn nào
                </p>
              )}
            </div>

            {/* Message Input */}
            <div className="p-4 border-t border-white/20">
              <div className="flex gap-2">
                <input
                  type="text"
                  value={chatMessage}
                  onChange={(e) => setChatMessage(e.target.value)}
                  onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
                  placeholder="Nhập tin nhắn..."
                  className="flex-1 bg-white/10 border border-white/20 rounded-lg px-4 py-2 text-white placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500"
                />
                <button
                  onClick={handleSendMessage}
                  className="p-2 bg-purple-600 hover:bg-purple-700 rounded-lg transition-colors"
                  title="Gửi tin nhắn"
                  aria-label="Send message"
                >
                  <Send className="w-5 h-5 text-white" />
                </button>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Controls Bar */}
      <div className="max-w-7xl mx-auto mt-4">
        <div className="bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl p-4">
          <div className="flex items-center justify-center gap-4">
            {/* Toggle Microphone */}
            <button
              onClick={toggleMicrophone}
              className={`p-4 rounded-full transition-all transform hover:scale-110 ${
                localAudioEnabled
                  ? 'bg-purple-600 hover:bg-purple-700'
                  : 'bg-red-600 hover:bg-red-700'
              }`}
              title={localAudioEnabled ? 'Tắt mic' : 'Bật mic'}
            >
              {localAudioEnabled ? (
                <Mic className="w-6 h-6 text-white" />
              ) : (
                <MicOff className="w-6 h-6 text-white" />
              )}
            </button>

            {/* Toggle Camera */}
            <button
              onClick={toggleCamera}
              className={`p-4 rounded-full transition-all transform hover:scale-110 ${
                localVideoEnabled
                  ? 'bg-purple-600 hover:bg-purple-700'
                  : 'bg-red-600 hover:bg-red-700'
              }`}
              title={localVideoEnabled ? 'Tắt camera' : 'Bật camera'}
            >
              {localVideoEnabled ? (
                <Video className="w-6 h-6 text-white" />
              ) : (
                <VideoOff className="w-6 h-6 text-white" />
              )}
            </button>

            {/* Leave Session */}
            <button
              onClick={handleLeave}
              className="p-4 rounded-full bg-red-600 hover:bg-red-700 transition-all transform hover:scale-110"
              title="Rời khỏi session"
            >
              <PhoneOff className="w-6 h-6 text-white" />
            </button>

            {/* Participants Count */}
            <div className="ml-4 flex items-center gap-2 px-4 py-2 bg-white/10 rounded-full">
              <Users className="w-5 h-5 text-purple-400" />
              <span className="text-white font-semibold">
                {(remoteUsers.length + 1)} / {sessionDetail?.maxParticipants || 8}
              </span>
            </div>

            {/* Session Info */}
            <div className="ml-auto flex items-center gap-3 text-sm text-purple-200">
              <span className="flex items-center gap-1">
                <Music className="w-4 h-4" />
                {project?.genre || 'N/A'}
              </span>
              {isJoined && (
                <span className="flex items-center gap-2 text-green-300">
                  <div className="w-2 h-2 bg-green-400 rounded-full animate-pulse"></div>
                  Connected
                </span>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
