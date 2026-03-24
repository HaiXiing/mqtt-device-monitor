package com.eurasia.mqtt_device_monitor.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
@ServerEndpoint("/ws/monitor") // 前端连接的地址: ws://127.0.0.1:8888/ws/monitor
public class WebSocketServer {

    // 线程安全的集合，用来存放目前所有连接上的前端页面
    private static final CopyOnWriteArraySet<Session> sessions = new CopyOnWriteArraySet<>();

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        log.info("🌐 有新的前端看板连接加入！当前在线看板数: {}", sessions.size());
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        log.info("❌ 有前端看板断开连接。当前在线看板数: {}", sessions.size());
    }

    /**
     * 核心方法：向所有在线的前端页面广播消息
     */
    public static void broadcast(String message) {
        for (Session session : sessions) {
            try {
                // 异步发送文本消息给前端
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.error("WebSocket 发送消息异常", e);
            }
        }
    }
}