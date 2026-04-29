<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { orgDashboardApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const stats = ref({
  totalActivities: 0, publishedActivities: 0,
  totalApplications: 0, pendingApplications: 0,
  totalAttendances: 0, totalServiceHours: "0",
  abnormalAttendances: 0, pendingAppeals: 0
});

onMounted(async () => {
  try {
    const { data } = await orgDashboardApi(userStore.userId);
    stats.value = data.data || stats.value;
  } catch (error) {
    console.error("Failed to load dashboard", error);
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <section class="mini-stats-row">
      <article class="mini-stat-card">
        <span>活动总数</span>
        <strong>{{ stats.totalActivities }}</strong>
      </article>
      <article class="mini-stat-card">
        <span>已发布</span>
        <strong>{{ stats.publishedActivities }}</strong>
      </article>
      <article class="mini-stat-card">
        <span>报名总数</span>
        <strong>{{ stats.totalApplications }}</strong>
      </article>
      <article class="mini-stat-card">
        <span>累计工时</span>
        <strong>{{ stats.totalServiceHours }}h</strong>
      </article>
    </section>

    <section class="dashboard-main-grid" style="grid-template-columns: 1fr 1fr;">
      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">待处理</p>
            <h3>审核任务</h3>
          </div>
        </div>
        <div style="display: grid; gap: 10px;">
          <div class="info-row">
            <span class="info-label">待审核报名</span>
            <span class="info-value" style="font-weight: 700;">{{ stats.pendingApplications }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">待审核申诉</span>
            <span class="info-value" style="font-weight: 700;">{{ stats.pendingAppeals }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">异常签到</span>
            <span class="info-value" style="font-weight: 700;">{{ stats.abnormalAttendances }}</span>
          </div>
        </div>
      </article>

      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">概览</p>
            <h3>签到统计</h3>
          </div>
        </div>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
          <div style="padding: 16px; border-radius: 14px; background: rgba(237,245,248,0.6);">
            <strong style="font-size: 24px;">{{ stats.totalAttendances }}</strong>
            <p style="color: var(--muted); font-size: 13px;">签到总人次</p>
          </div>
          <div style="padding: 16px; border-radius: 14px; background: rgba(237,245,248,0.6);">
            <strong style="font-size: 24px;">{{ stats.totalServiceHours }}h</strong>
            <p style="color: var(--muted); font-size: 13px;">累计服务</p>
          </div>
        </div>
      </article>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>
