package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class VolunteerProfileVO {

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private BigDecimal totalServiceHours;
    private Integer completedActivities;
    private Integer pendingActivities;
    private Integer pendingAppeals;
    private List<String> badges;
    private LocalDateTime createTime;
}
