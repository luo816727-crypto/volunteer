package com.volunteer.system.service;

import com.volunteer.system.dto.VolunteerActivityApplyDTO;
import com.volunteer.system.vo.VolunteerActivityVO;
import com.volunteer.system.vo.VolunteerApplicationVO;
import com.volunteer.system.vo.VolunteerDashboardVO;
import com.volunteer.system.vo.VolunteerNoticeVO;
import com.volunteer.system.vo.VolunteerProfileVO;
import com.volunteer.system.vo.VolunteerWorkHourVO;

import java.util.List;
import java.util.Map;

public interface VolunteerPortalService {

    VolunteerDashboardVO getDashboard(Long volunteerId);

    List<VolunteerActivityVO> listActivities(Long volunteerId, String category, String keyword);

    Map<String, Object> applyActivity(VolunteerActivityApplyDTO dto);

    List<VolunteerApplicationVO> listApplications(Long volunteerId);

    List<VolunteerWorkHourVO> listWorkHours(Long volunteerId);

    void signIn(Long activityId, Long volunteerId);

    void signOut(Long activityId, Long volunteerId);

    void submitAppeal(Long attendanceId, Long volunteerId, String reason);

    List<VolunteerNoticeVO> listNotices();

    VolunteerProfileVO getProfile(Long volunteerId);

    void updateProfile(Long userId, String phone, String email);
}
