package com.example.demo;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ChatHandler cookieChatHandler = new ChatHandler(true); // true = utilise session cookie
    private final ChatHandler tokenChatHandler = new ChatHandler(false); // false = utilise token URL

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(tokenChatHandler, "/ws")
                .addInterceptors(new TokenHandshakeInterceptor())
                .setAllowedOrigins("*");

        registry.addHandler(cookieChatHandler, "/ws-cookie")
                .addInterceptors(new CookieHandshakeInterceptor())
                .setAllowedOrigins("*");
    }
}

