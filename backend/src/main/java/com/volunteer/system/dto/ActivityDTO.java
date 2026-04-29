package com.volunteer.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {

    private Long organizationId;

    @NotBlank(message = "活动标题不能为空")
    private String title;

    @NotBlank(message = "活动类别不能为空")
    private String category;

    @NotBlank(message = "活动地点不能为空")
    private String location;

    @NotNull(message = "招募人数不能为空")
    private Integer recruitNumber;

    @NotNull(message = "服务时长不能为空")
    private BigDecimal serviceHours;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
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
