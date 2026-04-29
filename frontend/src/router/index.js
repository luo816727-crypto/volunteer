import { createRouter, createWebHistory } from "vue-router";
import LoginView from "../views/auth/LoginView.vue";
import MainLayout from "../layout/MainLayout.vue";
import OrgLayout from "../layout/OrgLayout.vue";
import AdminLayout from "../layout/AdminLayout.vue";
import HomeView from "../views/home/HomeView.vue";
import RecruitView from "../views/recruit/RecruitView.vue";
import DashboardView from "../views/dashboard/DashboardView.vue";
import ActivityListView from "../views/activity/ActivityListView.vue";
import ApplicationRecordView from "../views/application/ApplicationRecordView.vue";
import NoticeListView from "../views/notice/NoticeListView.vue";
import WorkHourView from "../views/workhour/WorkHourView.vue";
import VolunteerProfileView from "../views/profile/VolunteerProfileView.vue";
import OrgDashboardView from "../views/org/OrgDashboardView.vue";
import OrgActivityManageView from "../views/org/OrgActivityManageView.vue";
import OrgApplicationReviewView from "../views/org/OrgApplicationReviewView.vue";
import OrgAttendanceView from "../views/org/OrgAttendanceView.vue";
import OrgAppealView from "../views/org/OrgAppealView.vue";
import OrgStatsView from "../views/org/OrgStatsView.vue";
import OrgProfileView from "../views/org/OrgProfileView.vue";
import OrgNoticeView from "../views/org/OrgNoticeView.vue";
import OrgFeedbackView from "../views/org/OrgFeedbackView.vue";
import AdminDashboardView from "../views/admin/AdminDashboardView.vue";
import AdminOrganizationView from "../views/admin/AdminOrganizationView.vue";
import AdminUserView from "../views/admin/AdminUserView.vue";
import AdminActivityView from "../views/admin/AdminActivityView.vue";
import AdminNoticeView from "../views/admin/AdminNoticeView.vue";
import AdminAppealView from "../views/admin/AdminAppealView.vue";
import AdminFeedbackView from "../views/admin/AdminFeedbackView.vue";
import AdminSettingsView from "../views/admin/AdminSettingsView.vue";

const routes = [
  { path: "/login", component: LoginView, meta: { title: "登录" } },

  // ==================== 公开页面 ====================
  {
    path: "/",
    component: MainLayout,
    children: [
      { path: "", component: HomeView, meta: { title: "首页" } },
      { path: "activities", component: ActivityListView, meta: { title: "发现活动" } },
      { path: "recruit", component: RecruitView, meta: { title: "志愿者招募" } },
      { path: "notices", component: NoticeListView, meta: { title: "平台公告" } },

      // 志愿者页面
      { path: "dashboard", component: DashboardView, meta: { title: "志愿者首页", role: "VOLUNTEER" } },
      { path: "applications", component: ApplicationRecordView, meta: { title: "我的报名", role: "VOLUNTEER" } },
      { path: "work-hours", component: WorkHourView, meta: { title: "我的工时", role: "VOLUNTEER" } },
      { path: "profile", component: VolunteerProfileView, meta: { title: "个人中心", role: "VOLUNTEER" } },
    ]
  },

  // ==================== 组织管理门户 ====================
  {
    path: "/org",
    component: OrgLayout,
    children: [
      { path: "dashboard", component: OrgDashboardView, meta: { title: "数据概览", role: "ORGANIZATION" } },
      { path: "activities", component: OrgActivityManageView, meta: { title: "活动管理", role: "ORGANIZATION" } },
      { path: "applications", component: OrgApplicationReviewView, meta: { title: "报名审核", role: "ORGANIZATION" } },
      { path: "attendance", component: OrgAttendanceView, meta: { title: "签到管理", role: "ORGANIZATION" } },
      { path: "appeals", component: OrgAppealView, meta: { title: "工时审核", role: "ORGANIZATION" } },
      { path: "stats", component: OrgStatsView, meta: { title: "数据统计", role: "ORGANIZATION" } },
      { path: "profile", component: OrgProfileView, meta: { title: "个人中心", role: "ORGANIZATION" } },
      { path: "notices", component: OrgNoticeView, meta: { title: "平台公告", role: "ORGANIZATION" } },
      { path: "feedback", component: OrgFeedbackView, meta: { title: "意见反馈", role: "ORGANIZATION" } },
    ]
  },

  // ==================== 系统管理员后台 ====================
  {
    path: "/admin",
    component: AdminLayout,
    children: [
      { path: "dashboard", component: AdminDashboardView, meta: { title: "数据统计", role: "ADMIN" } },
      { path: "users", component: AdminUserView, meta: { title: "用户管理", role: "ADMIN" } },
      { path: "organizations", component: AdminOrganizationView, meta: { title: "组织管理", role: "ADMIN" } },
      { path: "activities", component: AdminActivityView, meta: { title: "活动审核", role: "ADMIN" } },
      { path: "notices", component: AdminNoticeView, meta: { title: "公告管理", role: "ADMIN" } },
      { path: "appeals", component: AdminAppealView, meta: { title: "申诉审核", role: "ADMIN" } },
      { path: "feedback", component: AdminFeedbackView, meta: { title: "反馈处理", role: "ADMIN" } },
      { path: "settings", component: AdminSettingsView, meta: { title: "系统设置", role: "ADMIN" } },
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

/** 角色对应的默认首页 */
const roleHome = { VOLUNTEER: "/dashboard", ORGANIZATION: "/org/dashboard", ADMIN: "/admin/dashboard" };

router.beforeEach((to) => {
  const token = localStorage.getItem("volunteer-token");
  const role = localStorage.getItem("volunteer-role") || "VOLUNTEER";

  if (to.path === "/login" && token) {
    return roleHome[role] || "/dashboard";
  }

  if (to.meta.role) {
    if (!token) return "/login";
    if (to.meta.role !== role) return roleHome[role] || "/";
    return true;
  }

  return true;
});

export default router;
