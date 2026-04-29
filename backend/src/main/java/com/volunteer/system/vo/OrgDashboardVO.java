package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrgDashboardVO {
    private Long totalActivities;
    private Long publishedActivities;
    private Long totalApplications;
    private Long pendingApplications;
    private Long totalAttendances;
    private BigDecimal totalServiceHours;
    private Long abnormalAttendances;
    private Long pendingAppeals;
}
