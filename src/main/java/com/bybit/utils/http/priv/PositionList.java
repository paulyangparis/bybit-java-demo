package com.bybit.utils.http.priv;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bybit.utils.request.BybitPositionListRequest;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.util.Map;

/**
 * a sample for how to query position list for contract v5 - Linear perp
 */
@Slf4j
@Component
public class PositionList {

    @Value("${bybit.http.base-url}")
    private String baseUrl;

    @Value("${bybit.api.key}")
    private String apiKey;

    @Value("${bybit.api.secret}")
    private String apiSecret;

    @Value("${bybit.http.recv-window}")
    private String recvWindow;

    public void getPositionList(BybitPositionListRequest request) throws NoSuchAlgorithmException, InvalidKeyException {
        String timestamp = Long.toString(ZonedDateTime.now().toInstant().toEpochMilli());
        String queryString = genQueryStr(JSON.parseObject(JSON.toJSONString(request)));
        String signature = genGetSign(queryString, timestamp);
        String requestUrl = baseUrl + "/v5/position/list?" + queryString;

        OkHttpClient client = new OkHttpClient().newBuilder().build();
        Request httpRequest = new Request.Builder()
                .url(requestUrl)
                .get()
                .addHeader("X-BAPI-API-KEY", apiKey)
                .addHeader("X-BAPI-SIGN", signature)
                .addHeader("X-BAPI-SIGN-TYPE", "2")
                .addHeader("X-BAPI-TIMESTAMP", timestamp)
                .addHeader("X-BAPI-RECV-WINDOW", recvWindow)
                .build();
        Call call = client.newCall(httpRequest);
        try {
            log.info("Request url: {}", requestUrl);
            Response response = call.execute();
            assert response.body() != null;
            log.info("Response body:\n{}", prettyJson(response.body().string()));
        } catch (IOException e) {
            log.error("Failed to query position list", e);
        }
    }

    private String genGetSign(String queryString, String timestamp) throws NoSuchAlgorithmException, InvalidKeyException {
        String payload = timestamp + apiKey + recvWindow + queryString;
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(apiSecret.getBytes(), "HmacSHA256");
        sha256Hmac.init(secretKey);
        return bytesToHex(sha256Hmac.doFinal(payload.getBytes()));
    }

    private static String genQueryStr(JSONObject params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append("&");
            }
            sb.append(entry.getKey()).append("=").append(value);
        }
        return sb.toString();
    }

    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private static String prettyJson(String json) {
        try {
            return JSONUtil.toJsonPrettyStr(JSONUtil.parse(json));
        } catch (Exception e) {
            return json;
        }
    }
}
