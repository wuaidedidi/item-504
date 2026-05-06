package com.floorplan.controller;

import com.floorplan.common.Result;
import com.floorplan.entity.Building;
import com.floorplan.service.BuildingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 楼栋控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/buildings")
@RequiredArgsConstructor
public class BuildingController {

    private final BuildingService buildingService;

    /**
     * 获取所有楼栋列表
     */
    @GetMapping
    public Result<List<Building>> list() {
        log.info("获取所有楼栋列表");
        List<Building> buildings = buildingService.list();
        return Result.success(buildings);
    }

    /**
     * 根据ID获取楼栋详情
     */
    @GetMapping("/{id}")
    public Result<Building> getById(@PathVariable Long id) {
        log.info("获取楼栋详情, id: {}", id);
        Building building = buildingService.getById(id);
        if (building == null) {
            return Result.notFound("楼栋不存在");
        }
        return Result.success(building);
    }
}
