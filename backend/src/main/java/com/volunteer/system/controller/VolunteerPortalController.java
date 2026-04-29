package com.volunteer.system.controller;

import com.volunteer.system.common.result.Result;
import com.volunteer.system.dto.VolunteerActivityApplyDTO;
import com.volunteer.system.service.VolunteerPortalService;
import com.volunteer.system.vo.VolunteerActivityVO;
import com.volunteer.system.vo.VolunteerApplicationVO;
import com.volunteer.system.vo.VolunteerDashboardVO;
import com.volunteer.system.vo.VolunteerNoticeVO;
import com.volunteer.system.vo.VolunteerProfileVO;
import com.volunteer.system.vo.VolunteerWorkHourVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/volunteer")
@RequiredArgsConstructor
public class VolunteerPortalController {

    private final VolunteerPortalService volunteerPortalService;

    @GetMapping("/dashboard")
    public Result<VolunteerDashboardVO> getDashboard(@RequestParam Long volunteerId) {
        return Result.success(volunteerPortalService.getDashboard(volunteerId));
    }

    @GetMapping("/activities")
    public Result<List<VolunteerActivityVO>> listActivities(@RequestParam Long volunteerId,
                                                            @RequestParam(required = false) String category,
                                                            @RequestParam(required = false) String keyword) {
        return Result.success(volunteerPortalService.listActivities(volunteerId, category, keyword));
    }

    @PostMapping("/activities/apply")
    public Result<Map<String, Object>> applyActivity(@Valid @RequestBody VolunteerActivityApplyDTO dto) {
        Map<String, Object> result = volunteerPortalService.applyActivity(dto);
        return Result.success("报名成功", result);
    }

    @GetMapping("/applications")
    public Result<List<VolunteerApplicationVO>> listApplications(@RequestParam Long volunteerId) {
        return Result.success(volunteerPortalService.listApplications(volunteerId));
    }

    @GetMapping("/work-hours")
    public Result<List<VolunteerWorkHourVO>> listWorkHours(@RequestParam Long volunteerId) {
        return Result.success(volunteerPortalService.listWorkHours(volunteerId));
    }

    @PostMapping("/work-hours/sign-in")
    public Result<Void> signIn(@RequestParam Long activityId, @RequestParam Long volunteerId) {
        volunteerPortalService.signIn(activityId, volunteerId);
        return Result.success("签到成功", null);
    }

    @PostMapping("/work-hours/sign-out")
    public Result<Void> signOut(@RequestParam Long activityId, @RequestParam Long volunteerId) {
        volunteerPortalService.signOut(activityId, volunteerId);
        return Result.success("签退成功", null);
    }

    @PostMapping("/work-hours/appeal")
    public Result<Void> submitAppeal(@RequestParam Long attendanceId, @RequestParam Long volunteerId,
                                     @RequestParam String reason) {
        volunteerPortalService.submitAppeal(attendanceId, volunteerId, reason);
        return Result.success("申诉已提交", null);
    }

    @GetMapping("/notices")
    public Result<List<VolunteerNoticeVO>> listNotices() {
        return Result.success(volunteerPortalService.listNotices());
    }

    @GetMapping("/profile")
    public Result<VolunteerProfileVO> getProfile(@RequestParam Long volunteerId) {
        return Result.success(volunteerPortalService.getProfile(volunteerId));
    }

    @PostMapping("/profile/update")
    public Result<Void> updateProfile(@RequestBody Map<String, String> body) {
        Long userId = Long.parseLong(body.get("userId"));
        String phone = body.get("phone");
        String email = body.get("email");
        volunteerPortalService.updateProfile(userId, phone, email);
        return Result.success("更新成功", null);
    }
}
