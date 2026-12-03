package com.apisentinel.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketService {

    private static final Logger log = LoggerFactory.getLogger(WebSocketService.class);

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastDashboardUpdate(Object update) {
        try {
            messagingTemplate.convertAndSend("/topic/dashboard", update);
        } catch (Exception e) {
            log.warn("Failed to broadcast dashboard update over WebSocket: {}", e.getMessage());
        }
    }

    public void broadcastMonitorUpdate(Object update) {
        try {
            messagingTemplate.convertAndSend("/topic/monitors", update);
        } catch (Exception e) {
            log.warn("Failed to broadcast monitor update over WebSocket: {}", e.getMessage());
        }
    }

    public void broadcastIncidentUpdate(Object update) {
        try {
            messagingTemplate.convertAndSend("/topic/incidents", update);
        } catch (Exception e) {
            log.warn("Failed to broadcast incident update over WebSocket: {}", e.getMessage());
        }
    }

    public void broadcastNotification(Object notification) {
        try {
            messagingTemplate.convertAndSend("/topic/notifications", notification);
        } catch (Exception e) {
            log.warn("Failed to broadcast notification over WebSocket: {}", e.getMessage());
        }
    }
}
