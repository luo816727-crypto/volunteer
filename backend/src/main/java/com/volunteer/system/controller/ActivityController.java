package com.volunteer.system.controller;

import com.volunteer.system.common.result.Result;
import com.volunteer.system.dto.ActivityDTO;
import com.volunteer.system.entity.Activity;
import com.volunteer.system.service.ActivityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping
    public Result<List<Activity>> listActivities() {
        return Result.success(activityService.listActivities());
    }

    @PostMapping
    public Result<Activity> createActivity(@Valid @RequestBody ActivityDTO activityDTO) {
        return Result.success("活动创建成功", activityService.createActivity(activityDTO));
    }
}
