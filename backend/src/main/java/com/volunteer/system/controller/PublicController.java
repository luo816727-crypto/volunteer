package com.volunteer.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.common.enums.RoleType;
import com.volunteer.system.common.result.Result;
import com.volunteer.system.entity.*;
import com.volunteer.system.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final BannerMapper bannerMapper;
    private final ActivityMapper activityMapper;
    private final NoticeMapper noticeMapper;
    private final UserMapper userMapper;
    private final OrganizationMapper organizationMapper;
    private final ActivityApplicationMapper activityApplicationMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final FeedbackMapper feedbackMapper;

    @GetMapping("/banners")
    public Result<List<Banner>> listBanners() {
        List<Banner> list = bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .eq(Banner::getStatus, 1)
                        .orderByAsc(Banner::getSortOrder)
                        .orderByDesc(Banner::getCreateTime));
        return Result.success(list);
    }

    @GetMapping("/activities")
    public Result<List<Map<String, Object>>> listActivities(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>()
                .eq(Activity::getStatus, 1)
                .eq(Activity::getAuditStatus, 1)
                .orderByDesc(Activity::getCreateTime);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Activity::getTitle, keyword)
                    .or().like(Activity::getLocation, keyword));
        }
        if (category != null && !category.isBlank()) {
            wrapper.eq(Activity::getCategory, category);
        }

        List<Activity> activities = activityMapper.selectList(wrapper);
        Map<Long, String> orgNames = new HashMap<>();
        if (!activities.isEmpty()) {
            Set<Long> orgIds = new HashSet<>();
            for (Activity a : activities) {
                if (a.getOrganizationId() != null) orgIds.add(a.getOrganizationId());
            }
            if (!orgIds.isEmpty()) {
                organizationMapper.selectBatchIds(orgIds).forEach(o -> orgNames.put(o.getId(), o.getName()));
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Activity a : activities) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", a.getId());
            item.put("title", a.getTitle());
            item.put("category", a.getCategory());
            item.put("location", a.getLocation());
            item.put("recruitNumber", a.getRecruitNumber());
            item.put("serviceHours", a.getServiceHours());
            item.put("startTime", a.getStartTime());
            item.put("endTime", a.getEndTime());
            item.put("registrationStart", a.getRegistrationStart());
            item.put("registrationEnd", a.getRegistrationEnd());
            item.put("minAge", a.getMinAge());
            item.put("maxAge", a.getMaxAge());
            item.put("identityRequirement", a.getIdentityRequirement());
            item.put("additionalConditions", a.getAdditionalConditions());
            item.put("content", a.getContent());
            item.put("organizationName", orgNames.getOrDefault(a.getOrganizationId(), "未知组织"));
            long appCount = activityApplicationMapper.selectCount(
                    new LambdaQueryWrapper<ActivityApplication>()
                            .eq(ActivityApplication::getActivityId, a.getId()));
            item.put("applicationCount", appCount);
            result.add(item);
        }
        return Result.success(result);
    }

    @GetMapping("/notices")
    public Result<List<Map<String, Object>>> listNotices() {
        List<Notice> notices = noticeMapper.selectList(
                new LambdaQueryWrapper<Notice>()
                        .eq(Notice::getStatus, 1)
                        .orderByDesc(Notice::getPublishTime));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Notice n : notices) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", n.getId());
            item.put("title", n.getTitle());
            item.put("content", n.getContent());
            item.put("publishTime", n.getPublishTime());
            result.add(item);
        }
        return Result.success(result);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        long totalVolunteers = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getRole, RoleType.VOLUNTEER).eq(User::getStatus, 1));
        long totalOrgs = organizationMapper.selectCount(
                new LambdaQueryWrapper<Organization>().eq(Organization::getAuditStatus, 1));
        long totalActivities = activityMapper.selectCount(
                new LambdaQueryWrapper<Activity>().eq(Activity::getStatus, 1).eq(Activity::getAuditStatus, 1));
        List<AttendanceRecord> allRecords = attendanceRecordMapper.selectList(new LambdaQueryWrapper<>());
        double totalHours = allRecords.stream()
                .filter(r -> r.getActualHours() != null)
                .mapToDouble(r -> r.getActualHours().doubleValue())
                .sum();
        long totalParticipants = allRecords.stream()
                .map(AttendanceRecord::getVolunteerId)
                .distinct()
                .count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalVolunteers", totalVolunteers);
        stats.put("totalOrganizations", totalOrgs);
        stats.put("totalActivities", totalActivities);
        stats.put("totalServiceHours", Math.round(totalHours * 10.0) / 10.0);
        stats.put("totalParticipants", totalParticipants);
        return Result.success(stats);
    }

    @PostMapping("/feedback")
    public Result<Void> submitFeedback(@RequestBody Map<String, Object> body) {
        Feedback feedback = new Feedback();
        Object volunteerId = body.get("volunteerId");
        if (volunteerId != null) {
            feedback.setVolunteerId(Long.valueOf(volunteerId.toString()));
        }
        feedback.setContent((String) body.getOrDefault("content", ""));
        feedback.setContact((String) body.getOrDefault("contact", ""));
        feedback.setType((String) body.getOrDefault("type", "suggestion"));
        feedback.setStatus(0);
        feedback.setCreateTime(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return Result.success("反馈提交成功，感谢您的建议！", null);
    }
}
