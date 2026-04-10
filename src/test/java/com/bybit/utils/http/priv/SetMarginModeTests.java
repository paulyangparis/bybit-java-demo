package com.bybit.utils.http.priv;

import com.bybit.utils.request.BybitSetMarginModeRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用于手工验证 Bybit 设置保证金模式 HTTP 接口是否可用的集成测试。
 */
@DisplayName("Bybit 设置保证金模式 HTTP 测试")
@Tag("http")
@Tag("private")
@SpringBootTest
class SetMarginModeTests {

    private final SetMarginMode setMarginMode;

    @Autowired
    SetMarginModeTests(SetMarginMode setMarginMode) {
        this.setMarginMode = setMarginMode;
    }

    @Test
    @DisplayName("设置账户保证金模式")
    void shouldSetMarginMode() throws Exception {
        // 该测试会直接调用 Bybit UAT HTTP 接口修改保证金模式，请确认当前账号和参数符合预期。
        BybitSetMarginModeRequest request = BybitSetMarginModeRequest.builder()
                .setMarginMode("REGULAR_MARGIN")
                .build();
        setMarginMode.setMarginMode(request);
    }
}
