package com.floorplan.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.floorplan.entity.Room;
import com.floorplan.mapper.RoomMapper;
import com.floorplan.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 房间服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

    @Override
    public List<Room> getByFloorId(Long floorId) {
        log.debug("查询楼层 {} 的所有房间", floorId);
        // 使用 MyBatis-Plus 的 lambdaQuery，确保字段正确映射
        return lambdaQuery()
                .eq(Room::getFloorId, floorId)
                .orderByAsc(Room::getRoomNumber)
                .list();
    }
}

