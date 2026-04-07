package com.bybit.utils.wss;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;

/**
 * 用于手工验证 Bybit 私有 WebSocket 长连接是否可用的集成测试。
 */
@DisplayName("Bybit 私有 WebSocket 集成测试")
@Tag("wss")
@Tag("private")
@SpringBootTest
@Execution(ExecutionMode.CONCURRENT)
class WebSocketPrivateUtilTests {

    private final WebSocketPrivateUtil webSocketPrivateUtil;

    @Value("${bybit.websocket.private-topic.position-linear}")
    private String positionLinearTopic;


    @Value("${bybit.websocket.private-topic.order-linear}")
    private String orderLinearTopic;

    @Autowired
    WebSocketPrivateUtilTests(WebSocketPrivateUtil webSocketPrivateUtil) {
        this.webSocketPrivateUtil = webSocketPrivateUtil;
    }

    @Test
    @DisplayName("衍生品持仓正向合约")
    void PositionLinear() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        webSocketPrivateUtil.connect(positionLinearTopic);

        // 这里故意保持阻塞，方便在本地调试时持续观察服务端推送消息。
        latch.await();
    }

    @Test
    @DisplayName("订单正常合约")
    void OrderLinear() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        webSocketPrivateUtil.connect(orderLinearTopic);

        // 这里故意保持阻塞，方便在本地调试时持续观察服务端推送消息。
        latch.await();
    }

}
