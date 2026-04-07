package com.bybit.utils.http.priv;

import com.bybit.utils.request.BybitPlaceOrderRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

/**
 * 用于手工验证 Bybit 下单 HTTP 接口是否可用的集成测试。
 */
@DisplayName("Bybit 下单 HTTP 测试")
@Tag("http")
@Tag("private")
@SpringBootTest
class PlaceOrderTests {

    private final PlaceOrder placeOrder;

    @Autowired
    PlaceOrderTests(PlaceOrder placeOrder) {
        this.placeOrder = placeOrder;
    }

    @Test
    @DisplayName("提交一笔 Linear Perp 限价单")
    void shouldPlaceOrder() throws Exception {
        String orderLinkId = "it-" + UUID.randomUUID().toString().replace("-", "");
        // 该测试会直接调用 Bybit UAT HTTP 接口发起下单，请确认当前账号和参数符合预期。
        BybitPlaceOrderRequest request = BybitPlaceOrderRequest.builder()
                .category("linear")
                .symbol("BTCUSDT")
                .side("Buy")
                .orderType("Limit")
                .qty("0.001")
                .price("1072112.40")
                .timeInForce("GTC")
                .orderLinkId(orderLinkId)
                .smpType("CancelTaker")
                .build();
        placeOrder.placeOrder(request);
    }
}
