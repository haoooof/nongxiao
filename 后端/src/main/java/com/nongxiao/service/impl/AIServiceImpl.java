package com.nongxiao.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.nongxiao.service.AIService;
import com.nongxiao.utils.AIServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final AIServiceClient aiClient;

    @Override
    public Map<String, Object> ragQA(String question, Long userId) {
        JSONObject aiResult = aiClient.ragQA(question, userId);

        Map<String, Object> result = new HashMap<>();
        if (aiResult == null || aiResult.getInteger("code") != 200) {
            result.put("answer", "抱歉，AI助手暂时无法回答您的问题，请稍后重试或联系在线农技专家。");
            result.put("sources", new ArrayList<>());
            return result;
        }

        JSONObject data = aiResult.getJSONObject("data");
        result.put("answer", data.getString("answer"));
        result.put("sources", data.get("sources"));
        result.put("relatedDiseases", data.get("relatedDiseases"));
        return result;
    }

    @Override
    public Object getQAHistory(Long userId, int pageNum, int pageSize) {
        // TODO: 从Redis或数据库获取对话历史
        return new ArrayList<>();
    }
}
