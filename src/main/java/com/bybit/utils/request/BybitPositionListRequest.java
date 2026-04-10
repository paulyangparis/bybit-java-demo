package com.bybit.utils.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit 查询仓位列表请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitPositionListRequest {

    @Schema(description = "产品类型，例如 linear")
    private String category;

    @Schema(description = "交易对，例如 BTCUSDT")
    private String symbol;
}
