# bybit-java-demo

基于 Spring Boot + Java 21 的 Bybit V5 API 集成示例项目，涵盖 HTTP REST 接口与 WebSocket 长连接的调用方式，所有示例均针对 **Linear Perpetual（线性永续合约）**。

---

## 技术栈

| 依赖 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 4.0.5 | 框架基础 |
| Java | 21 | 运行环境 |
| OkHttp | 5.3.0 | HTTP 请求 |
| Java-WebSocket | 1.6.0 | WebSocket 连接 |
| FastJSON | 2.0.61 | JSON 序列化 |
| Jackson | 2.21.2 | JSON 反序列化 |
| Hutool | 5.8.38 | 工具库 |
| Lombok | - | 代码简化 |
| Swagger Annotations | 2.2.39 | 参数说明 |

---

## 项目结构

```
src/
├── main/
│   ├── java/com/bybit/utils/
│   │   ├── http/
│   │   │   ├── pub/                      # 公共 HTTP 接口（无需签名）
│   │   │   │   ├── MarketKline.java       # K 线数据
│   │   │   │   ├── MarketTickers.java     # 行情 Tickers
│   │   │   │   └── MarketInstrumentsInfo.java  # 可交易产品信息
│   │   │   └── priv/                     # 私有 HTTP 接口（需要签名）
│   │   │       ├── PositionLeverage.java  # 设置杠杆
│   │   │       └── PlaceOrder.java        # 下单
│   │   ├── request/                      # 请求参数 DTO
│   │   │   ├── BybitMarketKlineRequest.java
│   │   │   ├── BybitMarketTickersRequest.java
│   │   │   ├── BybitMarketInstrumentsInfoRequest.java
│   │   │   ├── BybitSetLeverageRequest.java
│   │   │   └── BybitPlaceOrderRequest.java
│   │   ├── wss/                          # WebSocket 工具类
│   │   │   ├── WebSocketPublicUtil.java   # 公有 WS（行情推送）
│   │   │   └── WebSocketPrivateUtil.java  # 私有 WS（仓位/订单推送）
│   │   └── todo/                         # 待整理示例
│   │       └── HttpEncryption.java
│   └── resources/
│       ├── application.yaml              # 默认配置（生产端点）
│       ├── application-uat.yaml          # UAT 测试网配置
│       └── application-prod.yaml         # 生产环境配置
└── test/
    └── java/com/bybit/utils/
        ├── http/
        │   ├── pub/                      # 公共接口单元测试
        │   └── priv/                     # 私有接口单元测试
        ├── integration/                  # 集成测试套件
        │   ├── BybitIntegrationTests.java # 顺序执行的全链路测试
        │   └── BybitWssMonitorTests.java  # WebSocket 持续监控
        └── wss/                          # WebSocket 单元测试
```

---

## 环境配置

项目支持三个 Spring Profile，默认测试环境使用 **UAT（测试网）**。

| Profile | HTTP 端点 | WebSocket 端点 |
|---------|-----------|---------------|
| `uat`（默认） | `https://api-testnet.bybit.com` | `wss://stream-testnet.bybit.com` |
| `prod` | `https://api.bybit.com` | `wss://stream.bybit.com` |

### 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `BYBIT_API_KEY` | API Key | UAT 测试 Key |
| `BYBIT_API_SECRET` | API Secret | UAT 测试 Secret |
| `BYBIT_HTTP_RECV_WINDOW` | 请求有效窗口（毫秒） | `5000` |
| `SPRING_PROFILES_ACTIVE` | 激活的 Profile | `uat` |

---

## HTTP 接口示例

### 公共接口（无需签名）

#### 查询 K 线

```java
BybitMarketKlineRequest request = BybitMarketKlineRequest.builder()
        .category("linear")
        .symbol("BTCUSDT")
        .interval("5")   // 5 分钟
        .limit(10)
        .build();
marketKline.getKline(request);
```

#### 查询 Tickers

```java
BybitMarketTickersRequest request = BybitMarketTickersRequest.builder()
        .category("linear")
        .baseCoin("BTC")
        .build();
marketTickers.getTickers(request);
```

#### 查询可交易产品信息

```java
BybitMarketInstrumentsInfoRequest request = BybitMarketInstrumentsInfoRequest.builder()
        .category("linear")
        .symbol("BTCUSDT")
        .build();
marketInstrumentsInfo.getInstrumentsInfo(request);
```

### 私有接口（HmacSHA256 签名）

签名方式：`HmacSHA256(timestamp + apiKey + recvWindow + requestBody)`，通过 Header 传递。

```
X-BAPI-API-KEY: <apiKey>
X-BAPI-SIGN: <signature>
X-BAPI-SIGN-TYPE: 2
X-BAPI-TIMESTAMP: <timestamp>
X-BAPI-RECV-WINDOW: <recvWindow>
```

#### 设置杠杆

```java
BybitSetLeverageRequest request = BybitSetLeverageRequest.builder()
        .category("linear")
        .symbol("BTCUSDT")
        .buyLeverage("1")
        .sellLeverage("1")
        .build();
positionLeverage.setLeverage(request);
```

#### 下单

```java
BybitPlaceOrderRequest request = BybitPlaceOrderRequest.builder()
        .category("linear")
        .symbol("BTCUSDT")
        .side("Buy")
        .orderType("Limit")
        .qty("0.001")
        .price("50000.00")
        .timeInForce("GTC")
        .orderLinkId("my-order-" + UUID.randomUUID())
        .smpType("CancelTaker")
        .build();
placeOrder.placeOrder(request);
```

---

## WebSocket 接口示例

### 公有 WebSocket（行情推送）

订阅 10 个交易对的实时成交数据，一条连接逐个发送订阅消息：

```java
// topics 从配置注入：publicTrade.BTCUSDT, publicTrade.ETHUSDT, ...
webSocketPublicUtil.connect(publicTradeTopics);  // 阻塞直到连接断开
```

日志格式：
```
[PUBLIC-TRADE | BTCUSDT,ETHUSDT,...] ---> Connected
[publicTrade.BTCUSDT] Message received: {...}
[publicTrade.MNTUSDT] Message received: {...}
```

### 私有 WebSocket（仓位 / 订单推送）

```java
// 连接并订阅，内部启动定时 ping（每 20 秒），非阻塞
webSocketPrivateUtil.connect("position.linear");
webSocketPrivateUtil.connect("order.linear");
```

鉴权方式：连接成功后发送 HmacSHA256 签名的 auth 消息，再发送订阅消息。

---

## 支持的交易对

项目中预配置的 10 个 Linear Perp 交易对：

| 交易对 | 说明 |
|--------|------|
| BTCUSDT | 比特币 / USDT |
| ETHUSDT | 以太坊 / USDT |
| SOLUSDT | Solana / USDT |
| XAUUSDT | 黄金 / USDT |
| XAGUSDT | 白银 / USDT |
| MNTUSDT | MNT / USDT |
| XRPUSDT | 瑞波币 / USDT |
| BNBUSDT | BNB / USDT |
| BTCUSDC | 比特币 / USDC |
| ETHUSDC | 以太坊 / USDC |

---

## 运行测试

### 全链路集成测试（顺序执行）

```bash
./mvnw test -Dtest=BybitIntegrationTests
```

执行顺序：

| 顺序 | 内容 | 类型 |
|------|------|------|
| @Order(1) | 批量将 10 个交易对杠杆设为 1x | 私有 HTTP |
| @Order(2) | 公有 WS 订阅，观察 8 秒后关闭 | 公有 WS |
| @Order(3) | 私有 WS 订阅 position + order，观察 8 秒 | 私有 WS |
| @Order(4) | 随机交易对查询 K 线 3-5 次 | 公有 HTTP |
| @Order(5) | 随机交易对查询 Tickers 3-5 次 | 公有 HTTP |
| @Order(6) | 随机交易对查询 Instruments Info 1 次 | 公有 HTTP |

### 单个接口测试

```bash
# 公共接口
./mvnw test -Dtest=MarketKlineTests
./mvnw test -Dtest=MarketTickersTests
./mvnw test -Dtest=MarketInstrumentsInfoTests

# 私有接口
./mvnw test -Dtest=PositionLeverageTests
./mvnw test -Dtest=PlaceOrderTests
```

### WebSocket 持续监控（手动运行，永久阻塞）

```bash
# 同时监控公有 trade + 私有 position + 私有 order（三个并发）
./mvnw test -Dtest=BybitWssMonitorTests

# 仅监控公有行情
./mvnw test -Dtest=WebSocketPublicUtilTests

# 仅监控私有仓位 + 订单（两个并发）
./mvnw test -Dtest=WebSocketPrivateUtilTests
```

> ⚠️ 监控类测试会**永久阻塞**，需手动停止（Ctrl+C 或 IDEA 停止按钮）。

---

## 注意事项

- 所有测试默认运行在 **UAT 测试网**，不影响生产账户
- 切换生产环境：设置环境变量 `SPRING_PROFILES_ACTIVE=prod` 并配置正式的 `BYBIT_API_KEY` / `BYBIT_API_SECRET`
- `BTCUSDC` 和 `ETHUSDC` 在 UAT 测试网暂不支持，生产环境正常
- `orderLinkId` 使用 UUID 后缀保证幂等性，避免重复下单
