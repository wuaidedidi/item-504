package com.floorplan.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.floorplan.entity.Floor;
import com.floorplan.mapper.FloorMapper;
import com.floorplan.service.FloorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 楼层服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FloorServiceImpl extends ServiceImpl<FloorMapper, Floor> implements FloorService {

    @Override
    public List<Floor> getByBuildingId(Long buildingId) {
        log.debug("查询楼栋 {} 的所有楼层", buildingId);
        return lambdaQuery()
                .eq(Floor::getBuildingId, buildingId)
                .orderByAsc(Floor::getFloorNumber)
                .list();
    }
}

