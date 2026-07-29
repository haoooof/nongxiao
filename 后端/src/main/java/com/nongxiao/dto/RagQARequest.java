package com.nongxiao.dto;

import lombok.Data;

/**
 * RAG 知识问答请求
 */
@Data
public class RagQARequest {
    /** 用户问题 */
    private String question;
    /** 用户ID */
    private Long userId;
}
