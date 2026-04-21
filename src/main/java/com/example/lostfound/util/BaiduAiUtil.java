package com.example.lostfound.util;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class BaiduAiUtil {

    @Value("${baidu.ai.api-key}")
    private String API_KEY;

    @Value("${baidu.ai.secret-key}")
    private String SECRET_KEY;

    // 通用物体识别 v2 接口地址
    private static final String RECOGNIZE_URL = "https://aip.baidubce.com/rest/2.0/image-classify/v2/advanced_general";
    // 获取 Token 地址
    private static final String AUTH_URL = "https://aip.baidubce.com/oauth/2.0/token";

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    /**
     * 核心识别方法
     */
    public String recognizeObject(byte[] imageBytes) {
        try {
            // 1. 获取 Access Token
            String accessToken = getAccessToken();
            if (accessToken == null) return null;

            // 2. 构建请求体 (Form 表单形式: image=xxx)
            // 百度 v2 接口通常接受 base64 编码后的字符串，或者 raw binary
            // 这里我们使用 OkHttp 的 RequestBody.create 发送 raw binary 数据
            // 注意：根据百度文档，v2 接口通常接受 image 参数为 base64 字符串
            // 为了稳妥，我们这里把图片转成 Base64 发送（这是最通用的方式）
            String imgBase64 = java.util.Base64.getEncoder().encodeToString(imageBytes);

            RequestBody body = new FormBody.Builder()
                    .add("image", imgBase64)
                    .add("baike_num", "1") // 返回百科信息
                    .build();

            // 3. 发送请求
            Request request = new Request.Builder()
                    .url(RECOGNIZE_URL + "?access_token=" + accessToken)
                    .post(body)
                    .addHeader("Content-Type", "application/x-www-form-urlencoded")
                    .build();

            Response response = client.newCall(request).execute();

            if (!response.isSuccessful()) {
                System.out.println("百度AI请求失败: " + response.code());
                return null;
            }

            // 4. 解析结果
            String jsonStr = response.body().string();
            JSONObject json = new JSONObject(jsonStr);

            // 检查错误码
            if (json.has("error_code")) {
                System.out.println("百度AI错误: " + json.getInt("error_code") + " - " + json.getString("error_msg"));
                return null;
            }

            // 提取关键词
            if (json.has("result")) {
                JSONArray resultArray = json.getJSONArray("result");
                StringBuilder keywords = new StringBuilder();
                // 取前3个结果
                for (int i = 0; i < resultArray.length() && i < 3; i++) {
                    JSONObject item = resultArray.getJSONObject(i);
                    if (item.has("keyword")) {
                        keywords.append(item.getString("keyword"));
                        if (i < 2) keywords.append(",");
                    }
                }
                return keywords.toString();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取 Access Token (参考百度官方示例)
     */
    private String getAccessToken() throws IOException {
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType,
                "grant_type=client_credentials&client_id=" + API_KEY + "&client_secret=" + SECRET_KEY);

        Request request = new Request.Builder()
                .url(AUTH_URL)
                .post(body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.body() != null) {
                String json = response.body().string();
                return new JSONObject(json).getString("access_token");
            }
        }
        return null;
    }
}