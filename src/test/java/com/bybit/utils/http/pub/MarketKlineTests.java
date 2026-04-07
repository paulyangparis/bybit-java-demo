package com.bybit.utils.http.pub;

import com.bybit.utils.request.BybitMarketKlineRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用于手工验证 Bybit 公共 K 线 HTTP 接口是否可用的集成测试。
 */
@DisplayName("Bybit 公共 K 线 HTTP 测试")
@Tag("http")
@Tag("public")
@SpringBootTest
class MarketKlineTests {

    private final MarketKline marketKline;

    @Autowired
    MarketKlineTests(MarketKline marketKline) {
        this.marketKline = marketKline;
    }

    @Test
    @DisplayName("查询 BTCUSDT 的 5 分钟 K 线")
    void shouldQueryMarketKline() {
        BybitMarketKlineRequest request = BybitMarketKlineRequest.builder()
                .symbol("BTCUSDT")
                .interval("5")
                .limit(10)
                .category("linear")
                .build();
        marketKline.getKline(request);
    }

}
