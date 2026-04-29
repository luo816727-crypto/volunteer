package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class VolunteerActivityVO {

    private Long id;
    private String title;
    private String content;
    private String category;
    private String location;
    private Integer recruitNumber;
    private BigDecimal serviceHours;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;

    // 报名限制
    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;
    private Integer minAge;
    private Integer maxAge;
    private String identityRequirement;
    private String additionalConditions;

    private String organizationName;
    private Integer applicationCount;
    private Boolean applied;
}
