import { useState, useEffect, useCallback } from 'react';
import { useAgora } from '../hooks/useAgora';
import { useWebSocketChat, type ChatMessage } from '../hooks/useWebSocketChat';
import { useAudioSync, type AudioSyncCommand } from '../hooks/useAudioSync';
import { liveSessionAPI } from '../services/api';
import { useSessionStore } from '../store/sessionStore';
import { VideoPlayer } from './VideoPlayer';
import AudioPlayer from './AudioPlayer';
import {
  Video, VideoOff, Mic, MicOff, PhoneOff, Users, MessageCircle,
  Music, Send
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
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [typingUser, setTypingUser] = useState<string | null>(null);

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

  // WebSocket Chat - currentUser is guaranteed to exist now
  const { connected: chatConnected, sendMessage, sendTypingIndicator } = useWebSocketChat({
    sessionId: sessionId,
    userId: currentUser?.id || 0,
    username: currentUser?.username || 'Anonymous',
    onMessageReceived: (message) => {
      console.log('📩 Message received:', message);
      setMessages((prev) => [...prev, message]);
      // Auto-scroll to bottom
      setTimeout(() => {
        const chatContainer = document.getElementById('chat-messages');
        if (chatContainer) {
          chatContainer.scrollTop = chatContainer.scrollHeight;
        }
      }, 100);
    },
    onTypingReceived: (typing) => {
      console.log('⌨️ Typing:', typing);
      setTypingUser(typing);
      // Clear typing indicator after 3s
      setTimeout(() => setTypingUser(null), 3000);
    },
  });

  // Audio Sync WebSocket
  const { sendPlay, sendPause, sendSeek, sendLoaded } = useAudioSync({
    sessionId: sessionId,
    userId: currentUser?.id || 0,
    username: currentUser?.username || 'Anonymous',
    onRemotePlay: useCallback((command: AudioSyncCommand) => {
      console.log('🎵 Remote play command received:', command);
      // Sync audio playback
      const player = (window as any).audioPlayerControls;
      if (player && !player.isPlaying()) {
        player.seekTo(command.currentTime);
        player.play();
      }
    }, []),
    onRemotePause: useCallback((command: AudioSyncCommand) => {
      console.log('⏸️ Remote pause command received:', command);
      const player = (window as any).audioPlayerControls;
      if (player && player.isPlaying()) {
        player.pause();
        player.seekTo(command.currentTime);
      }
    }, []),
    onRemoteSeek: useCallback((command: AudioSyncCommand) => {
      console.log('⏩ Remote seek command received:', command);
      const player = (window as any).audioPlayerControls;
      if (player) {
        player.seekTo(command.currentTime);
      }
    }, []),
    onRemoteLoaded: useCallback((command: AudioSyncCommand) => {
      console.log('✅ Remote loaded event received:', command);
    }, []),
  });

  // Debug logs
  useEffect(() => {
    console.log('👤 Current user:', currentUser);
    console.log('🎬 Session ID:', sessionId);
  }, [currentUser, sessionId]);

  useEffect(() => {
    console.log('🔌 Chat connection status:', chatConnected);
  }, [chatConnected]);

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

  const handleLeave = async () => {
    if (isJoined) {
      await leaveChannel();
    }
    onLeave();
  };

  const handleSendMessage = () => {
    if (!chatMessage.trim()) return;
    sendMessage(chatMessage);
    setChatMessage('');
  };

  const handleTyping = () => {
    // Throttle typing indicator to avoid spamming
    const now = Date.now();
    const lastTyping = (window as any).__lastTypingTime || 0;
    if (now - lastTyping > 2000) {
      sendTypingIndicator();
      (window as any).__lastTypingTime = now;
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
    <div className="h-screen bg-gradient-to-br from-purple-900 via-indigo-900 to-blue-900 flex flex-col overflow-hidden">
      {/* Fixed Header */}
      <div className="flex-shrink-0 p-3 bg-black/20 backdrop-blur-lg border-b border-white/10">
        <div className="max-w-[2000px] mx-auto flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="bg-red-500 rounded-full w-2.5 h-2.5 animate-pulse"></div>
            <div>
              <h1 className="text-lg font-bold text-white">{sessionDetail?.title || 'Live Session'}</h1>
              <p className="text-xs text-purple-200">
                {project?.title} • {remoteUsers.length + 1} participants
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            {isJoined && (
              <span className="flex items-center gap-2 px-3 py-1.5 bg-green-500/20 rounded-full text-xs text-green-300">
                <div className="w-2 h-2 bg-green-400 rounded-full animate-pulse"></div>
                Connected
              </span>
            )}
            <button
              onClick={() => setShowChat(!showChat)}
              className="flex items-center gap-2 px-3 py-1.5 bg-purple-600 hover:bg-purple-700 rounded-lg transition-colors"
            >
              <MessageCircle className="w-4 h-4 text-white" />
              {!showChat && <span className="text-white text-sm">Chat</span>}
            </button>
          </div>
        </div>
      </div>

      {/* Main Content Area */}
      <div className="flex-1 flex overflow-hidden">
        {/* Left Panel: Video + Audio Player */}
        <div className="flex-1 flex flex-col p-3 gap-3 overflow-auto">
          {/* Compact Video Grid */}
          <div className="flex-shrink-0">
            <h3 className="text-sm font-semibold text-white/70 mb-2">Participants</h3>
            <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-2">
              {/* Local Video - Compact */}
              <div className="relative aspect-video bg-gradient-to-br from-purple-800 to-indigo-900 rounded-lg overflow-hidden border border-white/20 max-h-[150px]">
                {localVideoEnabled && localTracks.video ? (
                  <VideoPlayer
                    videoTrack={localTracks.video}
                    audioTrack={localTracks.audio}
                    uid="local"
                    isLocal={true}
                  />
                ) : (
                  <div className="absolute inset-0 flex flex-col items-center justify-center">
                    <VideoOff className="w-8 h-8 text-white/50 mb-1" />
                    <p className="text-xs text-white/70">You</p>
                  </div>
                )}
                <div className="absolute bottom-1 left-1 bg-black/60 px-2 py-0.5 rounded text-xs text-white">
                  You
                </div>
              </div>

              {/* Remote Videos - Compact */}
              {remoteUsers.map((user) => (
                <div
                  key={user.uid}
                  className="relative aspect-video bg-gradient-to-br from-indigo-800 to-blue-900 rounded-lg overflow-hidden border border-white/20 max-h-[150px]"
                >
                  {user.videoTrack ? (
                    <VideoPlayer
                      videoTrack={user.videoTrack}
                      audioTrack={user.audioTrack}
                      uid={user.uid}
                      isLocal={false}
                    />
                  ) : (
                    <div className="absolute inset-0 flex flex-col items-center justify-center">
                      <Users className="w-8 h-8 text-white/50 mb-1" />
                      <p className="text-xs text-white/70">User {user.uid}</p>
                    </div>
                  )}
                  <div className="absolute bottom-1 left-1 bg-black/60 px-2 py-0.5 rounded text-xs text-white">
                    User {user.uid}
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Audio Player Section - MAIN FOCUS */}
          <div className="flex-1 bg-white/10 backdrop-blur-lg border border-white/20 rounded-xl overflow-hidden min-h-[300px]">
            <AudioPlayer
              sessionId={sessionId}
              projectId={project?.id || 1}
              userId={currentUser?.id || 0}
              username={currentUser?.username || 'Anonymous'}
              isHost={currentUser?.role === 'PRODUCER'} // Chỉ producer mới control
              onPlay={(currentTime) => {
                console.log('🎵 Local play:', currentTime);
                sendPlay(currentTime);
              }}
              onPause={(currentTime) => {
                console.log('⏸️ Local pause:', currentTime);
                sendPause(currentTime);
              }}
              onSeek={(currentTime) => {
                console.log('⏩ Local seek:', currentTime);
                sendSeek(currentTime);
              }}
              onReady={() => {
                console.log('✅ Audio player ready');
                sendLoaded();
              }}
            />
          </div>
        </div>

        {/* Right Panel: Chat - Collapsible */}
        {showChat && (
          <div className="w-80 flex-shrink-0 bg-white/10 backdrop-blur-lg border-l border-white/10 flex flex-col">
            {/* Chat Header */}
            <div className="p-3 border-b border-white/10 flex items-center justify-between flex-shrink-0">
              <div className="flex items-center gap-2">
                <MessageCircle className="w-4 h-4 text-purple-400" />
                <h3 className="text-sm font-semibold text-white">Chat</h3>
                {chatConnected && (
                  <span className="ml-2 text-xs text-green-300 flex items-center gap-1">
                    <div className="w-1.5 h-1.5 bg-green-400 rounded-full animate-pulse"></div>
                    Connected
                  </span>
                )}
              </div>
              <button
                onClick={() => setShowChat(false)}
                className="p-1 hover:bg-white/10 rounded transition-colors"
              >
                <span className="text-white text-lg">×</span>
              </button>
            </div>

            {/* Messages List */}
            <div id="chat-messages" className="flex-1 overflow-y-auto p-3 space-y-2">
              {messages.length > 0 ? (
                messages.map((msg, index) => (
                  <div
                    key={msg.id || index}
                    className={`${
                      msg.messageType === 'JOIN' || msg.messageType === 'LEAVE' || msg.messageType === 'SYSTEM'
                        ? 'bg-yellow-500/20 text-yellow-200 text-center text-xs py-1.5 px-2 rounded'
                        : 'bg-white/10 p-2 rounded-lg'
                    }`}
                  >
                    {msg.messageType === 'CHAT' && (
                      <>
                        <p className="text-purple-300 text-xs font-semibold mb-0.5">
                          {msg.username}
                          {msg.userId === currentUser?.id && (
                            <span className="ml-1 text-green-400">(You)</span>
                          )}
                        </p>
                        <p className="text-white text-sm break-words">{msg.messageText}</p>
                        {msg.createdAt && (
                          <p className="text-purple-400 text-xs mt-0.5">
                            {new Date(msg.createdAt).toLocaleTimeString('vi-VN')}
                          </p>
                        )}
                      </>
                    )}
                    {(msg.messageType === 'JOIN' || msg.messageType === 'LEAVE' || msg.messageType === 'SYSTEM') && (
                      <p className="text-xs">{msg.messageText}</p>
                    )}
                  </div>
                ))
              ) : (
                <p className="text-purple-300 text-center text-sm py-8">
                  Chưa có tin nhắn nào
                </p>
              )}
              
              {/* Typing Indicator */}
              {typingUser && (
                <div className="text-purple-300 text-xs italic">
                  {typingUser}
                </div>
              )}
            </div>

            {/* Message Input */}
            <div className="p-3 border-t border-white/10 flex-shrink-0">
              <div className="flex gap-2">
                <input
                  type="text"
                  value={chatMessage}
                  onChange={(e) => {
                    setChatMessage(e.target.value);
                    handleTyping();
                  }}
                  onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
                  placeholder={chatConnected ? "Nhập tin nhắn..." : "Đang kết nối chat..."}
                  disabled={!chatConnected}
                  className="flex-1 bg-white/10 border border-white/20 rounded-lg px-3 py-2 text-white text-sm placeholder-purple-300 focus:outline-none focus:ring-2 focus:ring-purple-500 disabled:opacity-50"
                />
                <button
                  onClick={handleSendMessage}
                  disabled={!chatConnected || !chatMessage.trim()}
                  className="p-2 bg-purple-600 hover:bg-purple-700 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                  title="Gửi tin nhắn"
                >
                  <Send className="w-4 h-4 text-white" />
                </button>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Fixed Bottom Controls Bar */}
      <div className="flex-shrink-0 p-3 bg-black/30 backdrop-blur-lg border-t border-white/10">
        <div className="max-w-[2000px] mx-auto flex items-center justify-center gap-3">
          {/* Toggle Microphone */}
          <button
            onClick={toggleMicrophone}
            className={`p-3 rounded-full transition-all ${
              localAudioEnabled
                ? 'bg-purple-600 hover:bg-purple-700'
                : 'bg-red-600 hover:bg-red-700'
            }`}
            title={localAudioEnabled ? 'Tắt mic' : 'Bật mic'}
          >
            {localAudioEnabled ? (
              <Mic className="w-5 h-5 text-white" />
            ) : (
              <MicOff className="w-5 h-5 text-white" />
            )}
          </button>

          {/* Toggle Camera */}
          <button
            onClick={toggleCamera}
            className={`p-3 rounded-full transition-all ${
              localVideoEnabled
                ? 'bg-purple-600 hover:bg-purple-700'
                : 'bg-red-600 hover:bg-red-700'
            }`}
            title={localVideoEnabled ? 'Tắt camera' : 'Bật camera'}
          >
            {localVideoEnabled ? (
              <Video className="w-5 h-5 text-white" />
            ) : (
              <VideoOff className="w-5 h-5 text-white" />
            )}
          </button>

          {/* Leave Session */}
          <button
            onClick={handleLeave}
            className="p-3 rounded-full bg-red-600 hover:bg-red-700 transition-all"
            title="Rời khỏi session"
          >
            <PhoneOff className="w-5 h-5 text-white" />
          </button>

          {/* Session Info */}
          <div className="ml-4 flex items-center gap-3 text-sm text-purple-200">
            <span className="flex items-center gap-1">
              <Music className="w-4 h-4" />
              {project?.genre || 'N/A'}
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}

