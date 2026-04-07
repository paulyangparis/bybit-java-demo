package com.bybit.utils.request.todo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit 查询未成交订单请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitOpenOrderRequest {

    @Schema(description = "产品类型，例如 linear")
    private String category;

    @Schema(description = "交易对，例如 BTCUSDT")
    private String symbol;

    @Schema(description = "结算币种，例如 USDT")
    private String settleCoin;
}
