package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VolunteerApplicationVO {

    private Long applicationId;
    private Long activityId;
    private String activityTitle;
    private String category;
    private LocalDateTime startTime;
    private String location;
    private Integer auditStatus;
    private String auditStatusText;
    private String auditMsg;
    private String signStatusText;
    private LocalDateTime applyTime;
}
