package com.volunteer.system.service;

import com.volunteer.system.dto.ActivityDTO;
import com.volunteer.system.entity.Activity;

import java.util.List;

public interface ActivityService {

    List<Activity> listActivities();

    Activity createActivity(ActivityDTO activityDTO);
}
