import { useState, useEffect, useCallback } from 'react';
import AgoraRTC from 'agora-rtc-sdk-ng';
import type { 
  IAgoraRTCClient, 
  ILocalAudioTrack, 
  ILocalVideoTrack,
  IAgoraRTCRemoteUser,
  UID
} from 'agora-rtc-sdk-ng';

// Initialize Agora client
const client: IAgoraRTCClient = AgoraRTC.createClient({ 
  mode: 'rtc', 
  codec: 'vp8' 
});

interface LocalTracks {
  audio: ILocalAudioTrack | null;
  video: ILocalVideoTrack | null;
}

interface RemoteUser {
  uid: UID;
  audioTrack: any;
  videoTrack: any;
}

export const useAgora = () => {
  const [localTracks, setLocalTracks] = useState<LocalTracks>({ audio: null, video: null });
  const [remoteUsers, setRemoteUsers] = useState<RemoteUser[]>([]);
  const [isJoined, setIsJoined] = useState(false);
  const [localAudioEnabled, setLocalAudioEnabled] = useState(true);
  const [localVideoEnabled, setLocalVideoEnabled] = useState(true);

  // Join channel
  const joinChannel = useCallback(async (appId: string, channel: string, token: string | null, uid: number) => {
    try {
      console.log('Joining channel with:', { appId, channel, uid });
      
      // Always leave previous channel if exists to avoid conflicts
      try {
        if (client.connectionState === 'CONNECTED' || client.connectionState === 'CONNECTING') {
          console.log('Leaving previous channel first...');
          await client.leave();
        }
      } catch (leaveError) {
        console.log('Error leaving previous channel (safe to ignore):', leaveError);
      }
      
      // Join the channel
      await client.join(appId, channel, token, uid);
      
      // Create local audio and video tracks
      const [audioTrack, videoTrack] = await AgoraRTC.createMicrophoneAndCameraTracks();
      
      setLocalTracks({ audio: audioTrack, video: videoTrack });
      
      // Publish local tracks
      await client.publish([audioTrack, videoTrack]);
      
      setIsJoined(true);
      console.log('Successfully joined channel:', channel);
      
      return { audioTrack, videoTrack };
    } catch (error) {
      console.error('Error joining channel:', error);
      throw error;
    }
  }, []);

  // Leave channel
  const leaveChannel = useCallback(async () => {
    try {
      // Close local tracks
      if (localTracks.audio) {
        localTracks.audio.close();
      }
      if (localTracks.video) {
        localTracks.video.close();
      }
      
      // Leave the channel
      await client.leave();
      
      setLocalTracks({ audio: null, video: null });
      setRemoteUsers([]);
      setIsJoined(false);
      
      console.log('Successfully left channel');
    } catch (error) {
      console.error('Error leaving channel:', error);
      throw error;
    }
  }, [localTracks]);

  // Toggle microphone
  const toggleMicrophone = useCallback(async () => {
    if (localTracks.audio) {
      const enabled = !localAudioEnabled;
      await localTracks.audio.setEnabled(enabled);
      setLocalAudioEnabled(enabled);
      return enabled;
    }
  }, [localTracks.audio, localAudioEnabled]);

  // Toggle camera
  const toggleCamera = useCallback(async () => {
    if (localTracks.video) {
      const enabled = !localVideoEnabled;
      await localTracks.video.setEnabled(enabled);
      setLocalVideoEnabled(enabled);
      return enabled;
    }
  }, [localTracks.video, localVideoEnabled]);

  // Handle remote users
  useEffect(() => {
    const handleUserPublished = async (user: IAgoraRTCRemoteUser, mediaType: 'audio' | 'video') => {
      await client.subscribe(user, mediaType);
      console.log('Subscribed to user:', user.uid, 'mediaType:', mediaType);
      
      setRemoteUsers(prev => {
        const existingUser = prev.find(u => u.uid === user.uid);
        if (existingUser) {
          return prev.map(u => 
            u.uid === user.uid 
              ? { ...u, [mediaType === 'audio' ? 'audioTrack' : 'videoTrack']: user[`${mediaType}Track`] }
              : u
          );
        } else {
          return [...prev, {
            uid: user.uid,
            audioTrack: mediaType === 'audio' ? user.audioTrack : null,
            videoTrack: mediaType === 'video' ? user.videoTrack : null
          }];
        }
      });
    };

    const handleUserUnpublished = (user: IAgoraRTCRemoteUser, mediaType: 'audio' | 'video') => {
      console.log('User unpublished:', user.uid, 'mediaType:', mediaType);
      setRemoteUsers(prev => 
        prev.map(u => 
          u.uid === user.uid 
            ? { ...u, [mediaType === 'audio' ? 'audioTrack' : 'videoTrack']: null }
            : u
        )
      );
    };

    const handleUserLeft = (user: IAgoraRTCRemoteUser) => {
      console.log('User left:', user.uid);
      setRemoteUsers(prev => prev.filter(u => u.uid !== user.uid));
    };

    client.on('user-published', handleUserPublished);
    client.on('user-unpublished', handleUserUnpublished);
    client.on('user-left', handleUserLeft);

    return () => {
      client.off('user-published', handleUserPublished);
      client.off('user-unpublished', handleUserUnpublished);
      client.off('user-left', handleUserLeft);
    };
  }, []);

  return {
    client,
    localTracks,
    remoteUsers,
    isJoined,
    localAudioEnabled,
    localVideoEnabled,
    joinChannel,
    leaveChannel,
    toggleMicrophone,
    toggleCamera
  };
};