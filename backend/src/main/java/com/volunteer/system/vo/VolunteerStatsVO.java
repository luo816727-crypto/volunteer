package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class VolunteerStatsVO {

    private Integer monthlyApplications;
    private Integer upcomingCount;
    private BigDecimal totalServiceHours;
    private Integer completedActivities;
    private Integer pendingAppeals;
    private Integer signRate;
}
