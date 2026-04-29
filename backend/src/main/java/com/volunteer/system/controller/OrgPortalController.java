package com.volunteer.system.controller;

import com.volunteer.system.common.result.Result;
import com.volunteer.system.dto.OrgActivityCreateDTO;
import com.volunteer.system.dto.OrgActivityUpdateDTO;
import com.volunteer.system.dto.OrgAppealReviewDTO;
import com.volunteer.system.dto.OrgAppReviewDTO;
import com.volunteer.system.dto.OrgManualSignDTO;
import com.volunteer.system.service.OrgPortalService;
import com.volunteer.system.vo.OrgActivityVO;
import com.volunteer.system.vo.OrgAppealVO;
import com.volunteer.system.vo.OrgApplicationVO;
import com.volunteer.system.vo.OrgAttendanceVO;
import com.volunteer.system.vo.OrgDashboardVO;
import com.volunteer.system.vo.OrgStatisticsVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/org")
@RequiredArgsConstructor
public class OrgPortalController {

    private final OrgPortalService orgPortalService;

    @GetMapping("/dashboard")
    public Result<OrgDashboardVO> getDashboard(@RequestParam Long userId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        return Result.success(orgPortalService.getDashboard(orgId));
    }

    // ---- Activity CRUD ----

    @GetMapping("/activities")
    public Result<List<OrgActivityVO>> listActivities(@RequestParam Long userId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        return Result.success(orgPortalService.listActivities(orgId));
    }

    @PostMapping("/activities")
    public Result<Void> createActivity(@RequestParam Long userId,
                                       @Valid @RequestBody OrgActivityCreateDTO dto) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        orgPortalService.createActivity(orgId, dto);
        return Result.success("活动创建成功", null);
    }

    @PutMapping("/activities/{id}")
    public Result<Void> updateActivity(@PathVariable Long id,
                                       @RequestParam Long userId,
                                       @RequestBody OrgActivityUpdateDTO dto) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        orgPortalService.updateActivity(id, orgId, dto);
        return Result.success("活动更新成功", null);
    }

    @DeleteMapping("/activities/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id,
                                       @RequestParam Long userId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        orgPortalService.deleteActivity(id, orgId);
        return Result.success("活动删除成功", null);
    }

    @PutMapping("/activities/{id}/status")
    public Result<Void> toggleActivityStatus(@PathVariable Long id,
                                             @RequestParam Long userId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        orgPortalService.toggleActivityStatus(id, orgId);
        return Result.success("状态更新成功", null);
    }

    // ---- Application Review ----

    @GetMapping("/applications")
    public Result<List<OrgApplicationVO>> listApplications(@RequestParam Long userId,
                                                           @RequestParam(required = false) Long activityId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        return Result.success(orgPortalService.listApplications(orgId, activityId));
    }

    @PutMapping("/applications/{id}/audit")
    public Result<Void> reviewApplication(@PathVariable Long id,
                                          @RequestParam Long userId,
                                          @RequestBody OrgAppReviewDTO dto) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        String auditMsg = dto.getAuditMsg();
        orgPortalService.reviewApplication(id, orgId, dto.getStatus(), auditMsg);
        return Result.success("审核完成", null);
    }

    // ---- Attendance ----

    @GetMapping("/attendances")
    public Result<List<OrgAttendanceVO>> listAttendances(@RequestParam Long userId,
                                                         @RequestParam(required = false) Long activityId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        return Result.success(orgPortalService.listAttendances(orgId, activityId));
    }

    @PutMapping("/attendances/{id}/hours")
    public Result<Void> modifyAttendanceHours(@PathVariable Long id,
                                              @RequestParam Long userId,
                                              @RequestBody Map<String, BigDecimal> body) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        orgPortalService.modifyAttendanceHours(id, orgId, body.get("hours"));
        return Result.success("工时更新成功", null);
    }

    @PostMapping("/attendances/manual-sign")
    public Result<Void> manualSign(@RequestParam Long userId,
                                   @Valid @RequestBody OrgManualSignDTO dto) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        orgPortalService.manualSign(orgId, dto);
        return Result.success("补签成功", null);
    }

    // ---- Appeal Review ----

    @GetMapping("/appeals")
    public Result<List<OrgAppealVO>> listAppeals(@RequestParam Long userId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        return Result.success(orgPortalService.listAppeals(orgId));
    }

    @PutMapping("/appeals/{id}/audit")
    public Result<Void> reviewAppeal(@PathVariable Long id,
                                     @RequestParam Long userId,
                                     @RequestBody OrgAppealReviewDTO dto) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        orgPortalService.reviewAppeal(id, orgId, dto.getStatus(), dto.getAuditRemark());
        return Result.success("申诉审核完成", null);
    }

    // ---- Statistics ----

    @GetMapping("/statistics")
    public Result<OrgStatisticsVO> getStatistics(@RequestParam Long userId) {
        Long orgId = orgPortalService.getOrganizationIdByUserId(userId);
        return Result.success(orgPortalService.getStatistics(orgId));
    }
}
