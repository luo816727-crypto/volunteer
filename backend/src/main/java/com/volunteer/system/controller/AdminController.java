package com.volunteer.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.common.result.Result;
import com.volunteer.system.entity.*;
import com.volunteer.system.mapper.*;
import com.volunteer.system.service.DashboardService;
import com.volunteer.system.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DashboardService dashboardService;
    private final UserMapper userMapper;
    private final OrganizationMapper organizationMapper;
    private final ActivityMapper activityMapper;
    private final NoticeMapper noticeMapper;
    private final WorkHourAppealMapper workHourAppealMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final FeedbackMapper feedbackMapper;
    private final BannerMapper bannerMapper;

    // ==================== 仪表盘 ====================

    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard() {
        return Result.success(dashboardService.getAdminDashboard());
    }

    // ==================== 组织审核 ====================

    @GetMapping("/organizations")
    public Result<List<Organization>> listOrganizations(@RequestParam(required = false, defaultValue = "0") Integer status) {
        List<Organization> list = organizationMapper.selectList(
                new LambdaQueryWrapper<Organization>()
                        .eq(Organization::getAuditStatus, status)
                        .orderByDesc(Organization::getCreateTime));
        return Result.success(list);
    }

    @PutMapping("/organizations/{id}/audit")
    public Result<Void> auditOrganization(@PathVariable Long id, @RequestParam Integer status) {
        Organization org = organizationMapper.selectById(id);
        if (org == null) {
            return Result.failure("组织不存在");
        }
        org.setAuditStatus(status);
        organizationMapper.updateById(org);

        if (status == 1) {
            User user = userMapper.selectById(org.getUserId());
            if (user != null) {
                user.setStatus(1);
                userMapper.updateById(user);
            }
        }
        String msg = status == 1 ? "审核通过" : "审核拒绝";
        return Result.success(msg, null);
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public Result<List<User>> listUsers() {
        List<User> list = userMapper.selectList(
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime));
        return Result.success(list);
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> toggleUserStatus(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.failure("用户不存在");
        }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return Result.success("用户状态已更新", null);
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.failure("用户不存在");
        }
        userMapper.deleteById(id);
        return Result.success("用户已删除", null);
    }

    // ==================== 活动管理 ====================

    @GetMapping("/activities")
    public Result<List<Activity>> listActivities(@RequestParam(required = false) Integer auditStatus) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<Activity>()
                .orderByDesc(Activity::getCreateTime);
        if (auditStatus != null) {
            wrapper.eq(Activity::getAuditStatus, auditStatus);
        }
        List<Activity> list = activityMapper.selectList(wrapper);
        return Result.success(list);
    }

    @DeleteMapping("/activities/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            return Result.failure("活动不存在");
        }
        activityMapper.deleteById(id);
        return Result.success("活动已删除", null);
    }

    @PutMapping("/activities/{id}/audit")
    public Result<Void> auditActivity(@PathVariable Long id, @RequestParam Integer auditStatus) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            return Result.failure("活动不存在");
        }
        activity.setAuditStatus(auditStatus);
        activityMapper.updateById(activity);
        String msg = auditStatus == 1 ? "活动审核通过" : "活动审核拒绝";
        return Result.success(msg, null);
    }

    // ==================== 公告管理 ====================

    @GetMapping("/notices")
    public Result<List<Notice>> listNotices() {
        List<Notice> list = noticeMapper.selectList(
                new LambdaQueryWrapper<Notice>().orderByDesc(Notice::getPublishTime));
        return Result.success(list);
    }

    @PostMapping("/notices")
    public Result<Notice> createNotice(@RequestBody Notice notice) {
        notice.setPublishTime(LocalDateTime.now());
        notice.setStatus(1);
        noticeMapper.insert(notice);
        return Result.success("公告发布成功", notice);
    }

    @PutMapping("/notices/{id}")
    public Result<Notice> updateNotice(@PathVariable Long id, @RequestBody Notice notice) {
        Notice existing = noticeMapper.selectById(id);
        if (existing == null) {
            return Result.failure("公告不存在");
        }
        notice.setId(id);
        noticeMapper.updateById(notice);
        return Result.success("公告已更新", noticeMapper.selectById(id));
    }

    @DeleteMapping("/notices/{id}")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return Result.failure("公告不存在");
        }
        noticeMapper.deleteById(id);
        return Result.success("公告已删除", null);
    }

    // ==================== 工时申诉审核 ====================

    @GetMapping("/appeals")
    public Result<List<WorkHourAppeal>> listAppeals() {
        List<WorkHourAppeal> list = workHourAppealMapper.selectList(
                new LambdaQueryWrapper<WorkHourAppeal>().orderByDesc(WorkHourAppeal::getCreateTime));
        return Result.success(list);
    }

    @PutMapping("/appeals/{id}/audit")
    public Result<Void> auditAppeal(@PathVariable Long id, @RequestParam Integer status,
                                     @RequestParam(required = false) String remark) {
        WorkHourAppeal appeal = workHourAppealMapper.selectById(id);
        if (appeal == null) {
            return Result.failure("申诉记录不存在");
        }
        appeal.setStatus(status);
        appeal.setAuditRemark(remark);
        workHourAppealMapper.updateById(appeal);

        if (status == 1) {
            AttendanceRecord record = attendanceRecordMapper.selectById(appeal.getAttendanceId());
            if (record != null) {
                record.setAbnormalFlag(0);
                attendanceRecordMapper.updateById(record);
            }
        }
        String msg = status == 1 ? "申诉已通过" : "申诉已拒绝";
        return Result.success(msg, null);
    }

    // ==================== 反馈管理 ====================

    @GetMapping("/feedbacks")
    public Result<List<Feedback>> listFeedbacks(@RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<Feedback>()
                .orderByDesc(Feedback::getCreateTime);
        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        List<Feedback> list = feedbackMapper.selectList(wrapper);
        return Result.success(list);
    }

    @PutMapping("/feedbacks/{id}/reply")
    public Result<Void> replyFeedback(@PathVariable Long id, @RequestParam String reply) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return Result.failure("反馈记录不存在");
        }
        feedback.setReply(reply);
        feedback.setStatus(1);
        feedbackMapper.updateById(feedback);
        return Result.success("回复成功", null);
    }

    // ==================== 轮播图管理 ====================

    @GetMapping("/banners")
    public Result<List<Banner>> listBanners() {
        List<Banner> list = bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSortOrder));
        return Result.success(list);
    }

    @PostMapping("/banners")
    public Result<Banner> createBanner(@RequestBody Banner banner) {
        banner.setCreateTime(LocalDateTime.now());
        banner.setStatus(1);
        bannerMapper.insert(banner);
        return Result.success("轮播图添加成功", banner);
    }

    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.success("轮播图已删除", null);
    }
}
