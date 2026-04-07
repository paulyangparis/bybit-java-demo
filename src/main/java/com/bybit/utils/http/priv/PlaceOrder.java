package com.bybit.utils.http.priv;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.bybit.utils.request.BybitPlaceOrderRequest;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;

/**
 * a sample for how to place an order for contract v5 - Linear perp
 */
@Slf4j
@Component
public class PlaceOrder {

    @Value("${bybit.http.base-url}")
    private String baseUrl;

    @Value("${bybit.api.key}")
    private String apiKey;

    @Value("${bybit.api.secret}")
    private String apiSecret;

    @Value("${bybit.http.recv-window}")
    private String recvWindow;

    public void placeOrder(BybitPlaceOrderRequest request) throws NoSuchAlgorithmException, InvalidKeyException {
        String timestamp = Long.toString(ZonedDateTime.now().toInstant().toEpochMilli());
        String requestBody = JSON.toJSONString(request);
        String signature = genPostSign(requestBody, timestamp);

        OkHttpClient client = new OkHttpClient().newBuilder().build();
        MediaType mediaType = MediaType.parse("application/json");
        Request requestSend = new Request.Builder()
                .url(baseUrl + "/v5/order/create")
                .post(RequestBody.create(mediaType, requestBody))
                .addHeader("X-BAPI-API-KEY", apiKey)
                .addHeader("X-BAPI-SIGN", signature)
                .addHeader("X-BAPI-SIGN-TYPE", "2")
                .addHeader("X-BAPI-TIMESTAMP", timestamp)
                .addHeader("X-BAPI-RECV-WINDOW", recvWindow)
                .addHeader("Content-Type", "application/json")
                .build();
        Call call = client.newCall(requestSend);
        try {
            Response response = call.execute();
            assert response.body() != null;
            log.info("Response body:\n{}", prettyJson(response.body().string()));
        } catch (IOException e) {
            log.error("Failed to place order", e);
        }
    }

    private String genPostSign(String requestBody, String timestamp) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(apiSecret.getBytes(), "HmacSHA256");
        sha256Hmac.init(secretKey);

        String payload = timestamp + apiKey + recvWindow + requestBody;
        return bytesToHex(sha256Hmac.doFinal(payload.getBytes()));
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
