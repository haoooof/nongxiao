package com.nongxiao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nongxiao.entity.PestDisease;

import java.util.List;
import java.util.Map;

/**
 * 病虫害百科服务接口
 */
public interface PestDiseaseService extends IService<PestDisease> {

    /**
     * 按作物获取病虫害列表
     */
    List<PestDisease> getByCropId(Long cropId);

    /**
     * 搜索病虫害
     */
    List<PestDisease> search(String keyword);

    /**
     * 获取病虫害详情（含防治方法）
     */
    Map<String, Object> getDetail(Long id);

    /**
     * 获取热门病虫害
     */
    List<PestDisease> getHotList(int limit);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
}
