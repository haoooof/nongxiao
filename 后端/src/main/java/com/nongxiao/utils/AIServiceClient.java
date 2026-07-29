package com.nongxiao.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.nongxiao.config.AIServiceConfig;
import com.nongxiao.dto.DiagnosisRequest;
import com.nongxiao.dto.RagQARequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 服务调用客户端（调用 Python 微服务）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AIServiceClient {

    private final AIServiceConfig aiConfig;

    /**
     * 调用病虫害识别接口
     */
    public JSONObject recognizeDisease(String imageBase64, String cropType) {
        String url = aiConfig.getUrl() + aiConfig.getRecognitionPath();
        Map<String, Object> params = new HashMap<>();
        params.put("imageBase64", imageBase64);
        params.put("cropType", cropType);

        try {
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSON.toJSONString(params))
                    .timeout(30000)
                    .execute();

            if (response.isOk()) {
                return JSON.parseObject(response.body());
            }
            log.error("AI识别服务调用失败: status={}", response.getStatus());
            return null;
        } catch (Exception e) {
            log.error("AI识别服务调用异常", e);
            return null;
        }
    }

    /**
     * 调用 RAG 知识问答接口
     */
    public JSONObject ragQA(String question, Long userId) {
        String url = aiConfig.getUrl() + aiConfig.getRagQaPath();
        Map<String, Object> params = new HashMap<>();
        params.put("question", question);
        params.put("userId", userId);

        try {
            HttpResponse response = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(JSON.toJSONString(params))
                    .timeout(60000)
                    .execute();

            if (response.isOk()) {
                return JSON.parseObject(response.body());
            }
            log.error("RAG问答服务调用失败: status={}", response.getStatus());
            return null;
        } catch (Exception e) {
            log.error("RAG问答服务调用异常", e);
            return null;
        }
    }
}
