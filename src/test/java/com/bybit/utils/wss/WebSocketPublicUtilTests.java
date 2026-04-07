package com.bybit.utils.wss;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * 用于手工验证 Bybit 公有 WebSocket 长连接是否可用的集成测试。
 */
@DisplayName("Bybit 公有 WebSocket 集成测试")
@Tag("wss")
@Tag("public")
@SpringBootTest
@Execution(ExecutionMode.CONCURRENT)
class WebSocketPublicUtilTests {

    private final WebSocketPublicUtil webSocketPublicUtil;

    @Value("${bybit.websocket.public-topic.trades}")
    private List<String> publicTradeTopics;

    @Autowired
    WebSocketPublicUtilTests(WebSocketPublicUtil webSocketPublicUtil) {
        this.webSocketPublicUtil = webSocketPublicUtil;
    }

    @Test
    @DisplayName("连接公有 WebSocket 并保持监听")
    void tradeListening() throws Exception {
        // 这里会保持阻塞，方便在本地调试时持续观察服务端推送消息。
        webSocketPublicUtil.connect(publicTradeTopics);
    }

}
