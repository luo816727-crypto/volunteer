<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { orgActivitiesApi, orgAttendancesApi, orgModifyAttendanceHoursApi, orgManualSignApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const activities = ref([]);
const records = ref([]);
const selectedActivityId = ref(null);
const showManualSign = ref(false);
const submitting = ref(false);

const signForm = ref({
  activityId: "", volunteerId: "",
  signInTime: "", signOutTime: "", actualHours: 0
});

const loadActivities = async () => {
  try {
    const { data } = await orgActivitiesApi(userStore.userId);
    activities.value = data.data || [];
  } catch (error) {
    console.error("Failed to load activities", error);
  }
};

const loadRecords = async () => {
  try {
    const { data } = await orgAttendancesApi(userStore.userId, selectedActivityId.value);
    records.value = data.data || [];
  } catch (error) {
    console.error("Failed to load attendances", error);
  }
};

onMounted(async () => {
  await loadActivities();
  await loadRecords();
  loading.value = false;
});

const filterByActivity = async () => {
  await loadRecords();
};

const modifyHours = async (id) => {
  const hours = prompt("请输入工时：");
  if (!hours || isNaN(Number(hours))) return;
  try {
    await orgModifyAttendanceHoursApi(id, userStore.userId, Number(hours));
    await loadRecords();
  } catch (error) {
    alert(error?.response?.data?.message || "操作失败");
  }
};

const openManualSign = () => {
  signForm.value = { activityId: "", volunteerId: "", signInTime: "", signOutTime: "", actualHours: 0 };
  showManualSign.value = true;
};

const submitManualSign = async () => {
  submitting.value = true;
  try {
    await orgManualSignApi(userStore.userId, signForm.value);
    showManualSign.value = false;
    await loadRecords();
  } catch (error) {
    alert(error?.response?.data?.message || "补签失败");
  } finally {
    submitting.value = false;
  }
};

const formatTime = (time) => {
  if (!time) return "-";
  const d = new Date(time);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <section class="panel-card" style="padding: 16px 20px;">
      <div style="display: flex; gap: 12px; align-items: center;">
        <span style="font-size: 14px; color: var(--muted);">选择活动：</span>
        <select v-model="selectedActivityId" @change="filterByActivity" style="flex:1; padding: 8px 14px; border: 1px solid var(--line); border-radius: 10px; font-size: 14px; background: #fff; max-width: 300px;">
          <option :value="null">全部活动</option>
          <option v-for="a in activities" :key="a.id" :value="a.id">{{ a.title }}</option>
        </select>
        <button class="primary-button" style="padding: 8px 18px; font-size: 14px; margin-left: auto;" @click="openManualSign">补签</button>
      </div>
    </section>

    <section class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">签到管理</p>
          <h3>签到记录 ({{ records.length }})</h3>
        </div>
      </div>

      <div class="record-table" v-if="records.length > 0">
        <div class="record-table-head">
          <span>志愿者</span>
          <span>活动</span>
          <span>签到</span>
          <span>签退</span>
          <span>工时</span>
          <span>状态</span>
          <span>操作</span>
        </div>
        <div v-for="item in records" :key="item.id" class="record-table-row" style="padding: 12px 16px;">
          <strong>{{ item.volunteerName }}</strong>
          <span style="font-size: 13px;">{{ item.activityTitle }}</span>
          <span style="font-size: 12px;">{{ formatTime(item.signInTime) }}</span>
          <span style="font-size: 12px;">{{ formatTime(item.signOutTime) }}</span>
          <span>{{ item.actualHours || 0 }}h</span>
          <span>
            <span class="soft-tag" :style="{
              background: item.abnormalFlag === 1 ? 'var(--coral)' : 'var(--teal)',
              color: '#fff'
            }" style="padding: 2px 8px; border-radius: 6px; font-size: 12px;">
              {{ item.abnormalFlag === 1 ? "异常" : "正常" }}
            </span>
          </span>
          <span>
            <button class="text-button" style="font-size: 12px;" @click="modifyHours(item.id)">改工时</button>
          </span>
        </div>
      </div>
      <div v-else style="padding: 30px; text-align: center; color: var(--muted);">
        <p>暂无签到记录</p>
      </div>
    </section>

    <!-- Manual Sign Modal -->
    <div v-if="showManualSign" class="modal-overlay" @click.self="showManualSign = false">
      <div class="modal-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">补签</p>
            <h3>手动补签</h3>
          </div>
          <button class="text-button" @click="showManualSign = false">✕</button>
        </div>
        <div style="display: grid; gap: 14px; margin-top: 12px;">
          <label class="compact-field">
            <span>活动</span>
            <select v-model="signForm.activityId">
              <option value="">请选择</option>
              <option v-for="a in activities" :key="a.id" :value="a.id">{{ a.title }}</option>
            </select>
          </label>
          <label class="compact-field">
            <span>志愿者ID</span>
            <input v-model.number="signForm.volunteerId" type="number" placeholder="输入志愿者用户ID" />
          </label>
          <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
            <label class="compact-field">
              <span>签到时间</span>
              <input v-model="signForm.signInTime" type="datetime-local" />
            </label>
            <label class="compact-field">
              <span>签退时间</span>
              <input v-model="signForm.signOutTime" type="datetime-local" />
            </label>
          </div>
          <label class="compact-field">
            <span>实际工时</span>
            <input v-model.number="signForm.actualHours" type="number" step="0.5" placeholder="如 3.0" />
          </label>
          <div style="display: flex; gap: 10px; margin-top: 4px;">
            <button class="primary-button" :disabled="submitting" @click="submitManualSign" style="flex:1;">
              {{ submitting ? "提交中..." : "确认补签" }}
            </button>
            <button class="ghost-button" @click="showManualSign = false">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.3);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-card {
  background: #fff; border-radius: 20px; padding: 24px;
  width: 480px; max-width: 90vw; max-height: 85vh; overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15);
}
.compact-field select,
.compact-field textarea {
  width: 100%; padding: 10px 14px; border: 1px solid var(--line);
  border-radius: 12px; font-size: 14px; background: rgba(255,255,255,0.6);
  font-family: inherit; box-sizing: border-box;
}
</style>
