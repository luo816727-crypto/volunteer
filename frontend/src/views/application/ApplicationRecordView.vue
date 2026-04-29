<script setup>
import { ref, computed, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { volunteerApplicationsApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const applications = ref([]);

const showMsgModal = ref(false);
const selectedItem = ref(null);

onMounted(async () => {
  try {
    const { data } = await volunteerApplicationsApi(userStore.userId);
    applications.value = data.data || [];
  } catch (error) {
    console.error("Failed to load applications", error);
  } finally {
    loading.value = false;
  }
});

const pendingCount = computed(() => applications.value.filter((a) => a.auditStatus === 0).length);
const approvedCount = computed(() => applications.value.filter((a) => a.auditStatus === 1).length);
const rejectedCount = computed(() => applications.value.filter((a) => a.auditStatus === 2).length);

const auditText = (status) => {
  const map = { 0: "审核中", 1: "已通过", 2: "已拒绝" };
  return map[status] || "未知";
};

const badgeClass = (status) => {
  if (status === 1) return "badge-approve";
  if (status === 2) return "badge-reject";
  return "badge-pending";
};

const signText = (text) => {
  const map = { "Not signed in": "未签到", "Signed in": "已签到", Completed: "已完成" };
  return map[text] || text;
};

const progressText = (item) => {
  if (item.auditStatus === 0) return "待确认";
  if (item.auditStatus === 2) return "已拒绝";
  if (item.signStatusText === "Completed") return "已结束";
  if (item.signStatusText === "Signed in") return "进行中";
  return "即将开始";
};

const formatTime = (time) => {
  if (!time) return "";
  const d = new Date(time);
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${d.getFullYear()}-${month}-${day} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};

const showAuditMsg = (item) => {
  selectedItem.value = item;
  showMsgModal.value = true;
};

const closeModal = () => {
  showMsgModal.value = false;
  selectedItem.value = null;
};
</script>

<template>
  <div class="page-stack" v-if="!loading">

    <!-- 页面标题 -->
    <div class="section-title">
      <h2>我的报名</h2>
      <p>查看活动报名进度与审核结果</p>
    </div>

    <!-- 统计 -->
    <div class="stats-row">
      <div class="stat-card">
        <span class="stat-num">{{ applications.length }}</span>
        <span class="stat-label">总报名</span>
      </div>
      <div class="stat-card">
        <span class="stat-num">{{ approvedCount }}</span>
        <span class="stat-label">已通过</span>
      </div>
      <div class="stat-card">
        <span class="stat-num pending">{{ pendingCount }}</span>
        <span class="stat-label">审核中</span>
      </div>
      <div class="stat-card" v-if="rejectedCount > 0">
        <span class="stat-num reject">{{ rejectedCount }}</span>
        <span class="stat-label">未通过</span>
      </div>
    </div>

    <!-- 报名列表 -->
    <div class="list-card" v-if="applications.length > 0">
      <table class="app-table">
        <thead>
          <tr>
            <th>活动名称</th>
            <th>活动时间</th>
            <th>审核状态</th>
            <th>消息</th>
            <th>签到</th>
            <th>进度</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in applications" :key="item.applicationId">
            <td class="cell-title" data-label="活动名称">{{ item.activityTitle }}</td>
            <td class="cell-time" data-label="活动时间">{{ formatTime(item.startTime) }}</td>
            <td data-label="审核状态">
              <span class="status-badge" :class="badgeClass(item.auditStatus)">{{ auditText(item.auditStatus) }}</span>
            </td>
            <td data-label="消息">
              <button
                v-if="item.auditMsg"
                class="link-btn"
                @click="showAuditMsg(item)"
              >
                查看
              </button>
              <span v-else class="muted-text">--</span>
            </td>
            <td class="cell-sign" data-label="签到">{{ signText(item.signStatusText) }}</td>
            <td data-label="进度">
              <span class="progress-tag">{{ progressText(item) }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-else class="empty-state">
      <p>暂无报名记录</p>
    </div>

    <!-- 审核消息弹窗 -->
    <Teleport to="body">
      <div v-if="showMsgModal && selectedItem" class="modal-overlay" @click.self="closeModal">
        <div class="modal-panel msg-panel">
          <button class="modal-close" @click="closeModal">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>
          <h3 class="msg-title">审核消息</h3>
          <p class="msg-activity">{{ selectedItem.activityTitle }}</p>
          <div class="msg-status-row">
            <span class="status-badge" :class="badgeClass(selectedItem.auditStatus)">{{ auditText(selectedItem.auditStatus) }}</span>
          </div>
          <div class="msg-body">{{ selectedItem.auditMsg }}</div>
          <button class="got-it-btn" @click="closeModal">知道了</button>
        </div>
      </div>
    </Teleport>

  </div>
  <div v-else class="loading-state">
    <div class="loader"></div>
    <p>加载中...</p>
  </div>
</template>

<style scoped>
.section-title {
  margin-bottom: 4px;
}
.section-title h2 {
  font-size: 24px;
  font-weight: 700;
  color: var(--text);
}
.section-title p {
  font-size: 14px;
  color: var(--muted);
  margin-top: 4px;
}

/* Stats */
.stats-row {
  display: flex;
  gap: 12px;
}
.stat-card {
  flex: 1;
  padding: 16px 18px;
  border-radius: 14px;
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  backdrop-filter: blur(18px);
  box-shadow: 0 2px 12px rgba(88,58,34,0.06);
}
.stat-num {
  display: block;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.1;
  margin-bottom: 6px;
  color: var(--text);
}
.stat-num.pending { color: var(--gold); }
.stat-num.reject { color: var(--coral); }
.stat-label {
  font-size: 13px;
  color: var(--muted);
}

/* List Card */
.list-card {
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  border-radius: 16px;
  backdrop-filter: blur(18px);
  box-shadow: 0 2px 12px rgba(88,58,34,0.06);
  overflow: hidden;
}
.app-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}
.app-table thead {
  background: rgba(109,77,50,0.04);
}
.app-table th {
  padding: 12px 16px;
  font-size: 12px;
  font-weight: 600;
  color: var(--muted);
  text-align: left;
  letter-spacing: 0.03em;
  text-transform: uppercase;
}
.app-table td {
  padding: 14px 16px;
  border-top: 1px solid rgba(109,77,50,0.06);
  color: var(--text);
}
.cell-title {
  font-weight: 600;
  font-size: 14px;
}
.cell-time {
  font-size: 13px;
  color: var(--muted);
}
.cell-sign {
  font-size: 13px;
  color: var(--muted);
}

.status-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}
.badge-pending { background: #fff3cd; color: #856404; }
.badge-approve { background: #d4edda; color: #155724; }
.badge-reject { background: #f8d7da; color: #721c24; }

.progress-tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(109,77,50,0.06);
  color: var(--muted);
}

.link-btn {
  padding: 0;
  border: none;
  background: none;
  color: var(--teal);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  text-decoration: underline;
  text-underline-offset: 2px;
  text-decoration-color: rgba(30,111,103,0.25);
}
.link-btn:hover { color: var(--teal-deep); transform: none; }

.muted-text {
  font-size: 13px;
  color: var(--muted);
}

/* Empty */
.empty-state {
  padding: 60px 20px;
  text-align: center;
  color: var(--muted);
  font-size: 15px;
}

/* Loading */
.loading-state {
  padding: 60px 20px;
  text-align: center;
}
.loading-state p {
  color: var(--muted);
  font-size: 14px;
  margin-top: 12px;
}
.loader {
  width: 28px;
  height: 28px;
  margin: 0 auto;
  border: 3px solid var(--line);
  border-top-color: var(--teal);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* Modal */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(2px);
}
.modal-panel {
  position: relative;
  background: #fff;
  border-radius: 20px;
  padding: 28px 24px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15);
  animation: modalIn 0.2s ease;
}
@keyframes modalIn {
  from { opacity: 0; transform: scale(0.95) translateY(8px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
.modal-close {
  position: absolute;
  top: 14px;
  right: 14px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(0,0,0,0.04);
  color: var(--muted);
}
.modal-close:hover { background: rgba(0,0,0,0.08); color: var(--text); transform: none; }

.msg-panel {
  width: 380px;
  max-width: 92vw;
  text-align: center;
}
.msg-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 4px;
}
.msg-activity {
  font-size: 14px;
  color: var(--muted);
  margin-bottom: 12px;
}
.msg-status-row {
  margin-bottom: 14px;
}
.msg-body {
  padding: 14px;
  border-radius: 10px;
  background: #f8f6f3;
  font-size: 14px;
  line-height: 1.6;
  color: #3a322c;
  text-align: left;
  margin-bottom: 16px;
}
.got-it-btn {
  padding: 9px 32px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: var(--teal);
}
.got-it-btn:hover {
  background: var(--teal-deep);
  transform: translateY(-1px);
}

/* Responsive */
@media (max-width: 860px) {
  .stats-row {
    flex-wrap: wrap;
  }
  .app-table thead { display: none; }
  .app-table tr {
    display: block;
    padding: 14px 16px;
    border-top: 1px solid rgba(109,77,50,0.06);
  }
  .app-table td {
    display: flex;
    justify-content: space-between;
    padding: 6px 0;
    border: none;
  }
  .app-table td::before {
    content: attr(data-label);
    font-weight: 600;
    color: var(--muted);
    font-size: 12px;
  }
}
</style>
