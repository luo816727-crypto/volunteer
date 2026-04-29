import request from "./request";

// Auth
export const loginApi = (data) => request.post("/auth/login", data);
export const registerApi = (data) => request.post("/auth/register", data);

// Admin Dashboard
export const dashboardApi = () => request.get("/dashboard/admin");

// Activities (admin/org)
export const activityListApi = () => request.get("/activities");
export const activityCreateApi = (data) => request.post("/activities", data);

// Notices (admin/org)
export const noticeListApi = () => request.get("/notices");
export const noticeCreateApi = (data) => request.post("/notices", data);

// Organizations (admin)
export const organizationAuditApi = () => request.get("/organizations/pending");
export const organizationApproveApi = (id) => request.post("/organizations/approve", null, { params: { id } });
export const organizationRejectApi = (id) => request.post("/organizations/reject", null, { params: { id } });

// Work Hours (admin/org)
export const workHourAppealApi = () => request.get("/work-hours/appeals");
export const workHourAppealApproveApi = (id) => request.post("/work-hours/appeals/approve", null, { params: { id } });
export const workHourAppealRejectApi = (id, remark) => request.post("/work-hours/appeals/reject", null, { params: { id, remark } });

// Volunteer Portal
export const volunteerDashboardApi = (volunteerId) => request.get("/volunteer/dashboard", { params: { volunteerId } });
export const volunteerActivitiesApi = (volunteerId, category, keyword) => request.get("/volunteer/activities", { params: { volunteerId, category, keyword } });
export const volunteerApplyApi = (data) => request.post("/volunteer/activities/apply", data);
export const volunteerApplicationsApi = (volunteerId) => request.get("/volunteer/applications", { params: { volunteerId } });
export const volunteerWorkHoursApi = (volunteerId) => request.get("/volunteer/work-hours", { params: { volunteerId } });
export const volunteerSignInApi = (activityId, volunteerId) => request.post("/volunteer/work-hours/sign-in", null, { params: { activityId, volunteerId } });
export const volunteerSignOutApi = (activityId, volunteerId) => request.post("/volunteer/work-hours/sign-out", null, { params: { activityId, volunteerId } });
export const volunteerAppealApi = (attendanceId, volunteerId, reason) => request.post("/volunteer/work-hours/appeal", null, { params: { attendanceId, volunteerId, reason } });
export const volunteerNoticesApi = () => request.get("/volunteer/notices");
export const volunteerProfileApi = (volunteerId) => request.get("/volunteer/profile", { params: { volunteerId } });
export const volunteerUpdateProfileApi = (data) => request.post("/volunteer/profile/update", data);

// Org Portal
export const orgDashboardApi = (userId) => request.get("/org/dashboard", { params: { userId } });
export const orgActivitiesApi = (userId) => request.get("/org/activities", { params: { userId } });
export const orgCreateActivityApi = (userId, data) => request.post("/org/activities", data, { params: { userId } });
export const orgUpdateActivityApi = (id, userId, data) => request.put(`/org/activities/${id}`, data, { params: { userId } });
export const orgDeleteActivityApi = (id, userId) => request.delete(`/org/activities/${id}`, { params: { userId } });
export const orgToggleActivityStatusApi = (id, userId) => request.put(`/org/activities/${id}/status`, null, { params: { userId } });
export const orgApplicationsApi = (userId, activityId) => request.get("/org/applications", { params: { userId, activityId } });
export const orgReviewApplicationApi = (id, userId, data) => request.put(`/org/applications/${id}/audit`, data, { params: { userId } });
export const orgAttendancesApi = (userId, activityId) => request.get("/org/attendances", { params: { userId, activityId } });
export const orgModifyAttendanceHoursApi = (id, userId, hours) => request.put(`/org/attendances/${id}/hours`, { hours }, { params: { userId } });
export const orgManualSignApi = (userId, data) => request.post("/org/attendances/manual-sign", data, { params: { userId } });
export const orgAppealsApi = (userId) => request.get("/org/appeals", { params: { userId } });
export const orgReviewAppealApi = (id, userId, data) => request.put(`/org/appeals/${id}/audit`, data, { params: { userId } });
export const orgStatisticsApi = (userId) => request.get("/org/statistics", { params: { userId } });

// Admin Portal
export const adminDashboardApi = () => request.get("/admin/dashboard");
export const adminOrganizationsApi = (status) => request.get("/admin/organizations", { params: { status } });
export const adminAuditOrganizationApi = (id, status) => request.put(`/admin/organizations/${id}/audit`, null, { params: { status } });
export const adminUsersApi = () => request.get("/admin/users");
export const adminToggleUserStatusApi = (id) => request.put(`/admin/users/${id}/status`);
export const adminDeleteUserApi = (id) => request.delete(`/admin/users/${id}`);
export const adminActivitiesApi = (params) => request.get("/admin/activities", { params });
export const adminDeleteActivityApi = (id) => request.delete(`/admin/activities/${id}`);
export const adminAuditActivityApi = (id, auditStatus) => request.put(`/admin/activities/${id}/audit`, null, { params: { auditStatus } });
export const adminNoticesApi = () => request.get("/admin/notices");
export const adminCreateNoticeApi = (data) => request.post("/admin/notices", data);
export const adminUpdateNoticeApi = (id, data) => request.put(`/admin/notices/${id}`, data);
export const adminDeleteNoticeApi = (id) => request.delete(`/admin/notices/${id}`);
export const adminAppealsApi = () => request.get("/admin/appeals");
export const adminAuditAppealApi = (id, status, remark) => request.put(`/admin/appeals/${id}/audit`, null, { params: { status, remark } });

// Admin feedback
export const adminFeedbackListApi = (status) => request.get("/admin/feedbacks", { params: status !== null ? { status } : {} });
export const adminFeedbackReplyApi = (id, reply) => request.put(`/admin/feedbacks/${id}/reply`, null, { params: { reply } });

// Public (no auth required)
export const publicBannersApi = () => request.get("/public/banners");
export const publicActivitiesApi = (params) => request.get("/public/activities", { params });
export const publicNoticesApi = () => request.get("/public/notices");
export const publicStatsApi = () => request.get("/public/stats");
export const publicFeedbackApi = (data) => request.post("/public/feedback", data);
