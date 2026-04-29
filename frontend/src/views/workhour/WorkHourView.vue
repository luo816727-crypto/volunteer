<script setup>
import { ref, computed, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { volunteerWorkHoursApi, volunteerAppealApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const records = ref([]);

onMounted(async () => {
  try {
    const { data } = await volunteerWorkHoursApi(userStore.userId);
    records.value = data.data || [];
  } catch (error) {
    console.error("Failed to load work hours", error);
  } finally {
    loading.value = false;
  }
});

const totalHours = computed(() => {
  const sum = records.value.reduce((acc, r) => acc + parseFloat(r.actualHours || 0), 0);
  return sum.toFixed(1);
});

const abnormalCount = computed(() => records.value.filter((r) => r.abnormalFlag === 1).length);

const thisMonthHours = computed(() => {
  const now = new Date();
  return records.value
    .filter((r) => r.signInTime && new Date(r.signInTime).getMonth() === now.getMonth() && new Date(r.signInTime).getFullYear() === now.getFullYear())
    .reduce((acc, r) => acc + parseFloat(r.actualHours || 0), 0)
    .toFixed(1);
});

const submitAppeal = async (attendanceId) => {
  const reason = prompt("请输入申诉原因：");
  if (!reason) return;
  try {
    await volunteerAppealApi(attendanceId, userStore.userId, reason);
    const { data } = await volunteerWorkHoursApi(userStore.userId);
    records.value = data.data || [];
  } catch (error) {
    alert(error?.response?.data?.message || "提交失败");
  }
};

const formatTime = (time) => {
  if (!time) return "-";
  const d = new Date(time);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <section class="mini-stats-row">
      <article class="mini-stat-card">
        <span>本月工时</span>
        <strong>{{ thisMonthHours }}h</strong>
      </article>
      <article class="mini-stat-card">
        <span>累计工时</span>
        <strong>{{ totalHours }}h</strong>
      </article>
      <article class="mini-stat-card">
        <span>异常</span>
        <strong>{{ abnormalCount }}</strong>
      </article>
    </section>

    <section class="dashboard-main-grid">
      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">工时记录</p>
            <h3>服务结算</h3>
          </div>
        </div>
        <div class="story-list" v-if="records.length > 0">
          <div v-for="item in records" :key="item.attendanceId" class="hour-item" style="padding: 12px 16px;">
            <div>
              <strong>{{ item.activityTitle }}</strong>
              <p>{{ formatTime(item.signInTime) }}</p>
            </div>
            <div class="hour-item-right">
              <span>{{ item.actualHours }}h</span>
              <small :style="{ color: item.abnormalFlag === 1 ? 'var(--coral)' : 'var(--teal)' }">
                {{ item.abnormalFlag === 1 ? "异常" : "已结算" }}
              </small>
              <button v-if="item.abnormalFlag === 1" class="text-button" style="font-size: 12px;" @click="submitAppeal(item.attendanceId)">申诉</button>
            </div>
          </div>
        </div>
        <div v-else style="padding: 30px; text-align: center; color: var(--muted);">
          <p>暂无工时记录</p>
        </div>
      </article>

      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">申诉</p>
            <h3>工时申诉</h3>
          </div>
        </div>
        <p style="color: var(--muted); font-size: 14px; margin-bottom: 16px;">
          工时有误可提交申诉，由组织审核处理。
        </p>
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
          <div style="padding: 16px; border-radius: 14px; background: rgba(237,245,248,0.6);">
            <strong style="font-size: 24px;">{{ abnormalCount }}</strong>
            <p style="color: var(--muted); font-size: 13px;">异常记录</p>
          </div>
          <div style="padding: 16px; border-radius: 14px; background: rgba(237,245,248,0.6);">
            <strong style="font-size: 24px;">{{ records.length > 0 ? Math.round(records.filter(r => r.abnormalFlag !== 1).length / records.length * 100) : 100 }}%</strong>
            <p style="color: var(--muted); font-size: 13px;">正常结算</p>
          </div>
        </div>
      </article>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>
