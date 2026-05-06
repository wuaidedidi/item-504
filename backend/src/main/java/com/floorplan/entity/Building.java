package com.floorplan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 楼栋实体类
 */
@Data
@TableName("building")
public class Building {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 楼栋名称
     */
    private String name;

    /**
     * 楼栋描述
     */
    private String description;

    /**
     * 楼栋地址
     */
    private String address;

    /**
     * 楼层总数
     */
    private Integer totalFloors;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
