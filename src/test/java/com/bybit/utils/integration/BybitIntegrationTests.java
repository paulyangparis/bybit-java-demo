package com.bybit.utils.integration;

import com.bybit.utils.http.priv.PlaceOrder;
import com.bybit.utils.http.priv.PositionLeverage;
import com.bybit.utils.http.pub.MarketInstrumentsInfo;
import com.bybit.utils.http.pub.MarketKline;
import com.bybit.utils.http.pub.MarketTickers;
import com.bybit.utils.request.BybitMarketInstrumentsInfoRequest;
import com.bybit.utils.request.BybitMarketKlineRequest;
import com.bybit.utils.request.BybitMarketTickersRequest;
import com.bybit.utils.request.BybitPlaceOrderRequest;
import com.bybit.utils.request.BybitSetLeverageRequest;
import com.bybit.utils.wss.WebSocketPrivateUtil;
import com.bybit.utils.wss.WebSocketPublicUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Bybit Linear Perp 集成测试套件，按顺序执行：
 * <ol>
 *   <li>批量将 10 个交易对杠杆设置为 1 倍</li>
 *   <li>订阅公有 WebSocket（v5/public trade），观察 30 秒后关闭</li>
 *   <li>订阅私有 WebSocket（v5/private position + order），观察 30 秒后关闭</li>
 *   <li>随机交易对请求 3-5 次 K 线</li>
 *   <li>随机交易对请求 3-5 次 Tickers</li>
 *   <li>随机交易对请求 1 次 Instruments Info</li>
 *   <li>提交一笔 Linear Perp 限价单</li>
 * </ol>
 */
@Slf4j
@DisplayName("Bybit Linear Perp 集成测试套件")
@Tag("integration")
@Tag("http")
@TestMethodOrder(OrderAnnotation.class)
@SpringBootTest
class BybitIntegrationTests {

    private static final List<String> SYMBOLS = List.of(
            "BTCUSDT", "ETHUSDT", "SOLUSDT", "XAUUSDT", "XAGUSDT",
            "MNTUSDT", "XRPUSDT", "BNBUSDT", "BTCUSDC", "ETHUSDC"
    );

    /** 公有/私有 WebSocket 的短暂观察窗口（秒） */
    private static final int OBSERVE_SECONDS = 8;

    private final PlaceOrder placeOrder;
    private final PositionLeverage positionLeverage;
    private final WebSocketPublicUtil webSocketPublicUtil;
    private final WebSocketPrivateUtil webSocketPrivateUtil;
    private final MarketKline marketKline;
    private final MarketTickers marketTickers;
    private final MarketInstrumentsInfo marketInstrumentsInfo;

    @Value("${bybit.websocket.public-topic.trades}")
    private List<String> publicTradeTopics;

    @Value("${bybit.websocket.private-topic.position-linear}")
    private String positionLinearTopic;

    @Value("${bybit.websocket.private-topic.order-linear}")
    private String orderLinearTopic;

    @Autowired
    BybitIntegrationTests(PlaceOrder placeOrder,
                          PositionLeverage positionLeverage,
                          WebSocketPublicUtil webSocketPublicUtil,
                          WebSocketPrivateUtil webSocketPrivateUtil,
                          MarketKline marketKline,
                          MarketTickers marketTickers,
                          MarketInstrumentsInfo marketInstrumentsInfo) {
        this.placeOrder = placeOrder;
        this.positionLeverage = positionLeverage;
        this.webSocketPublicUtil = webSocketPublicUtil;
        this.webSocketPrivateUtil = webSocketPrivateUtil;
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
    @Tag("wss")
    @DisplayName("[2] 订阅公有 WebSocket trade，观察 30 秒后关闭")
    void shouldObservePublicWsForShortWindow() throws Exception {
        // connect() 是阻塞的，放入后台线程执行，主线程等待 OBSERVE_SECONDS 后取消
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<?> future = executor.submit(() -> {
            try {
                webSocketPublicUtil.connect(publicTradeTopics);
            } catch (Exception e) {
                log.info("Public WS 已关闭: {}", e.getMessage());
            }
        });
        try {
            future.get(OBSERVE_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.info("Public WS 观察窗口结束，关闭连接");
            future.cancel(true);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @Order(3)
    @Tag("private")
    @Tag("wss")
    @DisplayName("[3] 订阅私有 WebSocket position + order，观察 30 秒后关闭")
    void shouldObservePrivateWsForShortWindow() throws Exception {
        // connect() 是非阻塞的，直接调用后 sleep 观察
        webSocketPrivateUtil.connect(positionLinearTopic);
        webSocketPrivateUtil.connect(orderLinearTopic);
        log.info("私有 WebSocket 已连接，开始观察 {} 秒...", OBSERVE_SECONDS);
        Thread.sleep(OBSERVE_SECONDS * 1000L);
        log.info("私有 WebSocket 观察窗口结束");
    }

    @Test
    @Order(4)
    @Tag("public")
    @DisplayName("[4] 随机交易对：请求 3-5 次 K 线")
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
    @Order(5)
    @Tag("public")
    @DisplayName("[5] 随机交易对：请求 3-5 次 Tickers")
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
    @Order(6)
    @Tag("public")
    @DisplayName("[6] 随机交易对：请求 1 次 Instruments Info")
    void shouldQueryInstrumentsInfoForRandomSymbol() {
        Random random = new Random();
        String symbol = SYMBOLS.get(random.nextInt(SYMBOLS.size()));
        log.info("随机选中交易对: {}，Instruments Info 请求次数: 1", symbol);

        marketInstrumentsInfo.getInstrumentsInfo(BybitMarketInstrumentsInfoRequest.builder()
                .category("linear")
                .symbol(symbol)
                .build());
    }

    @Test
    @Order(7)
    @Tag("private")
    @DisplayName("[7] 提交一笔 Linear Perp 限价单")
    void shouldPlaceLinearPerpLimitOrder() throws Exception {
        String orderLinkId = "it-" + UUID.randomUUID().toString().replace("-", "");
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
