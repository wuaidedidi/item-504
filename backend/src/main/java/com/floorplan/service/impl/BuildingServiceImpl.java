package com.floorplan.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.floorplan.entity.Building;
import com.floorplan.mapper.BuildingMapper;
import com.floorplan.service.BuildingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 楼栋服务实现类
 */
@Slf4j
@Service
public class BuildingServiceImpl extends ServiceImpl<BuildingMapper, Building> implements BuildingService {
}
