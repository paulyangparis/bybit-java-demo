# bybit-java-demo

基于 Spring Boot + Java 21 的 Bybit V5 API 集成示例项目，涵盖 HTTP REST 接口与 WebSocket 长连接的调用方式，当前示例主要针对 **Linear Perpetual（线性永续合约）**。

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

```text
src/
├── main/
│   ├── java/com/bybit/utils/
│   │   ├── http/
│   │   │   ├── pub/                        # 公共 HTTP 接口（无需签名）
│   │   │   │   ├── MarketKline.java
│   │   │   │   ├── MarketTickers.java
│   │   │   │   └── MarketInstrumentsInfo.java
│   │   │   └── priv/                       # 私有 HTTP 接口（需要签名）
│   │   │       ├── PositionLeverage.java
│   │   │       └── PlaceOrder.java
│   │   ├── request/                        # 请求参数 DTO
│   │   │   ├── BybitMarketKlineRequest.java
│   │   │   ├── BybitMarketTickersRequest.java
│   │   │   ├── BybitMarketInstrumentsInfoRequest.java
│   │   │   ├── BybitSetLeverageRequest.java
│   │   │   └── BybitPlaceOrderRequest.java
│   │   ├── wss/                            # WebSocket 工具类
│   │   │   ├── WebSocketPublicUtil.java
│   │   │   └── WebSocketPrivateUtil.java
│   │   └── todo/                           # 待整理示例
│   │       └── HttpEncryption.java
│   └── resources/
│       ├── application.yaml                # 公共基础配置
│       ├── application-uat.yaml            # UAT 配置
│       └── application-prod.yaml           # 生产配置
└── test/
    ├── java/com/bybit/utils/
    │   ├── http/
    │   │   ├── pub/                        # 公共接口测试
    │   │   └── priv/                       # 私有接口测试
    │   ├── integration/                    # 集成测试套件
    │   │   ├── BybitIntegrationTests.java
    │   │   └── BybitWssMonitorTests.java
    │   ├── todo/
    │   └── wss/
    └── resources/
        ├── application.yaml                # 测试默认 profile
        └── junit-platform.properties       # JUnit 并发配置
```

---

## 环境配置

项目主要支持两个 Spring Profile：

| Profile | HTTP 端点 | WebSocket 端点 |
|---------|-----------|---------------|
| `uat`（默认） | `https://api-testnet.bybit.com` | `wss://stream-testnet.bybit.com` |
| `prod` | `https://api.bybit.com` | `wss://stream.bybit.com` |

测试默认激活 `uat`，配置在 [src/test/resources/application.yaml](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/src/test/resources/application.yaml)：

```yaml
spring:
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:uat}
```

如果你要切到生产环境，可以在运行前显式指定：

```bash
SPRING_PROFILES_ACTIVE=prod ./mvnw test
```

或者在 IDEA 的 Run Configuration 中加入：

```text
-Dspring.profiles.active=prod
```

---

## 密钥文件说明

### 目前的配置方式

当前项目**不再把明文 API Key / Secret 写入公开配置文件**，而是要求你在本地准备对应环境的密钥文件。

基础配置文件：

- [src/main/resources/application.yaml](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/src/main/resources/application.yaml)
- [src/main/resources/application-uat.yaml](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/src/main/resources/application-uat.yaml)
- [src/main/resources/application-prod.yaml](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/src/main/resources/application-prod.yaml)

本地私有密钥文件：

- `src/main/resources/application-secret-uat.yaml`
- `src/main/resources/application-secret-prod.yaml`

这两个文件已经被 [.gitignore](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/.gitignore) 忽略，不会提交到 Git。

### 为什么要这样做

这样可以同时满足两件事：

1. 保留 `uat / prod` 这套 Spring Profile 切换方式
2. 把敏感的 `API Key / Secret` 留在本地文件里，不进入仓库

### 你必须准备什么文件

如果你要跑 UAT 测试，请在本地创建：

```yaml
# src/main/resources/application-secret-uat.yaml
bybit:
  api:
    key: your_testnet_api_key
    secret: your_testnet_api_secret
```

如果你要跑生产环境，请在本地创建：

```yaml
# src/main/resources/application-secret-prod.yaml
bybit:
  api:
    key: your_prod_api_key
    secret: your_prod_api_secret
```

### 这些文件是如何被加载的

[src/main/resources/application-uat.yaml](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/src/main/resources/application-uat.yaml) 中会导入：

```yaml
spring:
  config:
    import:
      - optional:classpath:application-secret-uat.yaml
```

[src/main/resources/application-prod.yaml](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/src/main/resources/application-prod.yaml) 中会导入：

```yaml
spring:
  config:
    import:
      - optional:classpath:application-secret-prod.yaml
```

而 [src/main/resources/application.yaml](/Users/paul/Workspaces/IdeaWorkspace/bybit-java-demo/src/main/resources/application.yaml) 中保留的是空默认值：

```yaml
bybit:
  api:
    key: ""
    secret: ""
```

这意味着：

- 没有本地密钥文件时，Spring 仍然可以正常启动
- 但是一旦调用私有 HTTP 或私有 WebSocket，就会因为空密钥而失败

所以只要你要执行这些功能，就必须准备对应环境的本地密钥文件：

- `PositionLeverage`
- `PlaceOrder`
- `HttpEncryption`
- `WebSocketPrivateUtil`
- 以及依赖它们的私有接口测试 / 集成测试

---

## HTTP 接口示例

### 公共接口（无需签名）

#### 查询 K 线

```java
BybitMarketKlineRequest request = BybitMarketKlineRequest.builder()
        .category("linear")
        .symbol("BTCUSDT")
        .interval("5")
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
        .limit(10)
        .build();
marketInstrumentsInfo.getInstrumentsInfo(request);
```

### 私有接口（HmacSHA256 签名）

签名方式：

`HmacSHA256(timestamp + apiKey + recvWindow + requestBody)`

通过 Header 传递：

```text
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
        .price("1072112.40")
        .timeInForce("GTC")
        .orderLinkId("smp-test-" + UUID.randomUUID())
        .smpType("CancelTaker")
        .build();
placeOrder.placeOrder(request);
```

---

## WebSocket 接口示例

### 公有 WebSocket（行情推送）

当前公有 WebSocket 会从配置中读取一组 trade topics，例如：

```yaml
bybit:
  websocket:
    public-topic:
      trades: publicTrade.BTCUSDT,publicTrade.ETHUSDT,publicTrade.SOLUSDT,...
```

对应调用方式：

```java
webSocketPublicUtil.connect(publicTradeTopics);
```

### 私有 WebSocket（仓位 / 订单推送）

私有 WebSocket 当前主要订阅：

- `position.linear`
- `order.linear`

对应调用方式：

```java
webSocketPrivateUtil.connect("position.linear");
webSocketPrivateUtil.connect("order.linear");
```

注意：私有 WebSocket 同样依赖本地密钥文件。

---

## 支持的交易对

当前项目中预配置的 10 个 Linear Perp 交易对为：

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

### 单个接口测试

```bash
# 公共 HTTP
./mvnw test -Dtest=MarketKlineTests
./mvnw test -Dtest=MarketTickersTests
./mvnw test -Dtest=MarketInstrumentsInfoTests

# 私有 HTTP
./mvnw test -Dtest=PositionLeverageTests
./mvnw test -Dtest=PlaceOrderTests

# WebSocket
./mvnw test -Dtest=WebSocketPublicUtilTests
./mvnw test -Dtest=WebSocketPrivateUtilTests
```

### 全链路集成测试（顺序执行）

```bash
./mvnw test -Dtest=BybitIntegrationTests
```

### 集成测试业务背景

`BybitIntegrationTests` 当前围绕一组固定的 Linear Perp 交易对做联调验证，业务背景如下：

1. 选定 10 个 Linear Perp 交易对：
   `BTCUSDT`、`ETHUSDT`、`SOLUSDT`、`XAUUSDT`、`XAGUSDT`、`MNTUSDT`、`XRPUSDT`、`BNBUSDT`、`BTCUSDC`、`ETHUSDC`
2. 确认账户使用 `cross margin`[ok]
3. 将上述交易对的多空杠杆统一设置为 `1`[ok]
4. 从 10 个交易对中随机选取一个，分别请求：[ok]
   `market/kline` 3-5 次、`tickers` 3-5 次、`instrument info` 1 次
5. 订阅公有 `v5/trade` WebSocket[ok]
6. 订阅私有 `v5/private` 的 `order` 与 `position`[ok]
7. 在 10 个交易对中任选一个交易对，下 1 笔约 `20 USDT` 的订单[ok]
8. 等待 `order channel` 推送返回[ok]
9. 再请求 1 次 `v5/position/list`[ok]

这套流程更接近真实联调场景：先准备交易参数和杠杆，再混合验证行情查询、实时推送和实际下单后的持仓变化。

> 当前代码中的 `BybitIntegrationTests` 已覆盖其中的大部分主流程，主要用于联调和观察；如果后续继续扩展，也建议仍然以这套业务背景为基准。

当前执行顺序：

| 顺序 | 内容 | 类型 |
|------|------|------|
| @Order(1) | 批量将 10 个交易对杠杆设为 1x | 私有 HTTP |
| @Order(2) | 公有 WS 订阅，观察 8 秒后关闭 | 公有 WS |
| @Order(3) | 私有 WS 订阅 position + order，观察 8 秒 | 私有 WS |
| @Order(4) | 随机交易对查询 K 线 3-5 次 | 公有 HTTP |
| @Order(5) | 随机交易对查询 Tickers 3-5 次 | 公有 HTTP |
| @Order(6) | 随机交易对查询 Instruments Info 1 次 | 公有 HTTP |
| @Order(7) | 提交 1 笔 Linear Perp 限价单 | 私有 HTTP |

### WebSocket 持续监控（手动运行，永久阻塞）

```bash
./mvnw test -Dtest=BybitWssMonitorTests
```

或者分别运行：

```bash
./mvnw test -Dtest=WebSocketPublicUtilTests
./mvnw test -Dtest=WebSocketPrivateUtilTests
```

> ⚠️ 监控类测试会长期阻塞，需手动停止（Ctrl+C 或 IDEA 停止按钮）。

---

## 注意事项

- 私有 HTTP / 私有 WebSocket 在运行前必须准备本地密钥文件，否则会因为空密钥报错。
- 测试默认跑在 `uat`，更适合本地联调；切到 `prod` 前请再次确认当前密钥和参数。
- 目前很多测试更偏“联调示例”而不是严格自动化回归测试，执行前请确认是否会真实修改账户状态。
