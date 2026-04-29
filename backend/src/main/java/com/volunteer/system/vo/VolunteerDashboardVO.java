package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class VolunteerDashboardVO {

    private VolunteerStatsVO stats;
    private List<VolunteerUpcomingActivityVO> upcomingActivities;
    private List<VolunteerGrowthVO> growthMoments;
}
