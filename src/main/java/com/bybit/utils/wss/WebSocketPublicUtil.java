package com.bybit.utils.wss;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.enums.ReadyState;
import org.java_websocket.handshake.ServerHandshake;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

@Slf4j
@Component
public class WebSocketPublicUtil {

    @Value("${bybit.websocket.public-url}")
    private String publicUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void connect(String topic) throws URISyntaxException, InterruptedException {
        URI uri = new URI(publicUrl);
        CountDownLatch connected = new CountDownLatch(1);
        WebSocketClient ws = getWebSocketClient(uri, topic, connected);

        ws.connect();
        connected.await();
        while (ws.getReadyState() == ReadyState.OPEN) {
            Thread.sleep(1000);
        }
    }

    @NotNull
    public WebSocketClient getWebSocketClient(URI uri, String topic, CountDownLatch connected) {
        return new WebSocketClient(uri) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                log.info("---->Connected");
                WebSocketPublicUtil.this.onOpen(this, topic);
                connected.countDown();
            }

            @Override
            public void onMessage(String message) {
                receive(message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                log.error("### about to close ###");
            }

            @Override
            public void onError(Exception ex) {
                log.error("### error ###{}", ex.getMessage(), ex);
            }
        };
    }

    public void onOpen(WebSocketClient ws, String topic) {
        log.info("opened");
        sendSubscription(ws, topic);
    }

    public void sendSubscription(WebSocketClient ws, String topic) {
        Map<String, Object> subscribeRequest = new HashMap<>();
        subscribeRequest.put("op", "subscribe");
        subscribeRequest.put("args", new String[]{topic});

        try {
            String subscribeMessage = objectMapper.writeValueAsString(subscribeRequest);
            log.info("Subscribe Message: {}", subscribeMessage);
            ws.send(subscribeMessage);
        } catch (Exception e) {
            log.error("Failed to send subscribe message", e);
            throw new RuntimeException("Failed to send subscribe message", e);
        }
    }

    public void receive(String message) {
        try {
            JsonNode data = objectMapper.readTree(message);
            log.info("Message received :{}", data);
        } catch (Exception e) {
            log.error("Failed to parse public websocket message", e);
        }
    }
}
