package com.floorplan;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 平面图展示系统 - 主启动类
 */
@SpringBootApplication
@MapperScan("com.floorplan.mapper")
public class FloorPlanApplication {

    public static void main(String[] args) {
        SpringApplication.run(FloorPlanApplication.class, args);
    }
}
