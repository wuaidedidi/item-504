package com.floorplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.floorplan.entity.Person;
import org.apache.ibatis.annotations.Mapper;

/**
 * 人员Mapper接口
 */
@Mapper
public interface PersonMapper extends BaseMapper<Person> {
}

