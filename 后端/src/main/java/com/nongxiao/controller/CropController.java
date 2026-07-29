package com.nongxiao.controller;

import com.nongxiao.common.Result;
import com.nongxiao.entity.Crop;
import com.nongxiao.mapper.CropMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 农作物控制器
 */
@Api(tags = "农作物管理")
@RestController
@RequestMapping("/api/crop")
@RequiredArgsConstructor
public class CropController {

    private final CropMapper cropMapper;

    @ApiOperation("获取所有作物")
    @GetMapping("/list")
    public Result<List<Crop>> list() {
        return Result.success(cropMapper.selectList(null));
    }

    @ApiOperation("按分类获取作物")
    @GetMapping("/category/{category}")
    public Result<List<Crop>> byCategory(@PathVariable String category) {
        return Result.success(cropMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Crop>()
                        .eq(Crop::getCategory, category)
                        .orderByAsc(Crop::getSortOrder)));
    }
}
