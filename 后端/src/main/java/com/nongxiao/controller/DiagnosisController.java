package com.nongxiao.controller;

import com.nongxiao.common.Result;
import com.nongxiao.dto.DiagnosisResult;
import com.nongxiao.service.DiagnosisService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * 病虫害诊断控制器
 */
@Api(tags = "AI病虫害诊断")
@RestController
@RequestMapping("/api/diagnosis")
@RequiredArgsConstructor
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    @ApiOperation("上传图片进行诊断")
    @PostMapping("/upload")
    public Result<DiagnosisResult> diagnoseByFile(
            @ApiParam("病虫害图片") @RequestParam("file") MultipartFile file,
            @ApiParam("作物类型") @RequestParam(required = false, defaultValue = "未知") String cropType,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        DiagnosisResult result = diagnosisService.diagnoseByFile(file, cropType, userId);
        return Result.success(result);
    }

    @ApiOperation("通过图片URL诊断")
    @PostMapping("/byUrl")
    public Result<DiagnosisResult> diagnoseByUrl(
            @RequestParam String imageUrl,
            @RequestParam(required = false, defaultValue = "未知") String cropType,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        DiagnosisResult result = diagnosisService.diagnoseByUrl(imageUrl, cropType, userId);
        return Result.success(result);
    }

    @ApiOperation("提交识别反馈")
    @PostMapping("/feedback")
    public Result<?> submitFeedback(@RequestParam Long recordId,
                                     @RequestParam Integer feedback) {
        diagnosisService.submitFeedback(recordId, feedback);
        return Result.success();
    }
}
