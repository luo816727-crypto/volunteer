<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "../../stores/user";
import { volunteerDashboardApi } from "../../api/modules";

const router = useRouter();
const userStore = useUserStore();

const dashboard = ref({
  stats: { monthlyApplications: 0, upcomingCount: 0, totalServiceHours: "0", completedActivities: 0, pendingAppeals: 0, signRate: 100 },
  upcomingActivities: [],
  growthMoments: []
});

const loading = ref(true);

onMounted(async () => {
  try {
    const { data } = await volunteerDashboardApi(userStore.userId);
    dashboard.value = data.data;
  } catch (error) {
    console.error("Failed to load dashboard", error);
  } finally {
    loading.value = false;
  }
});

const formatTime = (time) => {
  if (!time) return "";
  const d = new Date(time);
  return `${String(d.getMonth() + 1).padStart(2, "0")}.${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="dashboard-stack" v-if="!loading">
    <section class="stats-grid">
      <article class="glass-stat-card">
        <span>累计服务</span>
        <strong>{{ dashboard.stats.totalServiceHours }}h</strong>
        <p>{{ dashboard.stats.completedActivities }} 场活动</p>
      </article>
      <article class="glass-stat-card">
        <span>已完成</span>
        <strong>{{ dashboard.stats.completedActivities }}</strong>
        <p>签到率 {{ dashboard.stats.signRate }}%</p>
      </article>
      <article class="glass-stat-card">
        <span>待参加</span>
        <strong>{{ dashboard.stats.upcomingCount }}</strong>
      </article>
      <article class="glass-stat-card">
        <span>待申诉</span>
        <strong>{{ dashboard.stats.pendingAppeals }}</strong>
      </article>
    </section>

    <section class="dashboard-main-grid">
      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">即将开始</p>
            <h3>最近活动</h3>
          </div>
          <button class="text-button" @click="router.push('/activities')">全部</button>
        </div>
        <div class="timeline-list" v-if="dashboard.upcomingActivities.length > 0">
          <div v-for="item in dashboard.upcomingActivities" :key="item.activityId" class="timeline-item">
            <div class="timeline-dot"></div>
            <div class="timeline-content">
              <div class="timeline-top">
                <strong>{{ item.title }}</strong>
                <span class="soft-tag">{{ item.category }}</span>
              </div>
              <p>{{ formatTime(item.startTime) }}</p>
              <span>{{ item.location }}</span>
            </div>
          </div>
        </div>
        <div v-else style="padding: 20px 0; color: var(--muted);">
          <p>暂无即将开始的活动</p>
        </div>
      </article>

      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">成长动态</p>
            <h3>服务足迹</h3>
          </div>
        </div>
        <div class="story-list" v-if="dashboard.growthMoments.length > 0">
          <div v-for="item in dashboard.growthMoments" :key="item.title" class="story-item">
            <strong>{{ item.title }}</strong>
            <p>{{ item.description }}</p>
          </div>
        </div>
        <div v-else style="padding: 20px 0; color: var(--muted);">
          <p>暂无成长记录</p>
        </div>
      </article>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>
