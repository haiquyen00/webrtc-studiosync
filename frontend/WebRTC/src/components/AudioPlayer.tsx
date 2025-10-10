import { useEffect, useRef, useState } from 'react';
import WaveSurfer from 'wavesurfer.js';
import { Play, Pause, SkipBack, SkipForward, Volume2, VolumeX, Music } from 'lucide-react';
import type { ProjectFileDTO } from '../types';
import axios from 'axios';

interface AudioPlayerProps {
  sessionId: string;
  projectId: number;
  onPlay?: (currentTime: number) => void;
  onPause?: (currentTime: number) => void;
  onSeek?: (currentTime: number) => void;
  onReady?: () => void;
}

export default function AudioPlayer({
  projectId,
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
    if (!waveformRef.current || !selectedTrack) return;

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
  }, [selectedTrack, onPlay, onPause, onSeek, onReady]);

  // Playback controls
  const handlePlayPause = () => {
    if (wavesurferRef.current) {
      wavesurferRef.current.playPause();
    }
  };

  const handleSkipBackward = () => {
    if (wavesurferRef.current) {
      const newTime = Math.max(0, wavesurferRef.current.getCurrentTime() - 5);
      wavesurferRef.current.seekTo(newTime / wavesurferRef.current.getDuration());
    }
  };

  const handleSkipForward = () => {
    if (wavesurferRef.current) {
      const newTime = Math.min(
        wavesurferRef.current.getDuration(),
        wavesurferRef.current.getCurrentTime() + 5
      );
      wavesurferRef.current.seekTo(newTime / wavesurferRef.current.getDuration());
    }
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

  // Expose controls to parent via window object (for remote sync)
  useEffect(() => {
    (window as any).audioPlayerControls = {
      play: () => wavesurferRef.current?.play(),
      pause: () => wavesurferRef.current?.pause(),
      seekTo: (time: number) => {
        if (wavesurferRef.current) {
          wavesurferRef.current.seekTo(time / wavesurferRef.current.getDuration());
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
      <div className="flex-1 flex flex-col items-center justify-center mb-4">
        {isLoading ? (
          <div className="text-center">
            <div className="inline-block animate-spin rounded-full h-8 w-8 border-4 border-purple-500 border-t-transparent"></div>
            <p className="text-white/70 mt-2">Đang tải audio...</p>
          </div>
        ) : (
          <div ref={waveformRef} className="w-full" />
        )}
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
            className="p-2 hover:bg-white/10 rounded-full transition-colors"
            disabled={isLoading}
            title="Skip backward 5s"
            aria-label="Skip backward 5 seconds"
          >
            <SkipBack className="w-5 h-5 text-white" />
          </button>

          <button
            onClick={handlePlayPause}
            disabled={isLoading}
            className="p-4 bg-purple-600 hover:bg-purple-700 rounded-full transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            title={isPlaying ? 'Pause' : 'Play'}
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
            className="p-2 hover:bg-white/10 rounded-full transition-colors"
            disabled={isLoading}
            title="Skip forward 5s"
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
