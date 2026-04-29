package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrgApplicationVO {
    private Long id;
    private Long activityId;
    private String activityTitle;
    private Long volunteerId;
    private String volunteerName;
    private String volunteerPhone;
    private Integer auditStatus;
    private String auditMsg;
    private LocalDateTime applyTime;
}
