package com.floorplan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 楼层实体类
 */
@Data
@TableName("floor")
public class Floor {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属楼栋ID
     */
    private Long buildingId;

    /**
     * 楼层编号
     */
    private Integer floorNumber;

    /**
     * 楼层名称
     */
    private String name;

    /**
     * 楼层描述
     */
    private String description;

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
