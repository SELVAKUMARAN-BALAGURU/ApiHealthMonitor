import React, { createContext, useContext, useEffect, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { useAuth } from './AuthContext';

const WebSocketContext = createContext(null);

export const WebSocketProvider = ({ children }) => {
  const { isAuthenticated } = useAuth();
  const [connected, setConnected] = useState(false);
  const [latestMonitor, setLatestMonitor] = useState(null);
  const [latestIncident, setLatestIncident] = useState(null);
  const [latestNotification, setLatestNotification] = useState(null);

  useEffect(() => {
    if (!isAuthenticated) {
      setConnected(false);
      return;
    }

    const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/+$/, '');
    const socket = new SockJS(`${apiBaseUrl}/ws-endpoint`);
    const client = new Client({
      webSocketFactory: () => socket,
      debug: () => {},
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    client.onConnect = () => {
      setConnected(true);

      client.subscribe('/topic/monitors', (message) => {
        try {
          const body = JSON.parse(message.body);
          setLatestMonitor(body);
        } catch (e) {
          console.error('Failed to parse monitor websocket message', e);
        }
      });

      client.subscribe('/topic/incidents', (message) => {
        try {
          const body = JSON.parse(message.body);
          setLatestIncident(body);
        } catch (e) {
          console.error('Failed to parse incident websocket message', e);
        }
      });

      client.subscribe('/topic/notifications', (message) => {
        try {
          const body = JSON.parse(message.body);
          setLatestNotification(body);
        } catch (e) {
          console.error('Failed to parse notification websocket message', e);
        }
      });
    };

    client.onDisconnect = () => {
      setConnected(false);
    };

    client.activate();

    return () => {
      client.deactivate();
    };
  }, [isAuthenticated]);

  return (
    <WebSocketContext.Provider value={{ connected, latestMonitor, latestIncident, latestNotification }}>
      {children}
    </WebSocketContext.Provider>
  );
};

export const useWebSocket = () => useContext(WebSocketContext);
