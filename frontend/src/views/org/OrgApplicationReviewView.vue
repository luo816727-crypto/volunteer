<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { orgActivitiesApi, orgApplicationsApi, orgReviewApplicationApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const activities = ref([]);
const applications = ref([]);
const selectedActivityId = ref(null);

// 审核弹窗
const showReviewModal = ref(false);
const reviewTarget = ref(null);
const reviewAction = ref(1); // 1=通过 2=拒绝
const reviewMsg = ref("");

const loadActivities = async () => {
  try {
    const { data } = await orgActivitiesApi(userStore.userId);
    activities.value = data.data || [];
  } catch (error) {
    console.error("Failed to load activities", error);
  }
};

const loadApplications = async () => {
  try {
    const { data } = await orgApplicationsApi(userStore.userId, selectedActivityId.value);
    applications.value = data.data || [];
  } catch (error) {
    console.error("Failed to load applications", error);
  }
};

onMounted(async () => {
  await loadActivities();
  await loadApplications();
  loading.value = false;
});

const filterByActivity = async () => {
  await loadApplications();
};

const openReviewModal = (item, status) => {
  reviewTarget.value = item;
  reviewAction.value = status;
  reviewMsg.value = status === 1 ? "恭喜通过审核！请按时参加活动。" : "很抱歉，您的报名申请未通过审核。";
  showReviewModal.value = true;
};

const submitReview = async () => {
  if (!reviewTarget.value) return;
  try {
    await orgReviewApplicationApi(reviewTarget.value.id, userStore.userId, {
      status: reviewAction.value,
      auditMsg: reviewMsg.value
    });
    showReviewModal.value = false;
    await loadApplications();
  } catch (error) {
    alert(error?.response?.data?.message || "操作失败");
  }
};

const auditText = (status) => {
  const map = { 0: "待审核", 1: "已通过", 2: "已拒绝" };
  return map[status] || "未知";
};

const auditBadgeStyle = (status) => {
  if (status === 1) return "background: var(--teal); color: #fff;";
  if (status === 2) return "background: var(--coral); color: #fff;";
  return "background: var(--line); color: var(--muted);";
};

const formatTime = (time) => {
  if (!time) return "";
  return new Date(time).toLocaleString("zh-CN", { month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit" });
};

const cancelModal = () => {
  showReviewModal.value = false;
  reviewTarget.value = null;
};
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <!-- 活动筛选 -->
    <section class="panel-card" style="padding: 16px 20px;">
      <div style="display: flex; gap: 12px; align-items: center; flex-wrap: wrap;">
        <span style="font-size: 14px; color: var(--muted);">选择活动：</span>
        <select v-model="selectedActivityId" @change="filterByActivity" style="flex:1; padding: 8px 14px; border: 1px solid var(--line); border-radius: 10px; font-size: 14px; background: #fff; max-width: 300px;">
          <option :value="null">全部活动</option>
          <option v-for="a in activities" :key="a.id" :value="a.id">{{ a.title }}</option>
        </select>
      </div>
    </section>

    <!-- 报名记录 -->
    <section class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">报名审核</p>
          <h3>报名记录（{{ applications.length }}）</h3>
        </div>
      </div>

      <div class="record-table" v-if="applications.length > 0">
        <div class="record-table-head">
          <span>志愿者</span>
          <span>电话</span>
          <span>活动</span>
          <span>报名时间</span>
          <span>状态</span>
          <span>审核消息</span>
          <span>操作</span>
        </div>
        <div v-for="item in applications" :key="item.id" class="record-table-row" style="padding: 12px 16px;">
          <strong>{{ item.volunteerName }}</strong>
          <span>{{ item.volunteerPhone || "-" }}</span>
          <span style="font-size: 13px;">{{ item.activityTitle }}</span>
          <span style="font-size: 13px;">{{ formatTime(item.applyTime) }}</span>
          <span>
            <span class="soft-tag" :style="auditBadgeStyle(item.auditStatus) + 'padding: 2px 8px; border-radius: 6px; font-size: 12px;'">
              {{ auditText(item.auditStatus) }}
            </span>
          </span>
          <span style="font-size: 12px; color: var(--muted); max-width: 120px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" :title="item.auditMsg || ''">
            {{ item.auditMsg || "-" }}
          </span>
          <span style="display: flex; gap: 6px;">
            <template v-if="item.auditStatus === 0">
              <button class="text-button" style="font-size: 12px; color: var(--teal);" @click="openReviewModal(item, 1)">通过</button>
              <button class="text-button" style="font-size: 12px; color: var(--coral);" @click="openReviewModal(item, 2)">拒绝</button>
            </template>
            <span v-else style="font-size: 12px; color: var(--muted);">已处理</span>
          </span>
        </div>
      </div>
      <div v-else style="padding: 30px; text-align: center; color: var(--muted);">
        <p>暂无报名记录</p>
      </div>
    </section>

    <!-- 审核弹窗 -->
    <Teleport to="body">
      <div v-if="showReviewModal" class="modal-overlay" @click.self="cancelModal">
        <div class="modal-content review-modal">
          <h3 style="margin: 0 0 4px; font-size: 18px;">{{ reviewAction === 1 ? "通过报名" : "拒绝报名" }}</h3>
          <p style="font-size: 14px; color: var(--muted); margin-bottom: 16px;">
            志愿者：{{ reviewTarget?.volunteerName }} · {{ reviewTarget?.activityTitle }}
          </p>

          <label style="display: block; font-size: 14px; font-weight: 500; margin-bottom: 6px; color: #333;">
            审核消息
          </label>
          <textarea
            v-model="reviewMsg"
            :placeholder="reviewAction === 1 ? '输入通过审核的通知消息...' : '输入拒绝原因...'"
            rows="3"
            style="width: 100%; padding: 10px 14px; border: 1px solid var(--line); border-radius: 10px; font-size: 14px; resize: vertical; font-family: inherit; box-sizing: border-box;"
          ></textarea>

          <div style="display: flex; gap: 10px; justify-content: flex-end; margin-top: 18px;">
            <button class="text-button" @click="cancelModal" style="padding: 8px 20px; border: 1px solid var(--line); border-radius: 10px;">取消</button>
            <button
              class="primary-button"
              @click="submitReview"
              style="padding: 8px 24px;"
            >
              确认{{ reviewAction === 1 ? "通过" : "拒绝" }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>

<style scoped>
.review-modal {
  max-width: 440px;
  margin: 0 auto;
  padding: 28px 24px;
}
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(2px);
}
.modal-content {
  background: #fff;
  border-radius: 20px;
  padding: 24px;
  min-width: 340px;
  max-width: 90vw;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15);
}
</style>
