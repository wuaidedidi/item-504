package com.floorplan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.floorplan.entity.Room;

import java.util.List;

/**
 * 房间服务接口
 */
public interface RoomService extends IService<Room> {

    /**
     * 根据楼层ID查询所有房间
     */
    List<Room> getByFloorId(Long floorId);
}
