<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "../../stores/user";

const router = useRouter();
const userStore = useUserStore();

const sysInfo = ref({
  platformName: "微光志愿平台",
  version: "2.0.0",
  framework: "Spring Boot 3.3.5 + Vue 3",
  database: "MySQL 8.0",
});

const roleDescriptions = [
  { role: "志愿者", desc: "浏览活动、报名参与、签到签退、查看工时、提交申诉" },
  { role: "志愿组织", desc: "发布活动、审核报名、签到管理、工时审核、数据统计" },
  { role: "系统管理员", desc: "用户管理、组织审核、活动审核、公告管理、反馈处理" },
];
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">系统设置</p>
          <h3>平台配置</h3>
        </div>
      </div>

      <div class="dashboard-main-grid" style="grid-template-columns: 1fr 1fr;">
        <!-- 系统信息 -->
        <article class="panel-card" style="padding: 20px; border: 1px solid var(--line);">
          <h4 style="font-size: 15px; font-weight: 700; margin-bottom: 14px;">系统信息</h4>
          <div style="display: grid; gap: 10px;">
            <div class="info-row"><span class="info-label">平台名称</span><span class="info-value">{{ sysInfo.platformName }}</span></div>
            <div class="info-row"><span class="info-label">系统版本</span><span class="info-value">{{ sysInfo.version }}</span></div>
            <div class="info-row"><span class="info-label">技术栈</span><span class="info-value">{{ sysInfo.framework }}</span></div>
            <div class="info-row"><span class="info-label">数据库</span><span class="info-value">{{ sysInfo.database }}</span></div>
          </div>
        </article>

        <!-- 角色权限 -->
        <article class="panel-card" style="padding: 20px; border: 1px solid var(--line);">
          <h4 style="font-size: 15px; font-weight: 700; margin-bottom: 14px;">角色权限说明</h4>
          <div style="display: grid; gap: 14px;">
            <div v-for="item in roleDescriptions" :key="item.role" style="padding: 12px; border-radius: 10px; background: #f8f6f3;">
              <strong style="font-size: 14px; color: var(--teal-deep);">{{ item.role }}</strong>
              <p style="font-size: 13px; color: var(--muted); margin-top: 4px;">{{ item.desc }}</p>
            </div>
          </div>
        </article>
      </div>

      <!-- 演示账号 -->
      <article class="panel-card" style="margin-top: 16px; padding: 20px; border: 1px solid var(--line);">
        <h4 style="font-size: 15px; font-weight: 700; margin-bottom: 14px;">演示账号</h4>
        <div class="table-wrap">
          <table class="vol-table">
            <thead>
              <tr><th>角色</th><th>用户名</th><th>密码</th></tr>
            </thead>
            <tbody>
              <tr><td>志愿者</td><td>volunteer01</td><td>123456</td></tr>
              <tr><td>志愿组织</td><td>org001</td><td>123456</td></tr>
              <tr><td>管理员</td><td>admin01</td><td>123456</td></tr>
            </tbody>
          </table>
        </div>
      </article>
    </div>
  </div>
</template>
