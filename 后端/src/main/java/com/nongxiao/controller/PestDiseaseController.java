package com.nongxiao.controller;

import com.nongxiao.common.Result;
import com.nongxiao.entity.PestDisease;
import com.nongxiao.service.PestDiseaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 病虫害百科控制器
 */
@Api(tags = "病虫害百科")
@RestController
@RequestMapping("/api/pest")
@RequiredArgsConstructor
public class PestDiseaseController {

    private final PestDiseaseService pestDiseaseService;

    @ApiOperation("按作物查看病虫害")
    @GetMapping("/crop/{cropId}")
    public Result<List<PestDisease>> getByCrop(@PathVariable Long cropId) {
        return Result.success(pestDiseaseService.getByCropId(cropId));
    }

    @ApiOperation("搜索病虫害")
    @GetMapping("/search")
    public Result<List<PestDisease>> search(@RequestParam String keyword) {
        return Result.success(pestDiseaseService.search(keyword));
    }

    @ApiOperation("病虫害详情")
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(pestDiseaseService.getDetail(id));
    }

    @ApiOperation("热门病虫害")
    @GetMapping("/hot")
    public Result<List<PestDisease>> hot(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(pestDiseaseService.getHotList(limit));
    }
}
