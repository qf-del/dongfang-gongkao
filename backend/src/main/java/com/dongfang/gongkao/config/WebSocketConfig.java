package com.dongfang.gongkao.config;

import com.dongfang.gongkao.ws.PkWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 配置 —— 映射 /ws 到 PkWebSocketHandler
 * 对应原 Node 版 server.on("upgrade", ...) 路径
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final PkWebSocketHandler pkHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(pkHandler, "/ws")
                .setAllowedOriginPatterns("*");
    }
}
