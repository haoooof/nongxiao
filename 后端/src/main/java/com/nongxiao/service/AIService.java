package com.nongxiao.service;

import java.util.Map;

/**
 * AI 知识问答服务接口
 */
public interface AIService {

    /**
     * RAG 增强农业知识问答
     */
    Map<String, Object> ragQA(String question, Long userId);

    /**
     * 获取知识问答历史
     */
    Object getQAHistory(Long userId, int pageNum, int pageSize);
}
