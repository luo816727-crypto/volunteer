package com.volunteer.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.dto.ActivityDTO;
import com.volunteer.system.entity.Activity;
import com.volunteer.system.mapper.ActivityMapper;
import com.volunteer.system.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;

    @Override
    public List<Activity> listActivities() {
        return activityMapper.selectList(new LambdaQueryWrapper<Activity>()
                .orderByDesc(Activity::getCreateTime));
    }

    @Override
    public Activity createActivity(ActivityDTO activityDTO) {
        Activity activity = new Activity();
        activity.setOrganizationId(activityDTO.getOrganizationId());
        activity.setTitle(activityDTO.getTitle());
        activity.setCategory(activityDTO.getCategory());
        activity.setLocation(activityDTO.getLocation());
        activity.setRecruitNumber(activityDTO.getRecruitNumber());
        activity.setServiceHours(activityDTO.getServiceHours());
        activity.setStartTime(activityDTO.getStartTime());
        activity.setEndTime(activityDTO.getEndTime());
        activity.setRegistrationStart(activityDTO.getRegistrationStart());
        activity.setRegistrationEnd(activityDTO.getRegistrationEnd());
        activity.setMinAge(activityDTO.getMinAge());
        activity.setMaxAge(activityDTO.getMaxAge());
        activity.setIdentityRequirement(activityDTO.getIdentityRequirement());
        activity.setAdditionalConditions(activityDTO.getAdditionalConditions());
        activity.setContent(activityDTO.getContent());
        activity.setStatus(1); // 发布
        activity.setAuditStatus(0); // 待审核
        activity.setCreateTime(LocalDateTime.now());
        activityMapper.insert(activity);
        return activity;
    }
}
