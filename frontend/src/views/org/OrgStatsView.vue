<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { orgStatisticsApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const stats = ref(null);

onMounted(async () => {
  try {
    const { data } = await orgStatisticsApi(userStore.userId);
    stats.value = data.data;
  } catch (error) {
    console.error("Failed to load statistics", error);
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="page-stack" v-if="!loading && stats">
    <section class="mini-stats-row">
      <article class="mini-stat-card">
        <span>活动数</span>
        <strong>{{ stats.totalActivities }}</strong>
      </article>
      <article class="mini-stat-card">
        <span>报名总数</span>
        <strong>{{ stats.totalApplications }}</strong>
      </article>
      <article class="mini-stat-card">
        <span>已通过</span>
        <strong>{{ stats.totalApproved }}</strong>
      </article>
      <article class="mini-stat-card">
        <span>总工时</span>
        <strong>{{ stats.totalServiceHours }}h</strong>
      </article>
    </section>

    <section class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">活动明细</p>
          <h3>逐活动统计</h3>
        </div>
      </div>

      <div class="record-table" v-if="stats.activityStats && stats.activityStats.length > 0">
        <div class="record-table-head">
          <span>活动名称</span>
          <span>报名数</span>
          <span>已通过</span>
          <span>签到数</span>
          <span>总工时</span>
        </div>
        <div v-for="item in stats.activityStats" :key="item.activityId" class="record-table-row" style="padding: 12px 16px;">
          <strong>{{ item.activityTitle }}</strong>
          <span>{{ item.applicantCount }}</span>
          <span>{{ item.approvedCount }}</span>
          <span>{{ item.attendeeCount }}</span>
          <span>{{ item.totalHours }}h</span>
        </div>
      </div>
      <div v-else style="padding: 30px; text-align: center; color: var(--muted);">
        <p>暂无数据</p>
      </div>
    </section>

    <section class="dashboard-main-grid" style="grid-template-columns: 1fr 1fr 1fr;">
      <div style="padding: 20px; border-radius: 16px; background: rgba(237,245,248,0.6); text-align: center;">
        <strong style="font-size: 28px;">{{ stats.totalActivities }}</strong>
        <p style="color: var(--muted); font-size: 13px; margin-top: 4px;">活动总数</p>
      </div>
      <div style="padding: 20px; border-radius: 16px; background: rgba(237,245,248,0.6); text-align: center;">
        <strong style="font-size: 28px;">{{ stats.totalAttendances }}</strong>
        <p style="color: var(--muted); font-size: 13px; margin-top: 4px;">签到总人次</p>
      </div>
      <div style="padding: 20px; border-radius: 16px; background: rgba(237,245,248,0.6); text-align: center;">
        <strong style="font-size: 28px;">{{ stats.totalServiceHours }}h</strong>
        <p style="color: var(--muted); font-size: 13px; margin-top: 4px;">累计服务</p>
      </div>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>{{ loading ? "加载中..." : "暂无数据" }}</p>
  </div>
</template>
