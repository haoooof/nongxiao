package com.nongxiao.service.impl;

import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nongxiao.dto.DiagnosisResult;
import com.nongxiao.entity.ControlMethod;
import com.nongxiao.entity.DiagnosisRecord;
import com.nongxiao.entity.PestDisease;
import com.nongxiao.mapper.ControlMethodMapper;
import com.nongxiao.mapper.DiagnosisRecordMapper;
import com.nongxiao.mapper.PestDiseaseMapper;
import com.nongxiao.service.DiagnosisService;
import com.nongxiao.utils.AIServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiagnosisServiceImpl implements DiagnosisService {

    private final AIServiceClient aiClient;
    private final DiagnosisRecordMapper recordMapper;
    private final PestDiseaseMapper diseaseMapper;
    private final ControlMethodMapper methodMapper;

    @Override
    public DiagnosisResult diagnoseByUrl(String imageUrl, String cropType, Long userId) {
        return executeDiagnosis(imageUrl, cropType, userId);
    }

    @Override
    public DiagnosisResult diagnoseByFile(MultipartFile file, String cropType, Long userId) {
        try {
            // 读取文件转为Base64，直接传给AI服务（无需OSS）
            byte[] bytes = file.getBytes();
            String base64 = Base64.encode(bytes);
            return executeDiagnosis(base64, cropType, userId);
        } catch (IOException e) {
            log.error("读取上传文件失败", e);
            DiagnosisResult fallback = new DiagnosisResult();
            fallback.setDiseaseName("图片读取失败");
            fallback.setConfidence(0.0);
            fallback.setSuggestion("请重新上传清晰的图片");
            fallback.setCostTime(0L);
            return fallback;
        }
    }

    @Override
    public DiagnosisResult diagnoseByBase64(String imageBase64, String cropType, Long userId) {
        return executeDiagnosis(imageBase64, cropType, userId);
    }

    /**
     * 核心诊断逻辑
     */
    private DiagnosisResult executeDiagnosis(String image, String cropType, Long userId) {
        long startTime = System.currentTimeMillis();

        // 调用 Python AI 识别服务
        JSONObject aiResult = aiClient.recognizeDisease(image, cropType);

        if (aiResult == null || aiResult.getInteger("code") == null || aiResult.getInteger("code") != 200) {
            log.warn("AI识别返回异常: {}", aiResult);
            // 使用模拟结果
            return mockDiagnosis(image, cropType, userId, startTime);
        }

        JSONObject data = aiResult.getJSONObject("data");
        if (data == null) {
            return mockDiagnosis(image, cropType, userId, startTime);
        }

        String diseaseName = data.getString("diseaseName");
        Double confidence = data.getDouble("confidence");
        Integer severity = data.getInteger("severity");

        // 查询数据库中的病虫害信息（处理重复数据）
        List<PestDisease> diseases = diseaseMapper.selectList(
                new LambdaQueryWrapper<PestDisease>()
                        .eq(PestDisease::getName, diseaseName)
                        .last("LIMIT 1"));
        PestDisease disease = diseases.isEmpty() ? null : diseases.get(0);

        List<ControlMethod> methods = null;
        Long diseaseId = null;
        if (disease != null) {
            diseaseId = disease.getId();
            methods = methodMapper.selectList(
                    new LambdaQueryWrapper<ControlMethod>()
                            .eq(ControlMethod::getPestDiseaseId, disease.getId())
                            .orderByAsc(ControlMethod::getSortOrder));
            disease.setSearchCount(disease.getSearchCount() != null ? disease.getSearchCount() + 1 : 1);
            diseaseMapper.updateById(disease);
        }

        // 保存诊断记录
        saveRecord(userId, image, cropType, diseaseName, diseaseId, confidence, severity,
                data.getString("suggestion"), System.currentTimeMillis() - startTime);

        // 构建返回结果
        DiagnosisResult result = new DiagnosisResult();
        result.setDiseaseName(diseaseName);
        result.setDiseaseId(diseaseId);
        result.setConfidence(confidence);
        result.setSeverity(severity);
        result.setSeverityDesc(getSeverityDesc(severity));
        result.setSymptomMatch(data.getString("symptomMatch"));
        result.setSuggestion(data.getString("suggestion"));
        result.setControlMethods(methods);
        result.setCostTime(System.currentTimeMillis() - startTime);
        result.setIsMock(data.getBoolean("isMock"));
        return result;
    }

    /**
     * AI服务不可用时的模拟诊断
     */
    private DiagnosisResult mockDiagnosis(String image, String cropType, Long userId, long startTime) {
        // 根据作物类型给出建议
        String diseaseName = "疑似病害";
        String suggestion = "请确保图片清晰，病害部位在画面中央。建议联系在线专家获取准确诊断。";

        if ("水稻".equals(cropType)) {
            diseaseName = "稻瘟病（模拟）";
            suggestion = "【模拟诊断】根据图像特征，疑似稻瘟病。建议：1. 立即喷施75%三环唑WP 25-30g/亩；2. 7-10天后重复喷施；3. 注意田间水肥管理。⚠️ 此为离线模拟结果，请连接AI服务获取准确诊断。";
        } else if ("番茄".equals(cropType)) {
            diseaseName = "番茄晚疫病（模拟）";
            suggestion = "【模拟诊断】根据图像特征，疑似番茄晚疫病。建议：1. 喷施霜脲·锰锌或嘧菌酯；2. 加强通风降湿；3. 清除病叶病果。⚠️ 此为离线模拟结果，请连接AI服务获取准确诊断。";
        }

        saveRecord(userId, image, cropType, diseaseName, null, 0.72, 2, suggestion, System.currentTimeMillis() - startTime);

        DiagnosisResult result = new DiagnosisResult();
        result.setDiseaseName(diseaseName);
        result.setConfidence(0.72);
        result.setSeverity(2);
        result.setSeverityDesc("中度（模拟）");
        result.setSymptomMatch("模拟分析结果");
        result.setSuggestion(suggestion);
        result.setCostTime(System.currentTimeMillis() - startTime);
        return result;
    }

    private void saveRecord(Long userId, String image, String cropType, String diseaseName,
                            Long diseaseId, Double confidence, Integer severity,
                            String suggestion, long costTime) {
        DiagnosisRecord record = new DiagnosisRecord();
        record.setUserId(userId);
        record.setImageUrl(image.length() > 500 ? image.substring(0, 100) + "..." : image);
        record.setCropType(cropType);
        record.setDiseaseName(diseaseName);
        record.setDiseaseId(diseaseId);
        record.setConfidence(confidence);
        record.setSeverity(severity);
        record.setSuggestion(suggestion);
        record.setCostTime(costTime);
        record.setFeedback(0);
        try {
            recordMapper.insert(record);
        } catch (Exception e) {
            log.warn("保存诊断记录失败: {}", e.getMessage());
        }
    }

    @Override
    public void submitFeedback(Long recordId, Integer feedback) {
        DiagnosisRecord record = recordMapper.selectById(recordId);
        if (record != null) {
            record.setFeedback(feedback);
            recordMapper.updateById(record);
        }
    }

    private String getSeverityDesc(Integer severity) {
        if (severity == null) return "未知";
        switch (severity) {
            case 1: return "轻度";
            case 2: return "中度";
            case 3: return "重度";
            default: return "未知";
        }
    }
}
