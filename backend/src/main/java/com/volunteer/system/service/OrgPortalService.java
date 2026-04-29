package com.volunteer.system.service;

import com.volunteer.system.dto.OrgActivityCreateDTO;
import com.volunteer.system.dto.OrgActivityUpdateDTO;
import com.volunteer.system.dto.OrgManualSignDTO;
import com.volunteer.system.vo.OrgActivityVO;
import com.volunteer.system.vo.OrgAppealVO;
import com.volunteer.system.vo.OrgApplicationVO;
import com.volunteer.system.vo.OrgAttendanceVO;
import com.volunteer.system.vo.OrgDashboardVO;
import com.volunteer.system.vo.OrgStatisticsVO;

import java.math.BigDecimal;
import java.util.List;

public interface OrgPortalService {

    Long getOrganizationIdByUserId(Long userId);

    OrgDashboardVO getDashboard(Long orgId);

    void createActivity(Long orgId, OrgActivityCreateDTO dto);

    void updateActivity(Long activityId, Long orgId, OrgActivityUpdateDTO dto);

    void deleteActivity(Long activityId, Long orgId);

    void toggleActivityStatus(Long activityId, Long orgId);

    List<OrgActivityVO> listActivities(Long orgId);

    List<OrgApplicationVO> listApplications(Long orgId, Long activityId);

    void reviewApplication(Long applicationId, Long orgId, Integer status, String auditMsg);

    List<OrgAttendanceVO> listAttendances(Long orgId, Long activityId);

    void modifyAttendanceHours(Long attendanceId, Long orgId, BigDecimal hours);

    void manualSign(Long orgId, OrgManualSignDTO dto);

    List<OrgAppealVO> listAppeals(Long orgId);

    void reviewAppeal(Long appealId, Long orgId, Integer status, String remark);

    OrgStatisticsVO getStatistics(Long orgId);
}
