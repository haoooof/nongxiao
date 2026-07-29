package com.nongxiao.service;

import java.util.Map;

/**
 * 数据统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取首页概览数据
     */
    Map<String, Object> getOverview();

    /**
     * 获取数据大屏数据
     */
    Map<String, Object> getDashboard();

    /**
     * 获取病虫害趋势数据
     */
    Map<String, Object> getDiseaseTrend(String startDate, String endDate);

    /**
     * 获取地域分布数据
     */
    Map<String, Object> getRegionDistribution();
}
