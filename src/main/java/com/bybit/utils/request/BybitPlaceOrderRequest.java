package com.bybit.utils.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit 下单请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitPlaceOrderRequest {

    @Schema(description = "产品类型，例如 linear")
    private String category;

    @Schema(description = "交易对，例如 BTCUSDT")
    private String symbol;

    @Schema(description = "买卖方向，例如 Buy 或 Sell")
    private String side;

    @Schema(description = "订单类型，例如 Limit 或 Market")
    private String orderType;

    @Schema(description = "下单数量")
    private String qty;

    @Schema(description = "下单价格，Market 单可不传")
    private String price;

    @Schema(description = "有效方式，例如 GTC、IOC、FOK")
    private String timeInForce;

    @Schema(description = "自定义订单 ID，用于幂等去重")
    private String orderLinkId;

    @Schema(description = "SMP 执行类型，例如 CancelTaker、CancelMaker")
    private String smpType;
}
