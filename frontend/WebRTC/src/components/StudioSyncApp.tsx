import { useState, useEffect } from 'react';
import { useAgora } from '../hooks/useAgora';
import { VideoPlayer } from './VideoPlayer';
import { useSessionStore } from '../store/sessionStore';
import {
  Music, Mic, MicOff, Video, VideoOff, Phone, Upload
} from 'lucide-react';

export default function StudioSyncApp() {
  const [showJoinForm, setShowJoinForm] = useState(true);
  const [joinMode, setJoinMode] = useState('create'); // 'create' or 'join'
  const [isUploading, setIsUploading] = useState(false);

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

  const {
    currentUser,
    participants,
    setCurrentUser,
    setParticipants,
    reset,
  } = useSessionStore();

  // Mock session data (since backend API not implemented yet)
  const [sessionId] = useState<string>('demo-session-123');
  const [channelName] = useState<string>('demo-channel');
  const [uid] = useState<number>(Math.floor(Math.random() * 100000));
  const [tracks, setTracks] = useState<any[]>([]);

  // Initialize WebSocket (temporarily disabled)
  useEffect(() => {
    if (sessionId) {
      console.log('WebSocket connection disabled for testing');
      // TODO: Implement proper Spring WebSocket with STOMP
      return () => {
        console.log('WebSocket cleanup');
      };
    }
  }, [sessionId]);



  // Create session (mock implementation)
  const handleCreateSession = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const name = formData.get('name') as string;
    const role = formData.get('role') as string;

    try {
      console.log('Creating session for:', name, role);
      
      // Mock user data
      setCurrentUser({ 
        id: 1, 
        username: name, 
        email: `${name}@demo.com`,
        role: role === 'host' ? 'PRODUCER' : 'CUSTOMER',
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      });

      // Mock join Agora channel
      if (!isJoined) {
        await joinChannel(
          '3a2c847de57846c0bb2e9268d6fe20ea',
          channelName,
          null,
          uid
        );
      }

      setShowJoinForm(false);
    } catch (error) {
      console.error('Error creating session:', error);
      alert('Failed to create session.');
    }
  };

  // Join existing session (mock implementation)
  const handleJoinSession = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const formData = new FormData(e.currentTarget);
    const name = formData.get('name') as string;
    const role = formData.get('role') as string;

    try {
      console.log('Joining session:', name, role);
      
      // Mock user data
      setCurrentUser({ 
        id: 2, 
        username: name, 
        email: `${name}@demo.com`,
        role: role === 'host' ? 'PRODUCER' : 'CUSTOMER',
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      });

      // Mock join Agora channel
      if (!isJoined) {
        await joinChannel(
          '3a2c847de57846c0bb2e9268d6fe20ea',
          channelName,
          null,
          uid
        );
      }

      setShowJoinForm(false);
    } catch (error) {
      console.error('Error joining session:', error);
      alert('Failed to join session.');
    }
  };

  // Leave session
  const handleLeaveSession = async () => {
    try {
      await leaveChannel();
      reset();
      setShowJoinForm(true);
    } catch (error) {
      console.error('Error leaving session:', error);
      await leaveChannel();
      reset();
      setShowJoinForm(true);
    }
  };

  // Toggle audio
  const handleToggleAudio = async () => {
    try {
      await toggleMicrophone();
    } catch (error) {
      console.error('Error toggling audio:', error);
    }
  };

  // Toggle video
  const handleToggleVideo = async () => {
    try {
      await toggleCamera();
    } catch (error) {
      console.error('Error toggling video:', error);
    }
  };

  // Upload track (mock implementation)
  const handleUploadTrack = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setIsUploading(true);
    try {
      const title = file.name.replace(/\.[^/.]+$/, "");
      const mockTrack = {
        id: Date.now(),
        title,
        artist: currentUser?.username || 'Unknown Artist',
        fileSize: file.size,
      };
      
      setTracks(prev => [...prev, mockTrack]);
      alert('Track uploaded successfully!');
      
      e.target.value = '';
    } catch (error) {
      console.error('Error uploading track:', error);
      alert('Failed to upload track');
    } finally {
      setIsUploading(false);
    }
  };

  // Join form
  if (showJoinForm) {
    return (
      <div className="w-full h-screen bg-gradient-to-br from-slate-900 via-purple-900 to-slate-900 flex items-center justify-center p-4">
        <div className="bg-slate-800/80 backdrop-blur-xl rounded-2xl p-8 max-w-md w-full border border-slate-700 shadow-2xl">
          <div className="flex items-center gap-3 mb-6">
            <div className="bg-rose-600 p-3 rounded-xl">
              <Music className="w-8 h-8 text-white" />
            </div>
            <h1 className="text-3xl font-bold text-white">StudioSync</h1>
          </div>
          
          <p className="text-slate-300 mb-6">Create or join a live music session</p>
          
          {/* Toggle between Create and Join */}
          <div className="flex bg-slate-700/30 rounded-lg p-1 mb-6">
            <button
              type="button"
              onClick={() => setJoinMode('create')}
              className={`flex-1 py-2 px-4 rounded-md text-sm font-medium transition-all ${
                joinMode === 'create'
                  ? 'bg-rose-600 text-white'
                  : 'text-slate-300 hover:text-white'
              }`}
            >
              Create Session
            </button>
            <button
              type="button"
              onClick={() => setJoinMode('join')}
              className={`flex-1 py-2 px-4 rounded-md text-sm font-medium transition-all ${
                joinMode === 'join'
                  ? 'bg-rose-600 text-white'
                  : 'text-slate-300 hover:text-white'
              }`}
            >
              Join Session
            </button>
          </div>

          {/* Create Session Form */}
          {joinMode === 'create' && (
            <form onSubmit={handleCreateSession} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-300 mb-2">
                  Your Name
                </label>
                <input
                  type="text"
                  name="name"
                  required
                  className="w-full px-4 py-3 bg-slate-700/50 border border-slate-600 rounded-lg text-white focus:outline-none focus:ring-2 focus:ring-rose-500"
                  placeholder="Enter your name"
                />
              </div>
              
              <div>
                <label htmlFor="create-role" className="block text-sm font-medium text-slate-300 mb-2">
                  Role
                </label>
                <select
                  id="create-role"
                  name="role"
                  required
                  className="w-full px-4 py-3 bg-slate-700/50 border border-slate-600 rounded-lg text-white focus:outline-none focus:ring-2 focus:ring-rose-500"
                >
                  <option value="host">Host</option>
                  <option value="participant">Participant</option>
                </select>
              </div>
              
              <button
                type="submit"
                className="w-full bg-gradient-to-r from-rose-600 to-pink-600 text-white py-3 rounded-lg font-semibold hover:from-rose-700 hover:to-pink-700 transition-all shadow-lg"
              >
                Create Live Session
              </button>
            </form>
          )}

          {/* Join Session Form */}
          {joinMode === 'join' && (
            <form onSubmit={handleJoinSession} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-300 mb-2">
                  Session ID
                </label>
                <input
                  type="text"
                  name="sessionId"
                  required
                  className="w-full px-4 py-3 bg-slate-700/50 border border-slate-600 rounded-lg text-white focus:outline-none focus:ring-2 focus:ring-rose-500"
                  placeholder="Enter session ID"
                />
              </div>
              
              <div>
                <label className="block text-sm font-medium text-slate-300 mb-2">
                  Your Name
                </label>
                <input
                  type="text"
                  name="name"
                  required
                  className="w-full px-4 py-3 bg-slate-700/50 border border-slate-600 rounded-lg text-white focus:outline-none focus:ring-2 focus:ring-rose-500"
                  placeholder="Enter your name"
                />
              </div>
              
              <div>
                <label htmlFor="join-role" className="block text-sm font-medium text-slate-300 mb-2">
                  Role
                </label>
                <select
                  id="join-role"
                  name="role"
                  required
                  className="w-full px-4 py-3 bg-slate-700/50 border border-slate-600 rounded-lg text-white focus:outline-none focus:ring-2 focus:ring-rose-500"
                >
                  <option value="participant">Participant</option>
                  <option value="host">Host</option>
                </select>
              </div>
              
              <button
                type="submit"
                className="w-full bg-gradient-to-r from-blue-600 to-purple-600 text-white py-3 rounded-lg font-semibold hover:from-blue-700 hover:to-purple-700 transition-all shadow-lg"
              >
                Join Session
              </button>
            </form>
          )}
        </div>
      </div>
    );
  }

  // Main session UI
  return (
    <div className="w-full h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-slate-900 flex flex-col">
      {/* Header */}
      <header className="bg-slate-800/50 backdrop-blur-lg border-b border-slate-700 px-6 py-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="bg-rose-600 p-2 rounded-lg">
              <Music className="w-6 h-6 text-white" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-white">StudioSync Live</h1>
              <p className="text-sm text-slate-400">Session ID: {sessionId} | Channel: {channelName}</p>
            </div>
          </div>
          
          <button
            onClick={handleLeaveSession}
            className="bg-rose-600 hover:bg-rose-700 text-white px-4 py-2 rounded-lg flex items-center gap-2 transition-colors"
          >
            <Phone className="w-4 h-4" />
            Leave
          </button>
        </div>
      </header>

      {/* Main Content */}
      <div className="flex-1 flex gap-4 p-6">
        {/* Video Grid */}
        <div className="flex-1 flex flex-col gap-4">
          <div className="grid grid-cols-2 gap-4 flex-1">
            {/* Local User */}
            <VideoPlayer
              videoTrack={localTracks.video}
              audioTrack={localTracks.audio}
              uid={uid}
              isLocal={true}
            />

            {/* Remote Users */}
            {remoteUsers.map((user) => (
              <VideoPlayer
                key={user.uid}
                videoTrack={user.videoTrack}
                audioTrack={user.audioTrack}
                uid={user.uid}
              />
            ))}
          </div>

          {/* Controls */}
          <div className="bg-slate-800 rounded-xl p-4 border border-slate-700 flex items-center justify-center gap-4">
            <button
              onClick={handleToggleAudio}
              className={`p-4 rounded-full transition-all ${
                localAudioEnabled
                  ? 'bg-slate-700 hover:bg-slate-600'
                  : 'bg-rose-600 hover:bg-rose-700'
              }`}
            >
              {localAudioEnabled ? (
                <Mic className="w-6 h-6 text-white" />
              ) : (
                <MicOff className="w-6 h-6 text-white" />
              )}
            </button>

            <button
              onClick={handleToggleVideo}
              className={`p-4 rounded-full transition-all ${
                localVideoEnabled
                  ? 'bg-slate-700 hover:bg-slate-600'
                  : 'bg-rose-600 hover:bg-rose-700'
              }`}
            >
              {localVideoEnabled ? (
                <Video className="w-6 h-6 text-white" />
              ) : (
                <VideoOff className="w-6 h-6 text-white" />
              )}
            </button>
          </div>
        </div>

        {/* Sidebar */}
        <div className="w-80 space-y-4">
          {/* Participants */}
          <div className="bg-slate-800 rounded-xl border border-slate-700 p-4">
            <h3 className="font-semibold text-white mb-3">
              Participants ({participants.length})
            </h3>
            <div className="space-y-2">
              {participants.map((p) => (
                <div key={p.id} className="flex items-center gap-3 p-2 rounded-lg bg-slate-700/30">
                  <div className="w-10 h-10 bg-gradient-to-br from-rose-500 to-purple-500 rounded-full flex items-center justify-center text-sm font-bold text-white">
                    {p.username[0].toUpperCase()}
                  </div>
                  <div className="flex-1">
                    <p className="text-white font-medium text-sm">{p.username}</p>
                    <p className="text-xs text-slate-400">{p.role}</p>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Tracks */}
          <div className="bg-slate-800 rounded-xl border border-slate-700 p-4">
            <div className="flex items-center justify-between mb-3">
              <h3 className="font-semibold text-white">Tracks ({tracks.length})</h3>
              <label htmlFor="track-upload" className="cursor-pointer" title="Upload track">
                <input
                  id="track-upload"
                  type="file"
                  accept="audio/*"
                  className="hidden"
                  onChange={handleUploadTrack}
                  disabled={isUploading}
                  aria-label="Upload audio track"
                />
                <Upload className="w-5 h-5 text-rose-500 hover:text-rose-400" />
              </label>
            </div>
            <div className="space-y-2 max-h-64 overflow-y-auto">
              {tracks.map((track: any) => (
                <div
                  key={track.id}
                  className="p-3 rounded-lg bg-slate-700/30 hover:bg-slate-700/50 cursor-pointer"
                >
                  <p className="text-white font-medium text-sm">{track.title}</p>
                  <p className="text-xs text-slate-400">
                    {track.artist} • {track.fileSize ? `${Math.round(track.fileSize / 1024 / 1024 * 100) / 100} MB` : 'Unknown size'}
                  </p>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
