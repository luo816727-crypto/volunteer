package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class VolunteerWorkHourVO {

    private Long attendanceId;
    private Long activityId;
    private String activityTitle;
    private LocalDateTime signInTime;
    private LocalDateTime signOutTime;
    private BigDecimal actualHours;
    private String statusText;
    private Integer abnormalFlag;
}
