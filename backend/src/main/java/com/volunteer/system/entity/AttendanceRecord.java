package com.volunteer.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("attendance_record")
public class AttendanceRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long activityId;
    private Long volunteerId;
    private LocalDateTime signInTime;
    private LocalDateTime signOutTime;
    private BigDecimal actualHours;
    private Integer abnormalFlag;
}
