package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VolunteerUpcomingActivityVO {

    private Long activityId;
    private String title;
    private String category;
    private String location;
    private LocalDateTime startTime;
    private String organizationName;
}
