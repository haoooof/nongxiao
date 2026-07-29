package com.nongxiao.service;

import com.nongxiao.dto.DiagnosisResult;
import org.springframework.web.multipart.MultipartFile;

/**
 * 病虫害诊断服务接口
 */
public interface DiagnosisService {

    /**
     * 通过图片URL进行诊断
     */
    DiagnosisResult diagnoseByUrl(String imageUrl, String cropType, Long userId);

    /**
     * 通过上传文件进行诊断
     */
    DiagnosisResult diagnoseByFile(MultipartFile file, String cropType, Long userId);

    /**
     * 通过Base64进行诊断
     */
    DiagnosisResult diagnoseByBase64(String imageBase64, String cropType, Long userId);

    /**
     * 提交用户反馈
     */
    void submitFeedback(Long recordId, Integer feedback);
}
