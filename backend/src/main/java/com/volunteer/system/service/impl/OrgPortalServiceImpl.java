package com.volunteer.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.dto.OrgActivityCreateDTO;
import com.volunteer.system.dto.OrgActivityUpdateDTO;
import com.volunteer.system.dto.OrgManualSignDTO;
import com.volunteer.system.entity.Activity;
import com.volunteer.system.entity.ActivityApplication;
import com.volunteer.system.entity.AttendanceRecord;
import com.volunteer.system.entity.Organization;
import com.volunteer.system.entity.User;
import com.volunteer.system.entity.WorkHourAppeal;
import com.volunteer.system.mapper.ActivityApplicationMapper;
import com.volunteer.system.mapper.ActivityMapper;
import com.volunteer.system.mapper.AttendanceRecordMapper;
import com.volunteer.system.mapper.OrganizationMapper;
import com.volunteer.system.mapper.UserMapper;
import com.volunteer.system.mapper.WorkHourAppealMapper;
import com.volunteer.system.service.OrgPortalService;
import com.volunteer.system.vo.OrgActivityStatsVO;
import com.volunteer.system.vo.OrgActivityVO;
import com.volunteer.system.vo.OrgAppealVO;
import com.volunteer.system.vo.OrgApplicationVO;
import com.volunteer.system.vo.OrgAttendanceVO;
import com.volunteer.system.vo.OrgDashboardVO;
import com.volunteer.system.vo.OrgStatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrgPortalServiceImpl implements OrgPortalService {

    private final ActivityMapper activityMapper;
    private final ActivityApplicationMapper activityApplicationMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final WorkHourAppealMapper workHourAppealMapper;
    private final OrganizationMapper organizationMapper;
    private final UserMapper userMapper;

    @Override
    public Long getOrganizationIdByUserId(Long userId) {
        LambdaQueryWrapper<Organization> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Organization::getUserId, userId);
        Organization org = organizationMapper.selectOne(wrapper);
        if (org == null) {
            throw new IllegalArgumentException("未找到组织信息");
        }
        return org.getId();
    }

    @Override
    public OrgDashboardVO getDashboard(Long orgId) {
        List<Activity> activities = listOrgActivities(orgId);
        Set<Long> activityIds = activities.stream().map(Activity::getId).collect(Collectors.toSet());

        long totalActivities = activities.size();
        long publishedActivities = activities.stream().filter(a -> Objects.equals(a.getStatus(), 1)).count();

        List<ActivityApplication> allApplications = activityIds.isEmpty()
                ? Collections.emptyList()
                : activityApplicationMapper.selectList(
                        new LambdaQueryWrapper<ActivityApplication>().in(ActivityApplication::getActivityId, activityIds));

        List<AttendanceRecord> allAttendances = activityIds.isEmpty()
                ? Collections.emptyList()
                : attendanceRecordMapper.selectList(
                        new LambdaQueryWrapper<AttendanceRecord>().in(AttendanceRecord::getActivityId, activityIds));

        List<WorkHourAppeal> allAppeals = activityIds.isEmpty()
                ? Collections.emptyList()
                : workHourAppealMapper.selectList(
                        new LambdaQueryWrapper<WorkHourAppeal>().in(WorkHourAppeal::getAttendanceId,
                                allAttendances.stream().map(AttendanceRecord::getId).collect(Collectors.toSet())));

        BigDecimal totalHours = allAttendances.stream()
                .map(AttendanceRecord::getActualHours)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return OrgDashboardVO.builder()
                .totalActivities(totalActivities)
                .publishedActivities(publishedActivities)
                .totalApplications((long) allApplications.size())
                .pendingApplications(allApplications.stream().filter(a -> Objects.equals(a.getAuditStatus(), 0)).count())
                .totalAttendances((long) allAttendances.size())
                .totalServiceHours(totalHours)
                .abnormalAttendances(allAttendances.stream().filter(a -> Objects.equals(a.getAbnormalFlag(), 1)).count())
                .pendingAppeals(allAppeals.stream().filter(a -> Objects.equals(a.getStatus(), 0)).count())
                .build();
    }

    @Override
    public void createActivity(Long orgId, OrgActivityCreateDTO dto) {
        Activity activity = new Activity();
        activity.setOrganizationId(orgId);
        activity.setTitle(dto.getTitle());
        activity.setCategory(dto.getCategory());
        activity.setLocation(dto.getLocation());
        activity.setRecruitNumber(dto.getRecruitNumber());
        activity.setServiceHours(dto.getServiceHours());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setRegistrationStart(dto.getRegistrationStart());
        activity.setRegistrationEnd(dto.getRegistrationEnd());
        activity.setMinAge(dto.getMinAge());
        activity.setMaxAge(dto.getMaxAge());
        activity.setIdentityRequirement(dto.getIdentityRequirement());
        activity.setAdditionalConditions(dto.getAdditionalConditions());
        activity.setContent(dto.getContent());
        activity.setStatus(1); // 已发布（但需要管理员审核）
        activity.setAuditStatus(0); // 待审核
        activity.setCreateTime(LocalDateTime.now());
        activityMapper.insert(activity);
    }

    @Override
    public void updateActivity(Long activityId, Long orgId, OrgActivityUpdateDTO dto) {
        Activity activity = verifyOwnership(activityId, orgId);

        if (dto.getTitle() != null) activity.setTitle(dto.getTitle());
        if (dto.getCategory() != null) activity.setCategory(dto.getCategory());
        if (dto.getLocation() != null) activity.setLocation(dto.getLocation());
        if (dto.getRecruitNumber() != null) activity.setRecruitNumber(dto.getRecruitNumber());
        if (dto.getServiceHours() != null) activity.setServiceHours(dto.getServiceHours());
        if (dto.getStartTime() != null) activity.setStartTime(dto.getStartTime());
        if (dto.getEndTime() != null) activity.setEndTime(dto.getEndTime());
        if (dto.getRegistrationStart() != null) activity.setRegistrationStart(dto.getRegistrationStart());
        if (dto.getRegistrationEnd() != null) activity.setRegistrationEnd(dto.getRegistrationEnd());
        if (dto.getMinAge() != null) activity.setMinAge(dto.getMinAge());
        if (dto.getMaxAge() != null) activity.setMaxAge(dto.getMaxAge());
        if (dto.getIdentityRequirement() != null) activity.setIdentityRequirement(dto.getIdentityRequirement());
        if (dto.getAdditionalConditions() != null) activity.setAdditionalConditions(dto.getAdditionalConditions());
        if (dto.getContent() != null) activity.setContent(dto.getContent());

        // 编辑后重新进入待审核状态（但保留已通过状态供志愿者查看，只有修改了核心内容才降级）
        // 简单起见：编辑时重置audit_status为待审核
        activity.setAuditStatus(0);

        activityMapper.updateById(activity);
    }

    @Override
    public void deleteActivity(Long activityId, Long orgId) {
        verifyOwnership(activityId, orgId);
        activityMapper.deleteById(activityId);
    }

    @Override
    public void toggleActivityStatus(Long activityId, Long orgId) {
        Activity activity = verifyOwnership(activityId, orgId);
        activity.setStatus(Objects.equals(activity.getStatus(), 1) ? 0 : 1);
        activityMapper.updateById(activity);
    }

    @Override
    public List<OrgActivityVO> listActivities(Long orgId) {
        List<Activity> activities = listOrgActivities(orgId);
        if (activities.isEmpty()) return Collections.emptyList();

        Set<Long> activityIds = activities.stream().map(Activity::getId).collect(Collectors.toSet());

        // Bulk load applications
        List<ActivityApplication> applications = activityApplicationMapper.selectList(
                new LambdaQueryWrapper<ActivityApplication>().in(ActivityApplication::getActivityId, activityIds));
        Map<Long, List<ActivityApplication>> appMap = applications.stream()
                .collect(Collectors.groupingBy(ActivityApplication::getActivityId));

        // Bulk load attendances
        List<AttendanceRecord> attendances = attendanceRecordMapper.selectList(
                new LambdaQueryWrapper<AttendanceRecord>().in(AttendanceRecord::getActivityId, activityIds));
        Map<Long, List<AttendanceRecord>> attMap = attendances.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getActivityId));

        return activities.stream().map(a -> {
            List<ActivityApplication> apps = appMap.getOrDefault(a.getId(), Collections.emptyList());
            List<AttendanceRecord> atts = attMap.getOrDefault(a.getId(), Collections.emptyList());
            return OrgActivityVO.builder()
                    .id(a.getId())
                    .organizationId(a.getOrganizationId())
                    .title(a.getTitle())
                    .category(a.getCategory())
                    .location(a.getLocation())
                    .recruitNumber(a.getRecruitNumber())
                    .serviceHours(a.getServiceHours())
                    .startTime(a.getStartTime())
                    .endTime(a.getEndTime())
                    .registrationStart(a.getRegistrationStart())
                    .registrationEnd(a.getRegistrationEnd())
                    .minAge(a.getMinAge())
                    .maxAge(a.getMaxAge())
                    .identityRequirement(a.getIdentityRequirement())
                    .additionalConditions(a.getAdditionalConditions())
                    .content(a.getContent())
                    .status(a.getStatus())
                    .auditStatus(a.getAuditStatus())
                    .createTime(a.getCreateTime())
                    .applicantCount((long) apps.size())
                    .approvedCount(apps.stream().filter(ap -> Objects.equals(ap.getAuditStatus(), 1)).count())
                    .attendeeCount((long) atts.size())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<OrgApplicationVO> listApplications(Long orgId, Long activityId) {
        Set<Long> activityIds = getOrgActivityIds(orgId);
        if (activityIds.isEmpty()) return Collections.emptyList();

        LambdaQueryWrapper<ActivityApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ActivityApplication::getActivityId, activityIds)
                .orderByDesc(ActivityApplication::getApplyTime);
        if (activityId != null) {
            wrapper.eq(ActivityApplication::getActivityId, activityId);
        }
        List<ActivityApplication> applications = activityApplicationMapper.selectList(wrapper);
        if (applications.isEmpty()) return Collections.emptyList();

        Set<Long> volunteerIds = applications.stream()
                .map(ActivityApplication::getVolunteerId).collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(volunteerIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));

        Map<Long, Activity> activityMap = activityMapper.selectBatchIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, Function.identity(), (a, b) -> a));

        return applications.stream().map(app -> {
            User user = userMap.get(app.getVolunteerId());
            Activity act = activityMap.get(app.getActivityId());
            return OrgApplicationVO.builder()
                    .id(app.getId())
                    .activityId(app.getActivityId())
                    .activityTitle(act != null ? act.getTitle() : "")
                    .volunteerId(app.getVolunteerId())
                    .volunteerName(user != null ? user.getRealName() : "未知")
                    .volunteerPhone(user != null ? user.getPhone() : "")
                    .auditStatus(app.getAuditStatus())
                    .auditMsg(app.getAuditMsg())
                    .applyTime(app.getApplyTime())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void reviewApplication(Long applicationId, Long orgId, Integer status, String auditMsg) {
        ActivityApplication application = activityApplicationMapper.selectById(applicationId);
        if (application == null) {
            throw new IllegalArgumentException("报名记录不存在");
        }
        verifyOwnership(application.getActivityId(), orgId);

        application.setAuditStatus(status);
        if (auditMsg != null && !auditMsg.isBlank()) {
            application.setAuditMsg(auditMsg);
        } else {
            application.setAuditMsg(Objects.equals(status, 1) ? "审核通过，欢迎参加活动！" : "很抱歉，您的报名申请未通过审核");
        }
        activityApplicationMapper.updateById(application);

        // Auto-create attendance record when approved
        if (Objects.equals(status, 1)) {
            LambdaQueryWrapper<AttendanceRecord> check = new LambdaQueryWrapper<>();
            check.eq(AttendanceRecord::getActivityId, application.getActivityId())
                    .eq(AttendanceRecord::getVolunteerId, application.getVolunteerId());
            if (attendanceRecordMapper.selectCount(check) == 0) {
                AttendanceRecord record = new AttendanceRecord();
                record.setActivityId(application.getActivityId());
                record.setVolunteerId(application.getVolunteerId());
                record.setActualHours(BigDecimal.ZERO);
                record.setAbnormalFlag(0);
                attendanceRecordMapper.insert(record);
            }
        }
    }

    @Override
    public List<OrgAttendanceVO> listAttendances(Long orgId, Long activityId) {
        Set<Long> activityIds = getOrgActivityIds(orgId);
        if (activityIds.isEmpty()) return Collections.emptyList();

        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AttendanceRecord::getActivityId, activityIds)
                .orderByDesc(AttendanceRecord::getSignInTime);
        if (activityId != null) {
            wrapper.eq(AttendanceRecord::getActivityId, activityId);
        }
        List<AttendanceRecord> records = attendanceRecordMapper.selectList(wrapper);
        if (records.isEmpty()) return Collections.emptyList();

        Set<Long> volunteerIds = records.stream().map(AttendanceRecord::getVolunteerId).collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(volunteerIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));

        Map<Long, Activity> activityMap = activityMapper.selectBatchIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, Function.identity(), (a, b) -> a));

        return records.stream().map(r -> {
            User user = userMap.get(r.getVolunteerId());
            Activity act = activityMap.get(r.getActivityId());
            return OrgAttendanceVO.builder()
                    .id(r.getId())
                    .activityId(r.getActivityId())
                    .activityTitle(act != null ? act.getTitle() : "")
                    .volunteerId(r.getVolunteerId())
                    .volunteerName(user != null ? user.getRealName() : "未知")
                    .signInTime(r.getSignInTime())
                    .signOutTime(r.getSignOutTime())
                    .actualHours(r.getActualHours())
                    .abnormalFlag(r.getAbnormalFlag())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public void modifyAttendanceHours(Long attendanceId, Long orgId, BigDecimal hours) {
        AttendanceRecord record = attendanceRecordMapper.selectById(attendanceId);
        if (record == null) {
            throw new IllegalArgumentException("签到记录不存在");
        }
        verifyOwnership(record.getActivityId(), orgId);
        record.setActualHours(hours);
        attendanceRecordMapper.updateById(record);
    }

    @Override
    @Transactional
    public void manualSign(Long orgId, OrgManualSignDTO dto) {
        verifyOwnership(dto.getActivityId(), orgId);

        LambdaQueryWrapper<AttendanceRecord> check = new LambdaQueryWrapper<>();
        check.eq(AttendanceRecord::getActivityId, dto.getActivityId())
                .eq(AttendanceRecord::getVolunteerId, dto.getVolunteerId());
        AttendanceRecord record = attendanceRecordMapper.selectOne(check);
        if (record == null) {
            record = new AttendanceRecord();
            record.setActivityId(dto.getActivityId());
            record.setVolunteerId(dto.getVolunteerId());
            record.setSignInTime(dto.getSignInTime());
            record.setSignOutTime(dto.getSignOutTime());
            record.setActualHours(dto.getActualHours() != null ? dto.getActualHours() : BigDecimal.ZERO);
            record.setAbnormalFlag(0);
            attendanceRecordMapper.insert(record);
        } else {
            if (dto.getSignInTime() != null) record.setSignInTime(dto.getSignInTime());
            if (dto.getSignOutTime() != null) record.setSignOutTime(dto.getSignOutTime());
            if (dto.getActualHours() != null) record.setActualHours(dto.getActualHours());
            attendanceRecordMapper.updateById(record);
        }
    }

    @Override
    public List<OrgAppealVO> listAppeals(Long orgId) {
        Set<Long> activityIds = getOrgActivityIds(orgId);
        if (activityIds.isEmpty()) return Collections.emptyList();

        // Get all attendance records for org's activities
        List<AttendanceRecord> attendances = attendanceRecordMapper.selectList(
                new LambdaQueryWrapper<AttendanceRecord>().in(AttendanceRecord::getActivityId, activityIds));
        if (attendances.isEmpty()) return Collections.emptyList();

        Set<Long> attendanceIds = attendances.stream().map(AttendanceRecord::getId).collect(Collectors.toSet());

        // Get appeals for those attendance records
        List<WorkHourAppeal> appeals = workHourAppealMapper.selectList(
                new LambdaQueryWrapper<WorkHourAppeal>()
                        .in(WorkHourAppeal::getAttendanceId, attendanceIds)
                        .orderByDesc(WorkHourAppeal::getCreateTime));
        if (appeals.isEmpty()) return Collections.emptyList();

        // Build lookup maps
        Map<Long, AttendanceRecord> attMap = attendances.stream()
                .collect(Collectors.toMap(AttendanceRecord::getId, Function.identity(), (a, b) -> a));

        Set<Long> volunteerIds = appeals.stream().map(WorkHourAppeal::getVolunteerId).collect(Collectors.toSet());
        Map<Long, User> userMap = userMapper.selectBatchIds(volunteerIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));

        Map<Long, Activity> activityMap = activityMapper.selectBatchIds(activityIds).stream()
                .collect(Collectors.toMap(Activity::getId, Function.identity(), (a, b) -> a));

        return appeals.stream().map(appeal -> {
            AttendanceRecord att = attMap.get(appeal.getAttendanceId());
            User user = userMap.get(appeal.getVolunteerId());
            Activity act = att != null ? activityMap.get(att.getActivityId()) : null;
            return OrgAppealVO.builder()
                    .id(appeal.getId())
                    .attendanceId(appeal.getAttendanceId())
                    .activityId(att != null ? att.getActivityId() : null)
                    .activityTitle(act != null ? act.getTitle() : "")
                    .volunteerId(appeal.getVolunteerId())
                    .volunteerName(user != null ? user.getRealName() : "未知")
                    .reason(appeal.getReason())
                    .status(appeal.getStatus())
                    .auditRemark(appeal.getAuditRemark())
                    .createTime(appeal.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void reviewAppeal(Long appealId, Long orgId, Integer status, String remark) {
        WorkHourAppeal appeal = workHourAppealMapper.selectById(appealId);
        if (appeal == null) {
            throw new IllegalArgumentException("申诉记录不存在");
        }

        // Verify the appeal's attendance belongs to this org's activity
        AttendanceRecord record = attendanceRecordMapper.selectById(appeal.getAttendanceId());
        if (record == null) {
            throw new IllegalArgumentException("关联签到记录不存在");
        }
        verifyOwnership(record.getActivityId(), orgId);

        appeal.setStatus(status);
        appeal.setAuditRemark(remark);
        workHourAppealMapper.updateById(appeal);

        // If approved, mark attendance as normal
        if (Objects.equals(status, 1)) {
            record.setAbnormalFlag(0);
            attendanceRecordMapper.updateById(record);
        }
    }

    @Override
    public OrgStatisticsVO getStatistics(Long orgId) {
        List<Activity> activities = listOrgActivities(orgId);
        if (activities.isEmpty()) {
            return OrgStatisticsVO.builder()
                    .totalActivities(0L).totalApplications(0L).totalApproved(0L)
                    .totalAttendances(0L).totalServiceHours(BigDecimal.ZERO)
                    .activityStats(Collections.emptyList())
                    .build();
        }

        Set<Long> activityIds = activities.stream().map(Activity::getId).collect(Collectors.toSet());

        List<ActivityApplication> applications = activityApplicationMapper.selectList(
                new LambdaQueryWrapper<ActivityApplication>().in(ActivityApplication::getActivityId, activityIds));
        Map<Long, List<ActivityApplication>> appMap = applications.stream()
                .collect(Collectors.groupingBy(ActivityApplication::getActivityId));

        List<AttendanceRecord> attendances = attendanceRecordMapper.selectList(
                new LambdaQueryWrapper<AttendanceRecord>().in(AttendanceRecord::getActivityId, activityIds));
        Map<Long, List<AttendanceRecord>> attMap = attendances.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getActivityId));

        BigDecimal totalHours = attendances.stream()
                .map(AttendanceRecord::getActualHours).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<OrgActivityStatsVO> activityStats = activities.stream().map(a -> {
            List<ActivityApplication> apps = appMap.getOrDefault(a.getId(), Collections.emptyList());
            List<AttendanceRecord> atts = attMap.getOrDefault(a.getId(), Collections.emptyList());
            return OrgActivityStatsVO.builder()
                    .activityId(a.getId())
                    .activityTitle(a.getTitle())
                    .applicantCount((long) apps.size())
                    .approvedCount(apps.stream().filter(ap -> Objects.equals(ap.getAuditStatus(), 1)).count())
                    .attendeeCount((long) atts.size())
                    .totalHours(atts.stream().map(AttendanceRecord::getActualHours).filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add))
                    .build();
        }).collect(Collectors.toList());

        return OrgStatisticsVO.builder()
                .totalActivities((long) activities.size())
                .totalApplications((long) applications.size())
                .totalApproved(applications.stream().filter(ap -> Objects.equals(ap.getAuditStatus(), 1)).count())
                .totalAttendances((long) attendances.size())
                .totalServiceHours(totalHours)
                .activityStats(activityStats)
                .build();
    }

    // ---- private helpers ----

    private List<Activity> listOrgActivities(Long orgId) {
        return activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getOrganizationId, orgId)
                        .orderByDesc(Activity::getCreateTime));
    }

    private Set<Long> getOrgActivityIds(Long orgId) {
        return listOrgActivities(orgId).stream()
                .map(Activity::getId)
                .collect(Collectors.toSet());
    }

    private Activity verifyOwnership(Long activityId, Long orgId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new IllegalArgumentException("活动不存在");
        }
        if (!Objects.equals(activity.getOrganizationId(), orgId)) {
            throw new IllegalArgumentException("无权操作此活动");
        }
        return activity;
    }
}
