package com.floorplan.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房间实体类
 */
@Data
@TableName("room")
public class Room {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属楼层ID
     */
    private Long floorId;

    /**
     * 房间编号
     */
    private String roomNumber;

    /**
     * 房间名称
     */
    private String name;

    /**
     * 房间类型（办公室、会议室、卫生间等）
     */
    private String type;

    /**
     * 房间面积（平方米）
     */
    private BigDecimal area;

    /**
     * SVG X坐标
     */
    private Integer xPosition;

    /**
     * SVG Y坐标
     */
    private Integer yPosition;

    /**
     * SVG 宽度
     */
    private Integer width;

    /**
     * SVG 高度
     */
    private Integer height;

    /**
     * 房间颜色
     */
    private String color;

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
