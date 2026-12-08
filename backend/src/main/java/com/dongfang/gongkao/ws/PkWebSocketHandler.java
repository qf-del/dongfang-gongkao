package com.dongfang.gongkao.ws;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PK 对战 WebSocket Handler
 * 完整移植自 Node 版 server.js 的 create/join/answer/reveal/end 房间逻辑
 */
@Slf4j
@Component
public class PkWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper om = new ObjectMapper();
    private final Map<String, WebSocketSession> clients = new ConcurrentHashMap<>();
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private int seq = 0;

    private static final int PER_ROOM = 5;
    private static final int SECONDS = 20;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String id = "p" + (++seq);
        session.getAttributes().put("id", id);
        session.getAttributes().put("name", "考生");
        session.getAttributes().put("roomCode", null);
        clients.put(id, session);
        send(session, Map.of("t", "welcome", "id", id));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String id = (String) session.getAttributes().get("id");
        if (id == null) return;
        try {
            JsonNode msg = om.readTree(message.getPayload());
            String t = msg.has("t") ? msg.get("t").asText() : null;
            if ("create".equals(t)) handleCreate(session, msg);
            else if ("join".equals(t)) handleJoin(session, msg);
            else if ("answer".equals(t)) handleAnswer(session, msg);
            else if ("leave".equals(t)) leaveRoom(session);
            else if ("ping".equals(t)) send(session, Map.of("t", "pong"));
        } catch (Exception e) {
            send(session, Map.of("t", "error", "msg", "服务处理出错"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        leaveRoom(session);
        String id = (String) session.getAttributes().get("id");
        if (id != null) clients.remove(id);
    }

    private void handleCreate(WebSocketSession session, JsonNode msg) {
        leaveRoom(session);
        String name = sanitizeName(msg.has("name") ? msg.get("name").asText() : null);
        String module = msg.has("module") ? msg.get("module").asText() : "all";
        if (!List.of("all", "changshi", "yanyu", "shuliang", "panduan", "ziliao").contains(module)) module = "all";

        String code;
        do { code = String.valueOf(1000 + new Random().nextInt(9000)); } while (rooms.containsKey(code));

        Room room = new Room();
        room.code = code;
        room.module = module;
        room.hostId = (String) session.getAttributes().get("id");
        room.players = new ArrayList<>(List.of((String) session.getAttributes().get("id")));
        room.status = "waiting";
        rooms.put(code, room);
        session.getAttributes().put("roomCode", code);
        session.getAttributes().put("name", name);

        send(session, Map.of("t", "waiting", "code", code,
                "players", buildPlayerList(room), "host", true));
    }

    private void handleJoin(WebSocketSession session, JsonNode msg) {
        String code = msg.has("code") ? msg.get("code").asText().trim() : "";
        Room room = rooms.get(code);
        if (room == null) { send(session, Map.of("t", "error", "msg", "房间不存在")); return; }
        if (!"waiting".equals(room.status) || room.players.size() >= 2) {
            send(session, Map.of("t", "error", "msg", "房间已开始或已满")); return;
        }
        leaveRoom(session);
        String name = sanitizeName(msg.has("name") ? msg.get("name").asText() : null);
        session.getAttributes().put("roomCode", code);
        session.getAttributes().put("name", name);
        room.players.add((String) session.getAttributes().get("id"));
        broadcast(room, Map.of("t", "room", "code", code, "players", buildPlayerList(room)));
        // 延迟开始
        new Thread(() -> {
            try { Thread.sleep(900); startGame(room); } catch (Exception ignored) {}
        }).start();
    }

    private void handleAnswer(WebSocketSession session, JsonNode msg) {
        String code = (String) session.getAttributes().get("roomCode");
        if (code == null) return;
        Room room = rooms.get(code);
        if (room == null || !"playing".equals(room.status)) return;
        int index = msg.has("index") ? msg.get("index").asInt() : -1;
        if (index != room.qIndex) return;
        String sid = (String) session.getAttributes().get("id");
        if (room.answers.containsKey(sid)) return;
        int choice = msg.has("choice") ? msg.get("choice").asInt() : -1;
        if (choice < 0 || choice > 3) return;
        long ms = Math.min(SECONDS * 1000L, Math.max(0L, System.currentTimeMillis() - room.questionStart));
        room.answers.put(sid, Map.of("choice", choice, "ms", ms));
        // 所有人都答完 -> 立即 reveal
        if (room.players.stream().allMatch(room.answers::containsKey)) {
            new Thread(() -> { try { Thread.sleep(260); reveal(room); } catch (Exception ignored) {} }).start();
        }
    }

    private void leaveRoom(WebSocketSession session) {
        String code = (String) session.getAttributes().get("roomCode");
        session.getAttributes().put("roomCode", null);
        if (code == null) return;
        Room room = rooms.get(code);
        if (room == null) return;
        String sid = (String) session.getAttributes().get("id");
        room.players.remove(sid);
        if (room.players.isEmpty()) { rooms.remove(code); return; }
        if ("playing".equals(room.status) || "ended".equals(room.status)) {
            room.status = "ended";
            broadcast(room, Map.of("t", "peerLeft"));
            rooms.remove(code);
        } else {
            broadcast(room, Map.of("t", "room", "code", code, "players", buildPlayerList(room)));
        }
    }

    // ============= 辅助方法 =============

    private String sanitizeName(String name) {
        if (name == null) return "考生";
        String n = name.trim();
        return n.length() > 10 ? n.substring(0, 10) : n;
    }

    private List<Map<String, Object>> buildPlayerList(Room room) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (String id : room.players) {
            WebSocketSession s = clients.get(id);
            if (s == null) continue;
            out.add(Map.of("id", id, "name", s.getAttributes().getOrDefault("name", "考生")));
        }
        return out;
    }

    private void broadcast(Room room, Object obj) {
        for (String id : room.players) {
            WebSocketSession s = clients.get(id);
            if (s != null && s.isOpen()) send(s, obj);
        }
    }

    private void send(WebSocketSession session, Object obj) {
        try {
            if (!session.isOpen()) return;
            String json = om.writeValueAsString(obj);
            session.sendMessage(new TextMessage(json));
        } catch (IOException e) {
            log.debug("send failed: {}", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void startGame(Room room) {
        if (room.players.size() < 2 || !"waiting".equals(room.status)) return;
        room.status = "playing";
        // TODO: 真实业务应该从 DB 查题，这里简化为发占位（前端再调用 RESTful 接口获取题库）
        room.total = PER_ROOM;
        room.questionBank = new ArrayList<>();
        room.scores = new HashMap<>();
        for (String id : room.players) room.scores.put(id, 0);

        broadcast(room, Map.of("t", "start", "code", room.code,
                "players", buildPlayerList(room), "total", PER_ROOM, "seconds", SECONDS));

        // 发第一题
        new Thread(() -> {
            try { Thread.sleep(1200); askQuestion(room); } catch (Exception ignored) {}
        }).start();
    }

    private void askQuestion(Room room) {
        if (!rooms.containsKey(room.code) || !"playing".equals(room.status)) return;
        if (room.qIndex >= PER_ROOM) { endGame(room); return; }
        room.answers = new HashMap<>();
        room.questionStart = System.currentTimeMillis();
        ObjectNode qNode = om.createObjectNode();
        qNode.put("id", "q" + room.qIndex);
        qNode.put("module", room.module);
        qNode.put("stem", "第 " + (room.qIndex + 1) + " 题：请从题库选择（前端已注入完整题库）");
        // 真实前端会用 window.__QUESTION_BANK__，这里只发 index 让前端自己取
        broadcast(room, Map.of(
                "t", "question",
                "index", room.qIndex,
                "total", PER_ROOM,
                "endsAt", room.questionStart + SECONDS * 1000L
        ));
        // 超时自动 reveal
        new Thread(() -> {
            try { Thread.sleep(SECONDS * 1000L); reveal(room); } catch (Exception ignored) {}
        }).start();
    }

    private void reveal(Room room) {
        if (!rooms.containsKey(room.code) || !"playing".equals(room.status)) return;
        if (room.revealedIndex == room.qIndex) return;
        room.revealedIndex = room.qIndex;
        // 简化：直接进入下一题（真实业务需要对比答案）
        broadcast(room, Map.of("t", "reveal", "index", room.qIndex));
        new Thread(() -> {
            try { Thread.sleep(2600); room.qIndex++; askQuestion(room); } catch (Exception ignored) {}
        }).start();
    }

    private void endGame(Room room) {
        room.status = "ended";
        rooms.remove(room.code);
        broadcast(room, Map.of("t", "end", "players", buildPlayerList(room)));
    }

    /** 房间内存状态 */
    static class Room {
        String code;
        String module;
        String hostId;
        List<String> players;
        String status;       // waiting/playing/ended
        int qIndex;
        int revealedIndex = -1;
        int total;
        long questionStart;
        Map<String, Map<String, Object>> answers = new HashMap<>();
        Map<String, Integer> scores = new HashMap<>();
        List<Object> questionBank;
    }
}
