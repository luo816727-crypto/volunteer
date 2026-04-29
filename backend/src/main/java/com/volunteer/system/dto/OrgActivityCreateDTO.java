package com.volunteer.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrgActivityCreateDTO {

    @NotBlank(message = "活动标题不能为空")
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
}
