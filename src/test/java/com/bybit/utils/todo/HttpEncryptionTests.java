package com.bybit.utils.todo;

import com.bybit.utils.request.todo.BybitOpenOrderRequest;
import com.bybit.utils.request.todo.BybitPlaceOrderRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用于手工验证 Bybit HTTP 签名调用是否可用的集成测试。
 */
@DisplayName("Bybit HTTP 测试")
@Tag("http")
@Tag("private")
@Tag("todo")
@SpringBootTest
class HttpEncryptionTests {

    private final HttpEncryption httpEncryption;

    @Autowired
    HttpEncryptionTests(HttpEncryption httpEncryption) {
        this.httpEncryption = httpEncryption;
    }

    @Test
    @DisplayName("查询当前未成交订单")
    void shouldQueryOpenOrders() throws Exception {
        // 该测试会直接调用 Bybit UAT HTTP 接口，适合本地手工联调时执行。
        BybitOpenOrderRequest request = BybitOpenOrderRequest.builder()
                .category("linear")
                .symbol("BTCUSDT")
                .settleCoin("USDT")
                .build();
        httpEncryption.getOpenOrder(request);
    }

    @Test
    @DisplayName("提交一笔限价单")
    void shouldPlaceOrder() throws Exception {
        // 该测试会直接调用 Bybit UAT HTTP 接口发起下单，请确认当前账号和参数符合预期。
        BybitPlaceOrderRequest request = BybitPlaceOrderRequest.builder()
                .category("linear")
                .symbol("BTCUSDT")
                .side("Buy")
                .positionIdx(0)
                .orderType("Limit")
                .qty("0.001")
                .price("18900")
                .timeInForce("GTC")
                .build();
        httpEncryption.placeOrder(request);
    }

}
