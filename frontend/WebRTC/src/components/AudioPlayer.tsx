import { useEffect, useRef, useState } from 'react';
import WaveSurfer from 'wavesurfer.js';
import { Play, Pause, SkipBack, SkipForward, Volume2, VolumeX, Music } from 'lucide-react';
import type { ProjectFileDTO } from '../types';
import axios from 'axios';
import { useAudioSync } from '../hooks/useAudioSync';

interface AudioPlayerProps {
  sessionId: string;
  projectId: number;
  userId: number;      // Cần cho WebSocket sync
  username: string;    // Hiển thị ai đang control
  isHost?: boolean; // Chỉ host (producer) mới control được
  onPlay?: (currentTime: number) => void;
  onPause?: (currentTime: number) => void;
  onSeek?: (currentTime: number) => void;
  onReady?: () => void;
}

export default function AudioPlayer({
  sessionId,
  projectId,
  userId,
  username,
  isHost = false,
  onPlay,
  onPause,
  onSeek,
  onReady,
}: AudioPlayerProps) {
  const waveformRef = useRef<HTMLDivElement>(null);
  const wavesurferRef = useRef<ReturnType<typeof WaveSurfer.create> | null>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [isMuted, setIsMuted] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [duration, setDuration] = useState(0);
  const [isLoading, setIsLoading] = useState(true);
  const [audioFiles, setAudioFiles] = useState<ProjectFileDTO[]>([]);
  const [selectedTrack, setSelectedTrack] = useState<ProjectFileDTO | null>(null);
  const [loadingTracks, setLoadingTracks] = useState(true);

  // WebSocket sync for multi-user playback
  const { sendPlay, sendPause, sendSeek } = useAudioSync({
    sessionId,
    userId,
    username,
    onRemotePlay: (command) => {
      console.log('[AudioPlayer] 🔴 Received PLAY command from remote:', command);
      if (!isHost && window.audioPlayerControls) {
        window.audioPlayerControls.play(command.currentTime);
      }
    },
    onRemotePause: (command) => {
      console.log('[AudioPlayer] ⏸️ Received PAUSE command from remote:', command);
      if (!isHost && window.audioPlayerControls) {
        window.audioPlayerControls.pause(command.currentTime);
      }
    },
    onRemoteSeek: (command) => {
      console.log('[AudioPlayer] ⏩ Received SEEK command from remote:', command);
      if (!isHost && window.audioPlayerControls) {
        window.audioPlayerControls.seekTo(command.currentTime);
      }
    },
    onRemoteLoaded: (command) => {
      console.log('[AudioPlayer] 📂 Remote user loaded file:', command);
    },
  });

  // Fetch audio files from backend
  useEffect(() => {
    const fetchAudioFiles = async () => {
      try {
        setLoadingTracks(true);
        const response = await axios.get<ProjectFileDTO[]>(
          `http://localhost:8080/api/projects/${projectId}/files`
        );
        console.log('🎵 Fetched audio files:', response.data);
        setAudioFiles(response.data);
        
        if (response.data.length > 0) {
          setSelectedTrack(response.data[0]);
        }
      } catch (error) {
        console.error('❌ Error fetching audio files:', error);
      } finally {
        setLoadingTracks(false);
      }
    };

    fetchAudioFiles();
  }, [projectId]);

  // Initialize WaveSurfer
  useEffect(() => {
    console.log('[AudioPlayer] useEffect triggered', {
      hasWaveformRef: !!waveformRef.current,
      hasSelectedTrack: !!selectedTrack,
      selectedTrackName: selectedTrack?.originalFilename
    });
    
    if (!waveformRef.current || !selectedTrack) {
      console.warn('[AudioPlayer] ⚠️ Cannot initialize WaveSurfer:', {
        waveformRef: waveformRef.current,
        selectedTrack: selectedTrack
      });
      return;
    }

    console.log('🎵 Initializing WaveSurfer for track:', selectedTrack.originalFilename);

    const wavesurfer = WaveSurfer.create({
      container: waveformRef.current,
      waveColor: '#4F46E5',
      progressColor: '#818CF8',
      cursorColor: '#6366F1',
      barWidth: 2,
      barRadius: 3,
      cursorWidth: 2,
      height: 80,
      barGap: 2,
      normalize: true,
    });

    wavesurferRef.current = wavesurfer;

    // Load selected track
    if (selectedTrack.fileExists) {
      const audioUrl = `http://localhost:8080${selectedTrack.filePath}`;
      console.log('🎵 Loading track URL:', audioUrl);
      setIsLoading(true);
      
      wavesurfer.load(audioUrl).catch((err: unknown) => {
        console.error('❌ Failed to load audio:', err);
        setIsLoading(false);
      });
    }

    // Event listeners
    wavesurfer.on('ready', () => {
      setIsLoading(false);
      setDuration(wavesurfer.getDuration());
      onReady?.();
      console.log('✅ WaveSurfer ready, duration:', wavesurfer.getDuration());
    });

    wavesurfer.on('play', () => {
      setIsPlaying(true);
      onPlay?.(wavesurfer.getCurrentTime());
    });

    wavesurfer.on('pause', () => {
      setIsPlaying(false);
      onPause?.(wavesurfer.getCurrentTime());
    });

    wavesurfer.on('interaction', () => {
      onSeek?.(wavesurfer.getCurrentTime());
    });

    wavesurfer.on('audioprocess', () => {
      setCurrentTime(wavesurfer.getCurrentTime());
    });

    wavesurfer.on('error', (error: unknown) => {
      console.error('❌ WaveSurfer error:', error);
      setIsLoading(false);
    });

    return () => {
      wavesurfer.destroy();
    };
  }, [selectedTrack]); // Remove callbacks from dependencies to avoid recreation

  // Playback controls (chỉ host mới được dùng + gửi sync commands)
  const handlePlayPause = () => {
    if (!isHost || !wavesurferRef.current) return;
    
    const currentTime = wavesurferRef.current.getCurrentTime();
    if (isPlaying) {
      wavesurferRef.current.pause();
      sendPause(currentTime);
      onPause?.(currentTime);
    } else {
      wavesurferRef.current.play();
      sendPlay(currentTime);
      onPlay?.(currentTime);
    }
  };

  const handleSkipBackward = () => {
    if (!isHost || !wavesurferRef.current) return;
    
    const newTime = Math.max(0, wavesurferRef.current.getCurrentTime() - 5);
    const ratio = newTime / wavesurferRef.current.getDuration();
    wavesurferRef.current.seekTo(ratio);
    sendSeek(newTime);
    onSeek?.(newTime);
  };

  const handleSkipForward = () => {
    if (!isHost || !wavesurferRef.current) return;
    
    const newTime = Math.min(
      wavesurferRef.current.getDuration(),
      wavesurferRef.current.getCurrentTime() + 5
    );
    const ratio = newTime / wavesurferRef.current.getDuration();
    wavesurferRef.current.seekTo(ratio);
    sendSeek(newTime);
    onSeek?.(newTime);
  };

  const handleMute = () => {
    if (wavesurferRef.current) {
      wavesurferRef.current.setMuted(!isMuted);
      setIsMuted(!isMuted);
    }
  };

  const formatTime = (seconds: number) => {
    const mins = Math.floor(seconds / 60);
    const secs = Math.floor(seconds % 60);
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };

  const handleTrackChange = (fileId: number) => {
    const track = audioFiles.find(f => f.id === fileId);
    if (track) {
      setSelectedTrack(track);
    }
  };

  // Expose controls for remote sync (clients receive commands from host)
  useEffect(() => {
    (window as any).audioPlayerControls = {
      play: () => {
        console.log('🎵 Remote play command received');
        wavesurferRef.current?.play();
      },
      pause: () => {
        console.log('⏸️ Remote pause command received');
        wavesurferRef.current?.pause();
      },
      seekTo: (time: number) => {
        if (wavesurferRef.current) {
          console.log('⏩ Remote seek command received:', time);
          const ratio = time / wavesurferRef.current.getDuration();
          wavesurferRef.current.seekTo(ratio);
        }
      },
    };

    return () => {
      delete (window as any).audioPlayerControls;
    };
  }, []);

  if (loadingTracks) {
    return (
      <div className="flex items-center justify-center h-full">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-8 w-8 border-4 border-purple-500 border-t-transparent"></div>
          <p className="text-white/70 mt-2">Đang tải danh sách tracks...</p>
        </div>
      </div>
    );
  }

  if (audioFiles.length === 0) {
    return (
      <div className="flex items-center justify-center h-full">
        <div className="text-center">
          <Music className="w-12 h-12 text-white/30 mx-auto mb-3" />
          <p className="text-white/70">Không có audio files nào trong project này</p>
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-col h-full p-4">
      {/* Host/Client Indicator */}
      {!isHost && (
        <div className="mb-2 px-3 py-2 bg-blue-500/20 border border-blue-500/50 rounded-lg">
          <p className="text-blue-200 text-sm text-center">
            🎧 Bạn đang nghe - Host đang điều khiển
          </p>
        </div>
      )}
      
      {/* Track Selector */}
      <div className="mb-4">
        <label htmlFor="track-selector" className="block text-white/70 text-sm mb-2">
          Chọn Track
        </label>
        <select
          id="track-selector"
          value={selectedTrack?.id || ''}
          onChange={(e) => handleTrackChange(Number(e.target.value))}
          className="w-full bg-white/10 border border-white/20 rounded-lg px-3 py-2 text-white focus:outline-none focus:ring-2 focus:ring-purple-500"
        >
          {audioFiles.map((file) => (
            <option key={file.id} value={file.id} className="bg-gray-800">
              {file.originalFilename} ({file.fileCategory}) - {Math.floor(file.durationSeconds / 60)}:{Math.floor(file.durationSeconds % 60).toString().padStart(2, '0')}
            </option>
          ))}
        </select>
      </div>

      {/* Track Info */}
      {selectedTrack && (
        <div className="mb-3 pb-3 border-b border-white/10">
          <div className="flex items-start justify-between">
            <div>
              <h3 className="text-white font-medium">{selectedTrack.originalFilename}</h3>
              <p className="text-white/50 text-sm mt-1">
                {selectedTrack.fileCategory} • Uploaded by {selectedTrack.uploadedByUsername}
              </p>
            </div>
            <span className="bg-purple-500/20 text-purple-300 px-2 py-1 rounded text-xs">
              {selectedTrack.approvalStatus}
            </span>
          </div>
        </div>
      )}

      {/* Waveform */}
      <div className="flex-1 flex flex-col items-center justify-center mb-4 relative">
        {/* Loading spinner overlay */}
        {isLoading && (
          <div className="absolute inset-0 flex flex-col items-center justify-center bg-gray-900/80 z-10">
            <div className="inline-block animate-spin rounded-full h-8 w-8 border-4 border-purple-500 border-t-transparent"></div>
            <p className="text-white/70 mt-2">Đang tải audio...</p>
          </div>
        )}
        {/* Waveform container - always render for ref to attach */}
        <div ref={waveformRef} className="w-full" style={{ minHeight: '80px' }} />
      </div>

      {/* Controls */}
      <div className="space-y-3">
        {/* Time Display */}
        <div className="flex justify-between text-white/60 text-sm">
          <span>{formatTime(currentTime)}</span>
          <span>{formatTime(duration)}</span>
        </div>

        {/* Playback Controls */}
        <div className="flex items-center justify-center gap-3">
          <button
            onClick={handleSkipBackward}
            className={`p-2 rounded-full transition-colors ${
              isHost && !isLoading
                ? 'hover:bg-white/10 cursor-pointer'
                : 'opacity-50 cursor-not-allowed'
            }`}
            disabled={isLoading || !isHost}
            title={isHost ? 'Skip backward 5s' : 'Only host can control'}
            aria-label="Skip backward 5 seconds"
          >
            <SkipBack className="w-5 h-5 text-white" />
          </button>

          <button
            onClick={handlePlayPause}
            disabled={isLoading || !isHost}
            className={`p-4 rounded-full transition-colors ${
              isHost && !isLoading
                ? 'bg-purple-600 hover:bg-purple-700 cursor-pointer'
                : 'bg-purple-600/50 cursor-not-allowed'
            }`}
            title={isHost ? (isPlaying ? 'Pause' : 'Play') : 'Only host can control'}
            aria-label={isPlaying ? 'Pause audio' : 'Play audio'}
          >
            {isPlaying ? (
              <Pause className="w-6 h-6 text-white" />
            ) : (
              <Play className="w-6 h-6 text-white" />
            )}
          </button>

          <button
            onClick={handleSkipForward}
            className={`p-2 rounded-full transition-colors ${
              isHost && !isLoading
                ? 'hover:bg-white/10 cursor-pointer'
                : 'opacity-50 cursor-not-allowed'
            }`}
            disabled={isLoading || !isHost}
            title={isHost ? 'Skip forward 5s' : 'Only host can control'}
            aria-label="Skip forward 5 seconds"
          >
            <SkipForward className="w-5 h-5 text-white" />
          </button>

          <button
            onClick={handleMute}
            className="p-2 hover:bg-white/10 rounded-full transition-colors ml-4"
            disabled={isLoading}
            title={isMuted ? 'Unmute' : 'Mute'}
            aria-label={isMuted ? 'Unmute audio' : 'Mute audio'}
          >
            {isMuted ? (
              <VolumeX className="w-5 h-5 text-white" />
            ) : (
              <Volume2 className="w-5 h-5 text-white" />
            )}
          </button>
        </div>
      </div>
    </div>
  );
}
