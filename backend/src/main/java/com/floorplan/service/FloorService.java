package com.floorplan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.floorplan.entity.Floor;

import java.util.List;

/**
 * 楼层服务接口
 */
public interface FloorService extends IService<Floor> {

    /**
     * 根据楼栋ID查询所有楼层
     */
    List<Floor> getByBuildingId(Long buildingId);
}
