package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrgAppealVO {
    private Long id;
    private Long attendanceId;
    private Long activityId;
    private String activityTitle;
    private Long volunteerId;
    private String volunteerName;
    private String reason;
    private Integer status;
    private String auditRemark;
    private LocalDateTime createTime;
}
