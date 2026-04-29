package com.volunteer.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.dto.VolunteerActivityApplyDTO;
import com.volunteer.system.entity.Activity;
import com.volunteer.system.entity.ActivityApplication;
import com.volunteer.system.entity.AttendanceRecord;
import com.volunteer.system.entity.Notice;
import com.volunteer.system.entity.Organization;
import com.volunteer.system.entity.User;
import com.volunteer.system.entity.WorkHourAppeal;
import com.volunteer.system.mapper.ActivityApplicationMapper;
import com.volunteer.system.mapper.ActivityMapper;
import com.volunteer.system.mapper.AttendanceRecordMapper;
import com.volunteer.system.mapper.NoticeMapper;
import com.volunteer.system.mapper.OrganizationMapper;
import com.volunteer.system.mapper.UserMapper;
import com.volunteer.system.mapper.WorkHourAppealMapper;
import com.volunteer.system.service.VolunteerPortalService;
import com.volunteer.system.vo.VolunteerActivityVO;
import com.volunteer.system.vo.VolunteerApplicationVO;
import com.volunteer.system.vo.VolunteerDashboardVO;
import com.volunteer.system.vo.VolunteerGrowthVO;
import com.volunteer.system.vo.VolunteerNoticeVO;
import com.volunteer.system.vo.VolunteerProfileVO;
import com.volunteer.system.vo.VolunteerStatsVO;
import com.volunteer.system.vo.VolunteerUpcomingActivityVO;
import com.volunteer.system.vo.VolunteerWorkHourVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VolunteerPortalServiceImpl implements VolunteerPortalService {

    private final UserMapper userMapper;
    private final ActivityMapper activityMapper;
    private final OrganizationMapper organizationMapper;
    private final ActivityApplicationMapper activityApplicationMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final WorkHourAppealMapper workHourAppealMapper;
    private final NoticeMapper noticeMapper;

    @Override
    public VolunteerDashboardVO getDashboard(Long volunteerId) {
        List<ActivityApplication> applications = listVolunteerApplications(volunteerId);
        List<AttendanceRecord> attendanceRecords = listVolunteerAttendance(volunteerId);
        List<WorkHourAppeal> appeals = listVolunteerAppeals(volunteerId);

        BigDecimal totalHours = attendanceRecords.stream()
                .map(AttendanceRecord::getActualHours)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int monthlyApplications = (int) applications.stream()
                .filter(item -> item.getApplyTime() != null && item.getApplyTime().getMonthValue() == LocalDate.now().getMonthValue())
                .count();

        Map<Long, Activity> activityMap = listActivitiesByIds(applications.stream()
                .map(ActivityApplication::getActivityId)
                .collect(Collectors.toSet()));

        List<VolunteerUpcomingActivityVO> upcomingActivities = applications.stream()
                .map(item -> activityMap.get(item.getActivityId()))
                .filter(Objects::nonNull)
                .filter(item -> item.getStartTime() != null && item.getStartTime().isAfter(LocalDateTime.now()))
                .sorted(Comparator.comparing(Activity::getStartTime))
                .limit(3)
                .map(this::toUpcomingActivity)
                .toList();

        int completedCount = (int) attendanceRecords.stream()
                .filter(item -> item.getSignOutTime() != null)
                .count();

        int signRate = attendanceRecords.isEmpty()
                ? 100
                : (int) Math.round(attendanceRecords.stream()
                .filter(item -> item.getSignInTime() != null && item.getSignOutTime() != null)
                .count() * 100.0 / attendanceRecords.size());

        VolunteerStatsVO stats = VolunteerStatsVO.builder()
                .monthlyApplications(monthlyApplications)
                .upcomingCount(upcomingActivities.size())
                .totalServiceHours(totalHours)
                .completedActivities(completedCount)
                .pendingAppeals((int) appeals.stream().filter(item -> Objects.equals(item.getStatus(), 0)).count())
                .signRate(signRate)
                .build();

        List<VolunteerGrowthVO> growthMoments = List.of(
                new VolunteerGrowthVO("Service records keep growing", "Completed activities: " + completedCount),
                new VolunteerGrowthVO("Work hours update automatically", "Current total service hours: " + totalHours),
                new VolunteerGrowthVO("Recommendation module can be expanded", "Future versions can recommend activities by category and time preference")
        );

        return VolunteerDashboardVO.builder()
                .stats(stats)
                .upcomingActivities(upcomingActivities)
                .growthMoments(growthMoments)
                .build();
    }

    @Override
    public List<VolunteerActivityVO> listActivities(Long volunteerId, String category, String keyword) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getStatus, 1)
                .eq(Activity::getAuditStatus, 1) // 仅显示审核通过的活动
                .orderByDesc(Activity::getCreateTime);
        if (category != null && !category.isBlank()) {
            wrapper.eq(Activity::getCategory, category);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Activity::getTitle, keyword);
        }

        List<Activity> activities = activityMapper.selectList(wrapper);
        Set<Long> appliedActivityIds = listVolunteerApplications(volunteerId).stream()
                .map(ActivityApplication::getActivityId)
                .collect(Collectors.toSet());

        return activities.stream()
                .map(item -> VolunteerActivityVO.builder()
                        .id(item.getId())
                        .title(item.getTitle())
                        .content(item.getContent())
                        .category(item.getCategory())
                        .location(item.getLocation())
                        .recruitNumber(item.getRecruitNumber())
                        .serviceHours(item.getServiceHours())
                        .startTime(item.getStartTime())
                        .endTime(item.getEndTime())
                        .registrationStart(item.getRegistrationStart())
                        .registrationEnd(item.getRegistrationEnd())
                        .minAge(item.getMinAge())
                        .maxAge(item.getMaxAge())
                        .identityRequirement(item.getIdentityRequirement())
                        .additionalConditions(item.getAdditionalConditions())
                        .status(item.getStatus())
                        .organizationName(getOrganizationName(item.getOrganizationId()))
                        .applicationCount((int) countApplications(item.getId()))
                        .applied(appliedActivityIds.contains(item.getId()))
                        .build())
                .toList();
    }

    @Override
    public Map<String, Object> applyActivity(VolunteerActivityApplyDTO dto) {
        // 1. 查重
        LambdaQueryWrapper<ActivityApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityApplication::getActivityId, dto.getActivityId())
                .eq(ActivityApplication::getVolunteerId, dto.getVolunteerId());
        if (activityApplicationMapper.selectCount(wrapper) > 0) {
            throw new IllegalArgumentException("您已报名该活动，请勿重复报名");
        }

        // 2. 活动是否存在
        Activity activity = activityMapper.selectById(dto.getActivityId());
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }

        // 3. 是否报满
        long approvedCount = activityApplicationMapper.selectCount(
                new LambdaQueryWrapper<ActivityApplication>()
                        .eq(ActivityApplication::getActivityId, dto.getActivityId())
                        .in(ActivityApplication::getAuditStatus, 0, 1)); // 待审核+已通过都算占用名额
        if (activity.getRecruitNumber() != null && approvedCount >= activity.getRecruitNumber()) {
            throw new IllegalArgumentException("该活动报名人数已满，无法继续报名");
        }

        // 4. 报名时间窗口检查
        LocalDateTime now = LocalDateTime.now();
        if (activity.getRegistrationStart() != null && now.isBefore(activity.getRegistrationStart())) {
            throw new IllegalArgumentException("报名尚未开始（开始时间：" + activity.getRegistrationStart() + "）");
        }
        if (activity.getRegistrationEnd() != null && now.isAfter(activity.getRegistrationEnd())) {
            throw new IllegalArgumentException("报名已截止（截止时间：" + activity.getRegistrationEnd() + "）");
        }

        // 5. 年龄限制检查
        User volunteer = userMapper.selectById(dto.getVolunteerId());
        if (volunteer != null) {
            // 根据身份证号或注册信息推测年龄，这里简化：从user表没有年龄字段，所以从注册信息忽略
            // 实际应该从志愿者信息表获取生日，暂时跳过
        }

        // 6. 创建申请
        ActivityApplication application = new ActivityApplication();
        application.setActivityId(dto.getActivityId());
        application.setVolunteerId(dto.getVolunteerId());
        application.setAuditStatus(0);
        application.setAuditMsg("报名已提交，请等待组织审核");
        application.setApplyTime(LocalDateTime.now());
        activityApplicationMapper.insert(application);

        Map<String, Object> result = new HashMap<>();
        result.put("applicationId", application.getId());
        result.put("auditStatus", 0);
        result.put("auditMsg", "报名成功！您的申请已提交，请等待组织审核。审核结果将通过报名记录页面通知您。");
        result.put("activityTitle", activity.getTitle());
        return result;
    }

    @Override
    public List<VolunteerApplicationVO> listApplications(Long volunteerId) {
        List<ActivityApplication> applications = listVolunteerApplications(volunteerId);
        Map<Long, Activity> activityMap = listActivitiesByIds(applications.stream()
                .map(ActivityApplication::getActivityId)
                .collect(Collectors.toSet()));
        Map<Long, AttendanceRecord> attendanceMap = listVolunteerAttendance(volunteerId).stream()
                .collect(Collectors.toMap(AttendanceRecord::getActivityId, Function.identity(), (a, b) -> a));

        return applications.stream()
                .sorted(Comparator.comparing(ActivityApplication::getApplyTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(item -> {
                    Activity activity = activityMap.get(item.getActivityId());
                    return VolunteerApplicationVO.builder()
                            .applicationId(item.getId())
                            .activityId(item.getActivityId())
                            .activityTitle(activity != null ? activity.getTitle() : "Activity removed")
                            .category(activity != null ? activity.getCategory() : "-")
                            .startTime(activity != null ? activity.getStartTime() : null)
                            .location(activity != null ? activity.getLocation() : "-")
                            .auditStatus(item.getAuditStatus())
                            .auditStatusText(getAuditStatusText(item.getAuditStatus()))
                            .auditMsg(item.getAuditMsg())
                            .signStatusText(getSignStatusText(attendanceMap.get(item.getActivityId())))
                            .applyTime(item.getApplyTime())
                            .build();
                })
                .toList();
    }

    @Override
    public List<VolunteerWorkHourVO> listWorkHours(Long volunteerId) {
        Map<Long, Activity> activityMap = activityMapper.selectList(new LambdaQueryWrapper<>()).stream()
                .collect(Collectors.toMap(Activity::getId, Function.identity(), (a, b) -> a));

        return listVolunteerAttendance(volunteerId).stream()
                .sorted(Comparator.comparing(AttendanceRecord::getSignInTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(item -> {
                    Activity activity = activityMap.get(item.getActivityId());
                    return VolunteerWorkHourVO.builder()
                            .attendanceId(item.getId())
                            .activityId(item.getActivityId())
                            .activityTitle(activity != null ? activity.getTitle() : "Unknown activity")
                            .signInTime(item.getSignInTime())
                            .signOutTime(item.getSignOutTime())
                            .actualHours(item.getActualHours() == null ? BigDecimal.ZERO : item.getActualHours())
                            .statusText(Objects.equals(item.getAbnormalFlag(), 1) ? "Abnormal" : "Settled")
                            .abnormalFlag(item.getAbnormalFlag())
                            .build();
                })
                .toList();
    }

    @Override
    public List<VolunteerNoticeVO> listNotices() {
        Map<Long, User> userMap = userMapper.selectList(new LambdaQueryWrapper<>()).stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));

        return noticeMapper.selectList(new LambdaQueryWrapper<Notice>().orderByDesc(Notice::getPublishTime)).stream()
                .map(item -> VolunteerNoticeVO.builder()
                        .id(item.getId())
                        .title(item.getTitle())
                        .content(item.getContent())
                        .publishTime(item.getPublishTime())
                        .publisherName(userMap.containsKey(item.getPublisherId()) ? userMap.get(item.getPublisherId()).getRealName() : "System Admin")
                        .build())
                .toList();
    }

    @Override
    public VolunteerProfileVO getProfile(Long volunteerId) {
        User user = userMapper.selectById(volunteerId);
        List<AttendanceRecord> attendanceRecords = listVolunteerAttendance(volunteerId);
        BigDecimal totalHours = attendanceRecords.stream()
                .map(AttendanceRecord::getActualHours)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int completedActivities = (int) attendanceRecords.stream()
                .filter(item -> item.getSignOutTime() != null)
                .count();
        int pendingActivities = (int) listVolunteerApplications(volunteerId).stream()
                .map(ActivityApplication::getActivityId)
                .map(activityMapper::selectById)
                .filter(Objects::nonNull)
                .filter(item -> item.getStartTime() != null && item.getStartTime().isAfter(LocalDateTime.now()))
                .count();
        int pendingAppeals = (int) listVolunteerAppeals(volunteerId).stream()
                .filter(item -> Objects.equals(item.getStatus(), 0))
                .count();

        return VolunteerProfileVO.builder()
                .id(user != null ? user.getId() : volunteerId)
                .username(user != null ? user.getUsername() : "")
                .realName(user != null ? user.getRealName() : "Volunteer")
                .phone(user != null ? user.getPhone() : "")
                .email(user != null ? user.getEmail() : "")
                .totalServiceHours(totalHours)
                .completedActivities(completedActivities)
                .pendingActivities(pendingActivities)
                .pendingAppeals(pendingAppeals)
                .badges(buildBadges(totalHours, completedActivities))
                .createTime(user != null ? user.getCreateTime() : null)
                .build();
    }

    private List<String> buildBadges(BigDecimal totalHours, int completedActivities) {
        return List.of(
                totalHours.compareTo(new BigDecimal("100")) >= 0 ? "100-Hour Volunteer" : "Growing Volunteer",
                completedActivities >= 10 ? "Stable Contributor" : "Keep Going",
                "Public Service Partner",
                "Service Archive Ready"
        );
    }

    private Map<Long, Activity> listActivitiesByIds(Set<Long> activityIds) {
        if (activityIds == null || activityIds.isEmpty()) {
            return Map.of();
        }
        return activityMapper.selectBatchIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, Function.identity(), (a, b) -> a));
    }

    private List<ActivityApplication> listVolunteerApplications(Long volunteerId) {
        return activityApplicationMapper.selectList(new LambdaQueryWrapper<ActivityApplication>()
                .eq(ActivityApplication::getVolunteerId, volunteerId));
    }

    private List<AttendanceRecord> listVolunteerAttendance(Long volunteerId) {
        return attendanceRecordMapper.selectList(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getVolunteerId, volunteerId));
    }

    private List<WorkHourAppeal> listVolunteerAppeals(Long volunteerId) {
        return workHourAppealMapper.selectList(new LambdaQueryWrapper<WorkHourAppeal>()
                .eq(WorkHourAppeal::getVolunteerId, volunteerId));
    }

    private VolunteerUpcomingActivityVO toUpcomingActivity(Activity activity) {
        return VolunteerUpcomingActivityVO.builder()
                .activityId(activity.getId())
                .title(activity.getTitle())
                .category(activity.getCategory())
                .location(activity.getLocation())
                .startTime(activity.getStartTime())
                .organizationName(getOrganizationName(activity.getOrganizationId()))
                .build();
    }

    private String getOrganizationName(Long organizationId) {
        if (organizationId == null) {
            return "No organization";
        }
        Organization organization = organizationMapper.selectById(organizationId);
        return organization != null ? organization.getName() : "Unknown organization";
    }

    private long countApplications(Long activityId) {
        return activityApplicationMapper.selectCount(new LambdaQueryWrapper<ActivityApplication>()
                .eq(ActivityApplication::getActivityId, activityId));
    }

    private String getAuditStatusText(Integer auditStatus) {
        if (auditStatus == null) {
            return "Pending";
        }
        return switch (auditStatus) {
            case 1 -> "Approved";
            case 2 -> "Rejected";
            default -> "Pending";
        };
    }

    @Override
    public void signIn(Long activityId, Long volunteerId) {
        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendanceRecord::getActivityId, activityId)
                .eq(AttendanceRecord::getVolunteerId, volunteerId);
        AttendanceRecord record = attendanceRecordMapper.selectOne(wrapper);

        if (record == null) {
            record = new AttendanceRecord();
            record.setActivityId(activityId);
            record.setVolunteerId(volunteerId);
            record.setSignInTime(LocalDateTime.now());
            attendanceRecordMapper.insert(record);
        } else if (record.getSignInTime() == null) {
            record.setSignInTime(LocalDateTime.now());
            attendanceRecordMapper.updateById(record);
        } else {
            throw new IllegalArgumentException("Already signed in");
        }
    }

    @Override
    public void signOut(Long activityId, Long volunteerId) {
        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendanceRecord::getActivityId, activityId)
                .eq(AttendanceRecord::getVolunteerId, volunteerId);
        AttendanceRecord record = attendanceRecordMapper.selectOne(wrapper);

        if (record == null || record.getSignInTime() == null) {
            throw new IllegalArgumentException("Must sign in first");
        }
        if (record.getSignOutTime() != null) {
            throw new IllegalArgumentException("Already signed out");
        }

        record.setSignOutTime(LocalDateTime.now());
        // Calculate actual hours (simplified: difference between sign out and sign in)
        long minutes = java.time.Duration.between(record.getSignInTime(), record.getSignOutTime()).toMinutes();
        record.setActualHours(BigDecimal.valueOf(minutes / 60.0).setScale(1, java.math.RoundingMode.HALF_UP));
        attendanceRecordMapper.updateById(record);
    }

    @Override
    public void submitAppeal(Long attendanceId, Long volunteerId, String reason) {
        // Check for existing pending appeal
        LambdaQueryWrapper<WorkHourAppeal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkHourAppeal::getAttendanceId, attendanceId)
                .eq(WorkHourAppeal::getVolunteerId, volunteerId)
                .eq(WorkHourAppeal::getStatus, 0);
        if (workHourAppealMapper.selectCount(wrapper) > 0) {
            throw new IllegalArgumentException("Already have a pending appeal for this record");
        }

        WorkHourAppeal appeal = new WorkHourAppeal();
        appeal.setAttendanceId(attendanceId);
        appeal.setVolunteerId(volunteerId);
        appeal.setReason(reason);
        appeal.setStatus(0);
        appeal.setCreateTime(LocalDateTime.now());
        workHourAppealMapper.insert(appeal);

        // Mark attendance record as abnormal
        AttendanceRecord record = attendanceRecordMapper.selectById(attendanceId);
        if (record != null) {
            record.setAbnormalFlag(1);
            attendanceRecordMapper.updateById(record);
        }
    }

    @Override
    public void updateProfile(Long userId, String phone, String email) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        if (phone != null) {
            user.setPhone(phone);
        }
        if (email != null) {
            user.setEmail(email);
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private String getSignStatusText(AttendanceRecord attendanceRecord) {
        if (attendanceRecord == null || attendanceRecord.getSignInTime() == null) {
            return "Not signed in";
        }
        if (attendanceRecord.getSignOutTime() == null) {
            return "Signed in";
        }
        return "Completed";
    }
}
