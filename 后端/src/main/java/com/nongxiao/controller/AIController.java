package com.nongxiao.controller;

import com.nongxiao.common.Result;
import com.nongxiao.service.AIService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * AI 知识问答控制器
 */
@Api(tags = "AI农业知识问答")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @ApiOperation("RAG农业知识问答")
    @PostMapping("/qa")
    public Result<Map<String, Object>> ask(@RequestParam String question,
                                            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(aiService.ragQA(question, userId));
    }

    @ApiOperation("获取问答历史")
    @GetMapping("/qa/history")
    public Result<?> getHistory(HttpServletRequest request,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(aiService.getQAHistory(userId, pageNum, pageSize));
    }
}
