package com.bybit.utils.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Bybit 设置保证金模式请求参数")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BybitSetMarginModeRequest {

    @Schema(description = "保证金模式，例如 REGULAR_MARGIN")
    private String setMarginMode;
}
