package com.volunteer.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardVO {

    private Long totalUsers;
    private Long totalOrganizations;
    private Long totalActivities;
    private Long totalServiceHours;
    private Long pendingOrganizations;
    private Long pendingAppeals;
}
