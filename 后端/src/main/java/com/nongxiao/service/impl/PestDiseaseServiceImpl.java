package com.nongxiao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nongxiao.entity.ControlMethod;
import com.nongxiao.entity.PestDisease;
import com.nongxiao.mapper.ControlMethodMapper;
import com.nongxiao.mapper.PestDiseaseMapper;
import com.nongxiao.service.PestDiseaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PestDiseaseServiceImpl extends ServiceImpl<PestDiseaseMapper, PestDisease> implements PestDiseaseService {

    private final ControlMethodMapper methodMapper;

    @Override
    public List<PestDisease> getByCropId(Long cropId) {
        return list(new LambdaQueryWrapper<PestDisease>()
                .eq(PestDisease::getCropId, cropId)
                .orderByDesc(PestDisease::getSearchCount));
    }

    @Override
    public List<PestDisease> search(String keyword) {
        return list(new LambdaQueryWrapper<PestDisease>()
                .like(PestDisease::getName, keyword)
                .or().like(PestDisease::getSymptoms, keyword)
                .or().like(PestDisease::getAlias, keyword)
                .orderByDesc(PestDisease::getSearchCount));
    }

    @Override
    public Map<String, Object> getDetail(Long id) {
        PestDisease disease = getById(id);
        if (disease == null) {
            return null;
        }

        // 获取防治方法
        List<ControlMethod> methods = methodMapper.selectList(
                new LambdaQueryWrapper<ControlMethod>()
                        .eq(ControlMethod::getPestDiseaseId, id)
                        .orderByAsc(ControlMethod::getSortOrder));

        // 增加浏览计数
        disease.setViewCount(disease.getViewCount() != null ? disease.getViewCount() + 1 : 1);
        updateById(disease);

        Map<String, Object> result = new HashMap<>();
        result.put("disease", disease);
        result.put("controlMethods", methods);
        return result;
    }

    @Override
    public List<PestDisease> getHotList(int limit) {
        return list(new LambdaQueryWrapper<PestDisease>()
                .orderByDesc(PestDisease::getSearchCount)
                .last("LIMIT " + limit));
    }

    @Override
    public void incrementViewCount(Long id) {
        PestDisease disease = getById(id);
        if (disease != null) {
            disease.setViewCount(disease.getViewCount() != null ? disease.getViewCount() + 1 : 1);
            updateById(disease);
        }
    }
}
