package com.floorplan.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.floorplan.entity.Person;
import com.floorplan.mapper.PersonMapper;
import com.floorplan.service.PersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 人员服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonServiceImpl extends ServiceImpl<PersonMapper, Person> implements PersonService {

    @Override
    public List<Person> getByRoomId(Long roomId) {
        log.debug("查询房间 {} 的所有人员", roomId);
        return lambdaQuery()
                .eq(Person::getRoomId, roomId)
                .orderByAsc(Person::getName)
                .list();
    }
}

