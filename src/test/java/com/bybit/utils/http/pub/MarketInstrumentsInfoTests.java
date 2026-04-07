package com.bybit.utils.http.pub;

import com.bybit.utils.request.BybitMarketInstrumentsInfoRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用于手工验证 Bybit 公共 Instruments Info HTTP 接口是否可用的集成测试。
 */
@DisplayName("Bybit 公共 Instruments Info HTTP 测试")
@Tag("http")
@Tag("public")
@SpringBootTest
class MarketInstrumentsInfoTests {

    private final MarketInstrumentsInfo marketInstrumentsInfo;

    @Autowired
    MarketInstrumentsInfoTests(MarketInstrumentsInfo marketInstrumentsInfo) {
        this.marketInstrumentsInfo = marketInstrumentsInfo;
    }

    @Test
    @DisplayName("查询 BTCUSDT 的可交易产品基础信息")
    void shouldQueryMarketInstrumentsInfo() {
        BybitMarketInstrumentsInfoRequest request = BybitMarketInstrumentsInfoRequest.builder()
                .category("linear")
                .symbol("BTCUSDT")
                .limit(10)
                .build();
        marketInstrumentsInfo.getInstrumentsInfo(request);
    }

}
