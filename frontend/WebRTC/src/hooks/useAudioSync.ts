import { useEffect, useRef, useCallback } from 'react';
import { Client, type StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export interface AudioSyncCommand {
  command: 'play' | 'pause' | 'seek' | 'loaded';
  currentTime: number;
  userId: number;
  username: string;
  fileId?: number;
  timestamp: number;
}

interface UseAudioSyncProps {
  sessionId: string;
  userId: number;
  username: string;
  onRemotePlay?: (command: AudioSyncCommand) => void;
  onRemotePause?: (command: AudioSyncCommand) => void;
  onRemoteSeek?: (command: AudioSyncCommand) => void;
  onRemoteLoaded?: (command: AudioSyncCommand) => void;
}

export function useAudioSync({
  sessionId,
  userId,
  username,
  onRemotePlay,
  onRemotePause,
  onRemoteSeek,
  onRemoteLoaded,
}: UseAudioSyncProps) {
  const stompClientRef = useRef<Client | null>(null);
  const subscriptionRef = useRef<StompSubscription | null>(null);
  
  // Store callbacks in refs to avoid reconnect loop
  const onRemotePlayRef = useRef(onRemotePlay);
  const onRemotePauseRef = useRef(onRemotePause);
  const onRemoteSeekRef = useRef(onRemoteSeek);
  const onRemoteLoadedRef = useRef(onRemoteLoaded);

  useEffect(() => {
    onRemotePlayRef.current = onRemotePlay;
    onRemotePauseRef.current = onRemotePause;
    onRemoteSeekRef.current = onRemoteSeek;
    onRemoteLoadedRef.current = onRemoteLoaded;
  }, [onRemotePlay, onRemotePause, onRemoteSeek, onRemoteLoaded]);

  // Send play command
  const sendPlay = useCallback((currentTime: number) => {
    if (stompClientRef.current?.connected) {
      const command: AudioSyncCommand = {
        command: 'play',
        currentTime,
        userId,
        username,
        timestamp: Date.now(),
      };
      stompClientRef.current.publish({
        destination: `/app/session/${sessionId}/audio.play`,
        body: JSON.stringify(command),
      });
      console.log('🎵 Sent PLAY command:', command);
    }
  }, [sessionId, userId, username]);

  // Send pause command
  const sendPause = useCallback((currentTime: number) => {
    if (stompClientRef.current?.connected) {
      const command: AudioSyncCommand = {
        command: 'pause',
        currentTime,
        userId,
        username,
        timestamp: Date.now(),
      };
      stompClientRef.current.publish({
        destination: `/app/session/${sessionId}/audio.pause`,
        body: JSON.stringify(command),
      });
      console.log('⏸️ Sent PAUSE command:', command);
    }
  }, [sessionId, userId, username]);

  // Send seek command
  const sendSeek = useCallback((currentTime: number) => {
    if (stompClientRef.current?.connected) {
      const command: AudioSyncCommand = {
        command: 'seek',
        currentTime,
        userId,
        username,
        timestamp: Date.now(),
      };
      stompClientRef.current.publish({
        destination: `/app/session/${sessionId}/audio.seek`,
        body: JSON.stringify(command),
      });
      console.log('⏩ Sent SEEK command:', command);
    }
  }, [sessionId, userId, username]);

  // Send loaded event
  const sendLoaded = useCallback(() => {
    if (stompClientRef.current?.connected) {
      const command: AudioSyncCommand = {
        command: 'loaded',
        currentTime: 0,
        userId,
        username,
        timestamp: Date.now(),
      };
      stompClientRef.current.publish({
        destination: `/app/session/${sessionId}/audio.loaded`,
        body: JSON.stringify(command),
      });
      console.log('✅ Sent LOADED event:', command);
    }
  }, [sessionId, userId, username]);

  // Initialize WebSocket connection
  useEffect(() => {
    if (!sessionId || !userId) {
      console.log('⏳ Waiting for sessionId and userId...');
      return;
    }

    console.log('🔌 [AudioSync] Initializing WebSocket for audio sync...');

    const client = new Client({
      webSocketFactory: () => new SockJS('http://localhost:8080/ws') as any,
      connectHeaders: {},
      debug: (str) => console.log('🔌 [AudioSync STOMP]', str),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    client.onConnect = () => {
      console.log('✅ [AudioSync] Connected to WebSocket!');

      // Subscribe to audio sync topic
      const subscription = client.subscribe(
        `/topic/session/${sessionId}/audio`,
        (message) => {
          try {
            const command: AudioSyncCommand = JSON.parse(message.body);
            console.log('📨 [AudioSync] Received command:', command);

            // Ignore commands from self
            if (command.userId === userId) {
              console.log('🔄 Ignoring self command');
              return;
            }

            // Handle command based on type
            switch (command.command) {
              case 'play':
                console.log('🎵 Remote user started playing');
                onRemotePlayRef.current?.(command);
                break;
              case 'pause':
                console.log('⏸️ Remote user paused');
                onRemotePauseRef.current?.(command);
                break;
              case 'seek':
                console.log('⏩ Remote user seeked');
                onRemoteSeekRef.current?.(command);
                break;
              case 'loaded':
                console.log('✅ Remote user loaded audio');
                onRemoteLoadedRef.current?.(command);
                break;
            }
          } catch (error) {
            console.error('❌ Error parsing audio sync command:', error);
          }
        }
      );

      subscriptionRef.current = subscription;
      console.log(`✅ Subscribed to /topic/session/${sessionId}/audio`);
    };

    client.onStompError = (frame) => {
      console.error('❌ [AudioSync] STOMP error:', frame.headers['message']);
    };

    client.onWebSocketClose = () => {
      console.log('❌ [AudioSync] WebSocket closed');
    };

    client.activate();
    stompClientRef.current = client;

    return () => {
      console.log('🔌 [AudioSync] Cleaning up WebSocket connection...');
      subscriptionRef.current?.unsubscribe();
      client.deactivate();
    };
  }, [sessionId, userId]);

  return {
    sendPlay,
    sendPause,
    sendSeek,
    sendLoaded,
    isConnected: stompClientRef.current?.connected || false,
  };
}
