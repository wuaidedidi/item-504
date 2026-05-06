package com.floorplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.floorplan.entity.Room;
import org.apache.ibatis.annotations.Mapper;

/**
 * 房间Mapper接口
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {
    // 使用 MyBatis-Plus 的 BaseMapper 方法
    // 自定义查询在 Service 层使用 QueryWrapper 实现
}

