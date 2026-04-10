package com.bybit.utils.http.priv;

import com.bybit.utils.request.BybitPositionListRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 用于手工验证 Bybit 查询仓位列表 HTTP 接口是否可用的集成测试。
 */
@DisplayName("Bybit 查询仓位列表 HTTP 测试")
@Tag("http")
@Tag("private")
@SpringBootTest
class PositionListTests {

    private final PositionList positionList;

    @Autowired
    PositionListTests(PositionList positionList) {
        this.positionList = positionList;
    }

    @Test
    @DisplayName("查询仓位列表")
    void shouldQueryPositionList() throws Exception {
        BybitPositionListRequest request = BybitPositionListRequest.builder()
                .category("linear")
                .symbol("BTCUSDT")
                .build();
        positionList.getPositionList(request);
    }
}
