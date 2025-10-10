import { useEffect, useRef, useState } from 'react';
import { Client, type StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export interface ChatMessage {
  id?: number;
  sessionId: number | string;
  userId: number;
  username: string;
  messageText: string;
  messageType: 'CHAT' | 'JOIN' | 'LEAVE' | 'SYSTEM';
  createdAt?: string;
}

interface UseWebSocketChatProps {
  sessionId: number | string;
  userId: number;
  username: string;
  onMessageReceived: (message: ChatMessage) => void;
  onTypingReceived?: (typingUser: string) => void;
}

export const useWebSocketChat = ({
  sessionId,
  userId,
  username,
  onMessageReceived,
  onTypingReceived,
}: UseWebSocketChatProps) => {
  const [connected, setConnected] = useState(false);
  const clientRef = useRef<Client | null>(null);
  const subscriptionRef = useRef<StompSubscription | null>(null);
  const typingSubscriptionRef = useRef<StompSubscription | null>(null);
  
  // Store latest callbacks in refs to avoid reconnect loop
  const onMessageReceivedRef = useRef(onMessageReceived);
  const onTypingReceivedRef = useRef(onTypingReceived);
  
  useEffect(() => {
    onMessageReceivedRef.current = onMessageReceived;
    onTypingReceivedRef.current = onTypingReceived;
  }, [onMessageReceived, onTypingReceived]);

  useEffect(() => {
    if (!sessionId || !userId || userId === 0) {
      console.warn('⚠️ WebSocket: Missing sessionId or userId', { sessionId, userId });
      return;
    }

    console.log('🔌 WebSocket: Connecting...', { sessionId, userId, username });

    // Create STOMP client with SockJS
    const socket = new SockJS('http://localhost:8080/ws');
    const stompClient = new Client({
      webSocketFactory: () => socket as any,
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      debug: (str) => {
        console.log('STOMP Debug:', str);
      },
    });

    stompClient.onConnect = () => {
      console.log('✅ WebSocket connected successfully!');
      setConnected(true);

      // Subscribe to session chat messages
      subscriptionRef.current = stompClient.subscribe(
        `/topic/session/${sessionId}`,
        (message) => {
          console.log('📨 Received message:', message.body);
          const chatMessage: ChatMessage = JSON.parse(message.body);
          onMessageReceivedRef.current(chatMessage); // Use ref callback
        }
      );
      console.log(`✅ Subscribed to /topic/session/${sessionId}`);

      // Subscribe to typing indicators
      if (onTypingReceivedRef.current) {
        typingSubscriptionRef.current = stompClient.subscribe(
          `/topic/session/${sessionId}/typing`,
          (message) => {
            onTypingReceivedRef.current?.(message.body); // Use ref callback
          }
        );
      }

      // Send join notification
      console.log('📣 Sending join notification...', { sessionId, userId, username });
      stompClient.publish({
        destination: '/app/chat.addUser',
        body: JSON.stringify({
          sessionId,
          userId,
          username,
        }),
      });
    };

    stompClient.onDisconnect = () => {
      console.log('❌ WebSocket disconnected');
      setConnected(false);
    };

    stompClient.onStompError = (frame) => {
      console.error('❌ STOMP error:', frame);
      setConnected(false);
    };

    stompClient.onWebSocketError = (event) => {
      console.error('❌ WebSocket error:', event);
      setConnected(false);
    };

    console.log('🔌 Activating STOMP client...');
    stompClient.activate();
    clientRef.current = stompClient;

    // Cleanup on unmount
    return () => {
      if (clientRef.current?.connected) {
        // Send leave notification
        clientRef.current.publish({
          destination: '/app/chat.removeUser',
          body: JSON.stringify({
            sessionId,
            userId,
            username,
          }),
        });

        // Unsubscribe and deactivate
        subscriptionRef.current?.unsubscribe();
        typingSubscriptionRef.current?.unsubscribe();
        clientRef.current.deactivate();
      }
    };
  }, [sessionId, userId, username]); // Remove callback dependencies to prevent reconnect loop

  const sendMessage = (message: string) => {
    if (!clientRef.current?.connected || !message.trim()) return;

    clientRef.current.publish({
      destination: '/app/chat.sendMessage',
      body: JSON.stringify({
        sessionId,
        userId,
        username,
        message: message.trim(),
      }),
    });
  };

  const sendTypingIndicator = () => {
    if (!clientRef.current?.connected) return;

    clientRef.current.publish({
      destination: '/app/chat.typing',
      body: JSON.stringify({
        sessionId,
        userId,
        username,
      }),
    });
  };

  return {
    connected,
    sendMessage,
    sendTypingIndicator,
  };
};
