package com.bybit.utils.http.priv;

import com.bybit.utils.request.BybitSetLeverageRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用于手工验证 Bybit 设置杠杆 HTTP 接口是否可用的集成测试。
 */
@DisplayName("Bybit 设置杠杆 HTTP 测试")
@Tag("http")
@Tag("private")
@SpringBootTest
class PositionLeverageTests {

    private final PositionLeverage positionLeverage;

    @Autowired
    PositionLeverageTests(PositionLeverage positionLeverage) {
        this.positionLeverage = positionLeverage;
    }

    @Test
    @DisplayName("设置仓位杠杆")
    void shouldSetPositionLeverage() throws Exception {
        // 该测试会直接调用 Bybit UAT HTTP 接口修改杠杆，请确认当前账号和参数符合预期。
        BybitSetLeverageRequest request = BybitSetLeverageRequest.builder()
                .category("linear")
                .symbol("BTCUSDT")
                .buyLeverage("1")
                .sellLeverage("1")
                .build();
        positionLeverage.setLeverage(request);
    }

}
