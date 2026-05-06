package com.floorplan.controller;

import com.floorplan.common.Result;
import com.floorplan.entity.Person;
import com.floorplan.service.PersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 人员控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    /**
     * 获取所有人员列表
     */
    @GetMapping
    public Result<List<Person>> list(@RequestParam(required = false) Long roomId) {
        log.info("获取人员列表, roomId: {}", roomId);
        List<Person> persons;
        if (roomId != null) {
            persons = personService.getByRoomId(roomId);
        } else {
            persons = personService.list();
        }
        return Result.success(persons);
    }

    /**
     * 根据ID获取人员详情
     */
    @GetMapping("/{id}")
    public Result<Person> getById(@PathVariable Long id) {
        log.info("获取人员详情, id: {}", id);
        Person person = personService.getById(id);
        if (person == null) {
            return Result.notFound("人员不存在");
        }
        return Result.success(person);
    }
}
