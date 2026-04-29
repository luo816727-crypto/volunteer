package com.volunteer.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrgManualSignDTO {

    @NotNull(message = "活动编号不能为空")
    private Long activityId;

    @NotNull(message = "志愿者编号不能为空")
    private Long volunteerId;

    private LocalDateTime signInTime;

    private LocalDateTime signOutTime;

    private BigDecimal actualHours;
}
