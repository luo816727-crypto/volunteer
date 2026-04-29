<script setup>
import { ref, onMounted } from "vue";
import { adminDashboardApi } from "../../api/modules";

const stats = ref({
  totalUsers: 0,
  totalOrganizations: 0,
  totalActivities: 0,
  totalServiceHours: 0,
  pendingOrganizations: 0,
  pendingAppeals: 0
});
const loading = ref(true);

onMounted(async () => {
  try {
    const { data } = await adminDashboardApi();
    stats.value = data.data;
  } catch (e) {
    console.error("Failed to load dashboard", e);
  } finally {
    loading.value = false;
  }
});

const cards = [
  { label: "注册用户", value: "totalUsers", color: "#f8c26e", icon: "👥" },
  { label: "已认证组织", value: "totalOrganizations", color: "#6ec8a0", icon: "🏛" },
  { label: "发布活动", value: "totalActivities", color: "#7ab8e8", icon: "📋" },
  { label: "待审核组织", value: "pendingOrganizations", color: "#ef7a52", icon: "⏳" },
  { label: "待处理申诉", value: "pendingAppeals", color: "#b088e0", icon: "📨" },
];
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <!-- 欢迎 -->
    <section class="profile-hero">
      <div>
        <p class="mini-label">管理控制台</p>
        <h3>系统概览</h3>
        <span>欢迎回来，管理员</span>
      </div>
    </section>

    <!-- 统计卡片 -->
    <section class="dashboard-main-grid" style="grid-template-columns: repeat(3, 1fr);">
      <article
        v-for="card in cards"
        :key="card.value"
        class="panel-card"
        style="text-align: center; padding: 28px 20px;"
      >
        <div style="font-size: 32px; margin-bottom: 8px;">{{ card.icon }}</div>
        <p class="mini-label" style="margin-bottom: 4px;">{{ card.label }}</p>
        <h2 style="font-size: 36px; font-weight: 800; color: var(--text);">
          {{ stats[card.value] ?? 0 }}
        </h2>
      </article>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>
