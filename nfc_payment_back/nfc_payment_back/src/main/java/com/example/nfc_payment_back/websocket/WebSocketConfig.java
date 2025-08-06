package com.example.nfc_payment_back.websocket; // パッケージ名を修正

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // WebSocketメッセージブローカーを有効にする
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // メッセージのプレフィックスを設定 (クライアントが購読するトピック)
        config.enableSimpleBroker("/topic");
        // アプリケーションがサーバーへのメッセージ送信に使用するプレフィックスを設定
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // WebSocket接続のエンドポイントを登録
        // SockJSを有効にすることで、WebSocketが利用できない環境でもフォールバックする
        registry.addEndpoint("/ws").setAllowedOriginPatterns("http://localhost:3000").withSockJS();
    }
}