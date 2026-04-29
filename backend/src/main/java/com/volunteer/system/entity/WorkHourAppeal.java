package com.volunteer.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_hour_appeal")
public class WorkHourAppeal {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long attendanceId;
    private Long volunteerId;
    private String reason;
    private Integer status;
    private String auditRemark;
    private LocalDateTime createTime;
}
