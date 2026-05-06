package com.floorplan.controller;

import com.floorplan.common.Result;
import com.floorplan.entity.Room;
import com.floorplan.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 房间控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    /**
     * 获取所有房间列表
     */
    @GetMapping
    public Result<List<Room>> list(@RequestParam(required = false) Long floorId) {
        log.info("获取房间列表, floorId: {}", floorId);
        List<Room> rooms;
        if (floorId != null) {
            rooms = roomService.getByFloorId(floorId);
        } else {
            rooms = roomService.list();
        }
        return Result.success(rooms);
    }

    /**
     * 根据ID获取房间详情
     */
    @GetMapping("/{id}")
    public Result<Room> getById(@PathVariable Long id) {
        log.info("获取房间详情, id: {}", id);
        Room room = roomService.getById(id);
        if (room == null) {
            return Result.notFound("房间不存在");
        }
        return Result.success(room);
    }
}
