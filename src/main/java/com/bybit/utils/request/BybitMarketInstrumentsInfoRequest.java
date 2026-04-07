package com.bybit.utils.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit Instruments Info可以交易产品信息 查询请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitMarketInstrumentsInfoRequest {

    @Schema(description = "产品类型，例如 linear")
    private String category;

    @Schema(description = "交易对，例如 BTCUSDT")
    private String symbol;

    @Schema(description = "返回条数")
    private Integer limit;
}
