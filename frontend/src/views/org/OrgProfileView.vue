<script setup>
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "../../stores/user";
import { orgDashboardApi } from "../../api/modules";

const router = useRouter();
const userStore = useUserStore();
const loading = ref(true);

const orgInfo = ref({
  name: userStore.realName || "我的组织",
  contactName: "",
  contactPhone: userStore.phone || "",
  email: userStore.email || "",
  totalActivities: 0,
  publishedActivities: 0,
  totalApplications: 0,
  totalServiceHours: "0",
  totalAttendances: 0,
});

onMounted(async () => {
  try {
    const { data } = await orgDashboardApi(userStore.userId);
    orgInfo.value = { ...orgInfo.value, ...data.data };
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
});

const userAvatar = computed(() => (userStore.realName || userStore.username || "?").charAt(0).toUpperCase());
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <!-- 组织信息头 -->
    <section class="panel-card">
      <div class="org-header">
        <div class="org-avatar">{{ userAvatar }}</div>
        <div class="org-info">
          <h3>{{ orgInfo.name }}</h3>
          <p style="color: var(--muted); font-size: 14px;">志愿组织</p>
          <div class="org-contact" v-if="orgInfo.contactName || orgInfo.contactPhone">
            <span v-if="orgInfo.contactName">联系人：{{ orgInfo.contactName }}</span>
            <span v-if="orgInfo.contactPhone">电话：{{ orgInfo.contactPhone }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 核心数据 -->
    <section class="dashboard-main-grid" style="grid-template-columns: repeat(4, 1fr);">
      <article class="panel-card" style="text-align: center; padding: 20px;">
        <p class="mini-label">活动总数</p>
        <h2 style="font-size: 28px; font-weight: 800; color: var(--teal-deep);">{{ orgInfo.totalActivities }}</h2>
      </article>
      <article class="panel-card" style="text-align: center; padding: 20px;">
        <p class="mini-label">已发布</p>
        <h2 style="font-size: 28px; font-weight: 800; color: var(--teal-deep);">{{ orgInfo.publishedActivities }}</h2>
      </article>
      <article class="panel-card" style="text-align: center; padding: 20px;">
        <p class="mini-label">报名总数</p>
        <h2 style="font-size: 28px; font-weight: 800; color: var(--teal-deep);">{{ orgInfo.totalApplications }}</h2>
      </article>
      <article class="panel-card" style="text-align: center; padding: 20px;">
        <p class="mini-label">累计工时</p>
        <h2 style="font-size: 28px; font-weight: 800; color: var(--teal-deep);">{{ orgInfo.totalServiceHours }}h</h2>
      </article>
    </section>

    <!-- 管理入口 -->
    <section class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">快捷管理</p>
          <h3>功能入口</h3>
        </div>
      </div>
      <div class="quick-grid">
        <button class="quick-card" @click="router.push('/org/activities')">
          <span class="quick-icon">📋</span>
          <span>活动管理</span>
        </button>
        <button class="quick-card" @click="router.push('/org/applications')">
          <span class="quick-icon">📝</span>
          <span>报名审核</span>
        </button>
        <button class="quick-card" @click="router.push('/org/attendance')">
          <span class="quick-icon">✅</span>
          <span>签到管理</span>
        </button>
        <button class="quick-card" @click="router.push('/org/appeals')">
          <span class="quick-icon">⏱</span>
          <span>工时审核</span>
        </button>
        <button class="quick-card" @click="router.push('/org/stats')">
          <span class="quick-icon">📈</span>
          <span>数据统计</span>
        </button>
      </div>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>

<style scoped>
.org-header {
  display: flex;
  align-items: center;
  gap: 20px;
}
.org-avatar {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  font-size: 26px;
  font-weight: 700;
  color: var(--teal-deep);
  background: linear-gradient(135deg, #f8c26e 0%, #fff1d6 100%);
  flex-shrink: 0;
}
.org-info h3 {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 4px;
}
.org-contact {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  font-size: 13px;
  color: var(--muted);
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  margin-top: 8px;
}
.quick-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 12px;
  border-radius: 14px;
  background: rgba(30,111,103,0.04);
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
  transition: all 0.2s;
  cursor: pointer;
}
.quick-card:hover {
  background: rgba(30,111,103,0.1);
  transform: translateY(-2px);
}
.quick-icon {
  font-size: 24px;
}
@media (max-width: 640px) {
  .quick-grid { grid-template-columns: repeat(3, 1fr); }
}
</style>
