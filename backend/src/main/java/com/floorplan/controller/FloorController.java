package com.floorplan.controller;

import com.floorplan.common.Result;
import com.floorplan.entity.Floor;
import com.floorplan.service.FloorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 楼层控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/floors")
@RequiredArgsConstructor
public class FloorController {

    private final FloorService floorService;

    /**
     * 获取所有楼层列表
     */
    @GetMapping
    public Result<List<Floor>> list(@RequestParam(required = false) Long buildingId) {
        log.info("获取楼层列表, buildingId: {}", buildingId);
        List<Floor> floors;
        if (buildingId != null) {
            floors = floorService.getByBuildingId(buildingId);
        } else {
            floors = floorService.list();
        }
        return Result.success(floors);
    }

    /**
     * 根据ID获取楼层详情
     */
    @GetMapping("/{id}")
    public Result<Floor> getById(@PathVariable Long id) {
        log.info("获取楼层详情, id: {}", id);
        Floor floor = floorService.getById(id);
        if (floor == null) {
            return Result.notFound("楼层不存在");
        }
        return Result.success(floor);
    }
}
