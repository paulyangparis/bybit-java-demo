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
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

@Slf4j
@Component
public class WebSocketPublicUtil {

    @Value("${bybit.websocket.public-url}")
    private String publicUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void connect(List<String> topics) throws URISyntaxException, InterruptedException {
        URI uri = new URI(publicUrl);
        CountDownLatch connected = new CountDownLatch(1);
        WebSocketClient ws = getWebSocketClient(uri, topics, connected);

        ws.connect();
        connected.await();
        while (ws.getReadyState() == ReadyState.OPEN) {
            Thread.sleep(1000);
        }
    }

    @NotNull
    public WebSocketClient getWebSocketClient(URI uri, List<String> topics, CountDownLatch connected) {
        return new WebSocketClient(uri) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                log.info("[{}] ---> Connected", label(topics));
                WebSocketPublicUtil.this.onOpen(this, topics);
                connected.countDown();
            }

            @Override
            public void onMessage(String message) {
                receive(topics, message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                log.error("[{}] ### Closed ### code={}, reason={}", label(topics), code, reason);
            }

            @Override
            public void onError(Exception ex) {
                log.error("[{}] ### Error ### {}", label(topics), ex.getMessage(), ex);
            }
        };
    }

    public void onOpen(WebSocketClient ws, List<String> topics) {
        log.info("[{}] Opened, sending subscription...", label(topics));
        sendSubscription(ws, topics);
    }

    public void sendSubscription(WebSocketClient ws, List<String> topics) {
        for (String topic : topics) {
            Map<String, Object> subscribeRequest = new HashMap<>();
            subscribeRequest.put("op", "subscribe");
            subscribeRequest.put("args", new String[]{topic});

            try {
                String subscribeMessage = objectMapper.writeValueAsString(subscribeRequest);
                log.info("[{}] Subscribe message: {}", topic, subscribeMessage);
                ws.send(subscribeMessage);
            } catch (Exception e) {
                log.error("[{}] Failed to send subscribe message", topic, e);
                throw new RuntimeException("Failed to send subscribe message", e);
            }
        }
    }

    public void receive(List<String> topics, String message) {
        try {
            JsonNode data = objectMapper.readTree(message);
            String topic = data.has("topic") ? data.get("topic").asText() : label(topics);
            log.info("[{}] Message received: {}", topic, data);
        } catch (Exception e) {
            log.error("[{}] Failed to parse message", label(topics), e);
        }
    }

    private static String label(List<String> topics) {
        String symbols = topics.stream()
                .map(t -> t.replace("publicTrade.", ""))
                .collect(Collectors.joining(","));
        return "PUBLIC-TRADE | " + symbols;
    }
}
