package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrgAttendanceVO {
    private Long id;
    private Long activityId;
    private String activityTitle;
    private Long volunteerId;
    private String volunteerName;
    private LocalDateTime signInTime;
    private LocalDateTime signOutTime;
    private BigDecimal actualHours;
    private Integer abnormalFlag;
}
