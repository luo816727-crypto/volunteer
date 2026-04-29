package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrgActivityVO {
    private Long id;
    private Long organizationId;
    private String title;
    private String category;
    private String location;
    private Integer recruitNumber;
    private BigDecimal serviceHours;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // 报名限制
    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;
    private Integer minAge;
    private Integer maxAge;
    private String identityRequirement;
    private String additionalConditions;

    private String content;
    private Integer status;
    private Integer auditStatus;
    private LocalDateTime createTime;

    // extra aggregated fields
    private Long applicantCount;
    private Long approvedCount;
    private Long attendeeCount;
}
