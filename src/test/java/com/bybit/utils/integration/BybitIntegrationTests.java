package com.bybit.utils.integration;

import com.bybit.utils.http.priv.PositionLeverage;
import com.bybit.utils.http.pub.MarketInstrumentsInfo;
import com.bybit.utils.http.pub.MarketKline;
import com.bybit.utils.http.pub.MarketTickers;
import com.bybit.utils.request.BybitMarketInstrumentsInfoRequest;
import com.bybit.utils.request.BybitMarketKlineRequest;
import com.bybit.utils.request.BybitMarketTickersRequest;
import com.bybit.utils.request.BybitSetLeverageRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Random;

/**
 * Bybit Linear Perp 集成测试套件：
 * <ol>
 *   <li>批量将 10 个交易对杠杆设置为 1 倍</li>
 *   <li>随机选一个交易对，请求 3-5 次 K 线</li>
 *   <li>随机选一个交易对，请求 3-5 次 Tickers</li>
 *   <li>随机选一个交易对，请求 1 次 Instruments Info</li>
 * </ol>
 */
@Slf4j
@DisplayName("Bybit Linear Perp 集成测试套件")
@Tag("integration")
@TestMethodOrder(OrderAnnotation.class)
@SpringBootTest
class BybitIntegrationTests {

    private static final List<String> SYMBOLS = List.of(
            "BTCUSDT", "ETHUSDT", "SOLUSDT", "XAUUSDT", "XAGUSDT",
            "MNTUSDT", "XRPUSDT", "BNBUSDT", "BTCUSDC", "ETHUSDC"
    );

    private final PositionLeverage positionLeverage;
    private final MarketKline marketKline;
    private final MarketTickers marketTickers;
    private final MarketInstrumentsInfo marketInstrumentsInfo;

    @Autowired
    BybitIntegrationTests(PositionLeverage positionLeverage,
                          MarketKline marketKline,
                          MarketTickers marketTickers,
                          MarketInstrumentsInfo marketInstrumentsInfo) {
        this.positionLeverage = positionLeverage;
        this.marketKline = marketKline;
        this.marketTickers = marketTickers;
        this.marketInstrumentsInfo = marketInstrumentsInfo;
    }

    @Test
    @Order(1)
    @Tag("private")
    @DisplayName("[1] 批量将 10 个 Linear Perp 交易对的多空杠杆设置为 1 倍")
    void shouldSetAllSymbolsLeverageTo1() throws Exception {
        for (String symbol : SYMBOLS) {
            positionLeverage.setLeverage(BybitSetLeverageRequest.builder()
                    .category("linear")
                    .symbol(symbol)
                    .buyLeverage("1")
                    .sellLeverage("1")
                    .build());
        }
    }

    @Test
    @Order(2)
    @Tag("public")
    @DisplayName("[2] 随机交易对：请求 3-5 次 K 线")
    void shouldQueryKlineForRandomSymbol() {
        Random random = new Random();
        String symbol = SYMBOLS.get(random.nextInt(SYMBOLS.size()));
        int count = 3 + random.nextInt(3);
        log.info("随机选中交易对: {}，K 线请求次数: {}", symbol, count);

        for (int i = 1; i <= count; i++) {
            log.info("K 线请求 [{}/{}]", i, count);
            marketKline.getKline(BybitMarketKlineRequest.builder()
                    .category("linear")
                    .symbol(symbol)
                    .interval("5")
                    .limit(10)
                    .build());
        }
    }

    @Test
    @Order(3)
    @Tag("public")
    @DisplayName("[3] 随机交易对：请求 3-5 次 Tickers")
    void shouldQueryTickersForRandomSymbol() {
        Random random = new Random();
        String symbol = SYMBOLS.get(random.nextInt(SYMBOLS.size()));
        int count = 3 + random.nextInt(3);
        log.info("随机选中交易对: {}，Tickers 请求次数: {}", symbol, count);

        for (int i = 1; i <= count; i++) {
            log.info("Tickers 请求 [{}/{}]", i, count);
            marketTickers.getTickers(BybitMarketTickersRequest.builder()
                    .category("linear")
                    .baseCoin(symbol.replace("USDT", "").replace("USDC", ""))
                    .build());
        }
    }

    @Test
    @Order(4)
    @Tag("public")
    @DisplayName("[4] 随机交易对：请求 1 次 Instruments Info")
    void shouldQueryInstrumentsInfoForRandomSymbol() {
        Random random = new Random();
        String symbol = SYMBOLS.get(random.nextInt(SYMBOLS.size()));
        log.info("随机选中交易对: {}，Instruments Info 请求次数: 1", symbol);

        marketInstrumentsInfo.getInstrumentsInfo(BybitMarketInstrumentsInfoRequest.builder()
                .category("linear")
                .symbol(symbol)
                .build());
    }
}
