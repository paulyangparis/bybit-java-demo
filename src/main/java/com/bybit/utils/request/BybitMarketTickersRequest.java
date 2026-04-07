package com.bybit.utils.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit Tickers 查询请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitMarketTickersRequest {

    @Schema(description = "产品类型，例如 linear")
    private String category;

    @Schema(description = "基础币种，例如 BTC")
    private String baseCoin;
}
