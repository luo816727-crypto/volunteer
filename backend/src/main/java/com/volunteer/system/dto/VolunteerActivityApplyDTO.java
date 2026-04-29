package com.volunteer.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VolunteerActivityApplyDTO {

    @NotNull(message = "志愿者编号不能为空")
    private Long volunteerId;

    @NotNull(message = "活动编号不能为空")
    private Long activityId;
}
