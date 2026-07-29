package com.nongxiao.controller;

import com.nongxiao.common.Result;
import com.nongxiao.service.StatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 数据统计控制器
 */
@Api(tags = "数据统计大屏")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @ApiOperation("首页概览数据")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(statisticsService.getOverview());
    }

    @ApiOperation("数据大屏")
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(statisticsService.getDashboard());
    }

    @ApiOperation("病虫害趋势")
    @GetMapping("/trend")
    public Result<Map<String, Object>> trend(@RequestParam(required = false) String startDate,
                                              @RequestParam(required = false) String endDate) {
        return Result.success(statisticsService.getDiseaseTrend(startDate, endDate));
    }

    @ApiOperation("地域分布")
    @GetMapping("/region")
    public Result<Map<String, Object>> region() {
        return Result.success(statisticsService.getRegionDistribution());
    }
}
