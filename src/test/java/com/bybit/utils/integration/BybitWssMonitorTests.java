package com.bybit.utils.integration;

import com.bybit.utils.wss.WebSocketPrivateUtil;
import com.bybit.utils.wss.WebSocketPublicUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Bybit WebSocket 持续监控测试。
 *
 * <p>整个类并发执行，三个方法同时启动互不阻塞。
 * 用于本地手工监控推送消息，<strong>请单独运行此类</strong>，
 * 不要加入 CI 流水线或与 {@link BybitIntegrationTests} 一起执行。
 */
@Slf4j
@DisplayName("Bybit WebSocket 持续监控")
@Tag("monitor")
@Tag("wss")
@SpringBootTest
@Execution(ExecutionMode.CONCURRENT)
class BybitWssMonitorTests {

    private final WebSocketPublicUtil webSocketPublicUtil;
    private final WebSocketPrivateUtil webSocketPrivateUtil;

    @Value("${bybit.websocket.public-topic.trades}")
    private List<String> publicTradeTopics;

    @Value("${bybit.websocket.private-topic.position-linear}")
    private String positionLinearTopic;

    @Value("${bybit.websocket.private-topic.order-linear}")
    private String orderLinearTopic;

    @Autowired
    BybitWssMonitorTests(WebSocketPublicUtil webSocketPublicUtil,
                         WebSocketPrivateUtil webSocketPrivateUtil) {
        this.webSocketPublicUtil = webSocketPublicUtil;
        this.webSocketPrivateUtil = webSocketPrivateUtil;
    }

    @Test
    @Tag("public")
    @DisplayName("持续监控公有 WebSocket：v5/public trade（10 个交易对）")
    void shouldMonitorPublicTrade() throws Exception {
        log.info("开始持续监控公有 WS trade，按 Ctrl+C 停止...");
        webSocketPublicUtil.connect(publicTradeTopics);
    }

    @Test
    @Tag("private")
    @DisplayName("持续监控私有 WebSocket：v5/private position.linear")
    void shouldMonitorPrivatePosition() throws Exception {
        log.info("开始持续监控私有 WS position.linear，按 Ctrl+C 停止...");
        webSocketPrivateUtil.connect(positionLinearTopic);
        new CountDownLatch(1).await();
    }

    @Test
    @Tag("private")
    @DisplayName("持续监控私有 WebSocket：v5/private order.linear")
    void shouldMonitorPrivateOrder() throws Exception {
        log.info("开始持续监控私有 WS order.linear，按 Ctrl+C 停止...");
        webSocketPrivateUtil.connect(orderLinearTopic);
        new CountDownLatch(1).await();
    }
}
