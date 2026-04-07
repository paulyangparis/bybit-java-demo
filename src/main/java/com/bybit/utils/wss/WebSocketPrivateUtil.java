package com.bybit.utils.wss;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.enums.ReadyState;
import org.java_websocket.handshake.ServerHandshake;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class WebSocketPrivateUtil {

    @Value("${bybit.websocket.private-url}")
    private String privateUrl;

    @Value("${bybit.websocket.ping-interval-seconds}")
    private int pingIntervalSeconds;

    @Value("${bybit.api.key}")
    private String key;

    @Value("${bybit.api.secret}")
    private String secret;

    public void connect(String topic) throws URISyntaxException {
        URI uri = new URI(privateUrl);
        WebSocketClient ws = getWebSocketClient(uri, topic);
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
        executor.scheduleAtFixedRate(() -> {
            try {
                if (ws.getReadyState() == ReadyState.OPEN) {
                    log.info("[{}] ---> Ping sent", topic);
                    ws.send("{\"op\":\"ping\"}");
                }
            } catch (Exception e) {
                log.error("[{}] Ping error: {}", topic, e.getMessage());
            }
        }, 0, pingIntervalSeconds, TimeUnit.SECONDS);
    }

    @NotNull
    public WebSocketClient getWebSocketClient(URI uri, String topic) {
        WebSocketClient ws = new WebSocketClient(uri) {
            @Override
            public void onOpen(ServerHandshake handshake) {
                log.info("[{}] ---> Connected", topic);
                WebSocketPrivateUtil.this.onOpen(this, topic);
            }

            @Override
            public void onMessage(String message) {
                log.info("[{}] Message received: {}", topic, message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                log.error("[{}] ### Closed ### code={}, reason={}", topic, code, reason);
            }

            @Override
            public void onError(Exception e) {
                log.error("[{}] ### Error ### {}", topic, e.getMessage());
            }
        };

        ws.connect();
        return ws;
    }

    public void onOpen(WebSocketClient ws, String topic) {
        log.info("[{}] Opened, sending auth...", topic);
        sendAuth(ws, topic);
        sendSubscription(ws, topic);
    }

    public void sendAuth(WebSocketClient ws, String topic) {
        long expires = Instant.now().toEpochMilli() + 10000;
        String _val = "GET/realtime" + expires;

        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hmacSha256 = mac.doFinal(_val.getBytes());
            var args = List.of(key, expires, Hex.encodeHexString(hmacSha256));
            var authMap = Map.of("req_id", UUID.randomUUID().toString(), "op", "auth", "args", args);
            var authJson = JSON.toJSONString(authMap);
            log.info("[{}] Auth message: {}", topic, authJson);
            ws.send(authJson);
        } catch (Exception e) {
            log.error("[{}] Failed to calculate hmac-sha256", topic, e);
            throw new RuntimeException("Failed to calculate hmac-sha256", e);
        }
    }

    public void sendSubscription(WebSocketClient ws, String topic) {
        Map<String, Object> subMessage = new HashMap<>();
        subMessage.put("req_id", UUID.randomUUID().toString());
        subMessage.put("op", "subscribe");
        subMessage.put("args", new String[]{topic});
        log.info("[{}] Subscribe message: {}", topic, JSON.toJSONString(subMessage));
        ws.send(JSON.toJSONString(subMessage));
    }
}
