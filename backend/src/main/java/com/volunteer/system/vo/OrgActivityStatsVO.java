package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrgActivityStatsVO {
    private Long activityId;
    private String activityTitle;
    private Long applicantCount;
    private Long approvedCount;
    private Long attendeeCount;
    private BigDecimal totalHours;
}
