package com.bybit.utils.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit K 线查询请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitMarketKlineRequest {

    @Schema(description = "交易对，例如 BTCUSDT")
    private String symbol;

    @Schema(description = "K 线周期，例如 1、5、15、60")
    private String interval;

    @Schema(description = "返回条数")
    private Integer limit;

    @Schema(description = "产品类型，例如 linear")
    private String category;
}
