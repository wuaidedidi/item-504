package com.floorplan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.floorplan.entity.Person;

import java.util.List;

/**
 * 人员服务接口
 */
public interface PersonService extends IService<Person> {

    /**
     * 根据房间ID查询所有人员
     */
    List<Person> getByRoomId(Long roomId);
}
