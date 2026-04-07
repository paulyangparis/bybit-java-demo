package com.bybit.utils.http.pub;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.bybit.utils.request.BybitMarketInstrumentsInfoRequest;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * a sample for how to query market instruments info for contract v5 - Linear perp
 */
@Slf4j
@Component
public class MarketInstrumentsInfo {

    @Value("${bybit.http.base-url}")
    private String baseUrl;

    public void getInstrumentsInfo(BybitMarketInstrumentsInfoRequest request) {
        OkHttpClient client = new OkHttpClient().newBuilder().build();
        StringBuilder queryString = genQueryStr(JSON.parseObject(JSON.toJSONString(request)));
        String url = baseUrl + "/v5/market/instruments-info?" + queryString;
        log.info("Request url: {}", url);
        Request httpRequest = new Request.Builder()
                .url(url)
                .get()
                .build();
        Call call = client.newCall(httpRequest);
        try {
            Response response = call.execute();
            assert response.body() != null;
            log.info("Response body:\n{}", prettyJson(response.body().string()));
        } catch (IOException e) {
            log.error("Failed to query market instruments info", e);
        }
    }

    private static StringBuilder genQueryStr(Map<String, Object> map) {
        Set<String> keySet = map.keySet();
        Iterator<String> iter = keySet.iterator();
        StringBuilder sb = new StringBuilder();
        while (iter.hasNext()) {
            String key = iter.next();
            Object value = map.get(key);
            if (value == null) {
                continue;
            }
            sb.append(key)
                    .append("=")
                    .append(value)
                    .append("&");
        }
        if (!sb.isEmpty()) {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb;
    }

    private static String prettyJson(String json) {
        try {
            return JSONUtil.toJsonPrettyStr(JSONUtil.parse(json));
        } catch (Exception e) {
            return json;
        }
    }
}
