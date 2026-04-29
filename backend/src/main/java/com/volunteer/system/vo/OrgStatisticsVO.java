package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class OrgStatisticsVO {
    private Long totalActivities;
    private Long totalApplications;
    private Long totalApproved;
    private Long totalAttendances;
    private BigDecimal totalServiceHours;
    private List<OrgActivityStatsVO> activityStats;
}
