package com.volunteer.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("activity_application")
public class ActivityApplication {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long activityId;
    private Long volunteerId;
    private Integer auditStatus;
    private String auditMsg;
    private LocalDateTime applyTime;
}
