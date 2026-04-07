package com.bybit.utils.http.pub;

import com.bybit.utils.request.BybitMarketTickersRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用于手工验证 Bybit 公共 Tickers HTTP 接口是否可用的集成测试。
 */
@DisplayName("Bybit 公共 Tickers HTTP 测试")
@Tag("http")
@Tag("public")
@SpringBootTest
class MarketTickersTests {

    private final MarketTickers marketTickers;

    @Autowired
    MarketTickersTests(MarketTickers marketTickers) {
        this.marketTickers = marketTickers;
    }

    @Test
    @DisplayName("查询 BTC 基础币种的行情 ticker 信息")
    void shouldQueryMarketTickers() {
        BybitMarketTickersRequest request = BybitMarketTickersRequest.builder()
                .category("linear")
                .baseCoin("BTC")
                .build();
        marketTickers.getTickers(request);
    }

}
