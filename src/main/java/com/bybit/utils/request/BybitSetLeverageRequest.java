package com.bybit.utils.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit 设置杠杆请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitSetLeverageRequest {

    @Schema(description = "产品类型，例如 linear")
    private String category;

    @Schema(description = "交易对，例如 BTCUSDT")
    private String symbol;

    @Schema(description = "多头杠杆倍数")
    private String buyLeverage;

    @Schema(description = "空头杠杆倍数")
    private String sellLeverage;
}
