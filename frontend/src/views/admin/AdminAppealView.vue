<script setup>
import { ref, onMounted } from "vue";
import { adminAppealsApi, adminAuditAppealApi } from "../../api/modules";

const appeals = ref([]);
const loading = ref(true);
const showModal = ref(false);
const selectedAppeal = ref(null);
const auditAction = ref(1);
const auditRemark = ref("");

const tabs = [
  { label: "待处理", status: 0 },
  { label: "已通过", status: 1 },
  { label: "已拒绝", status: 2 },
];
const activeTab = ref(0);

const loadAppeals = async () => {
  loading.value = true;
  try {
    const { data } = await adminAppealsApi();
    appeals.value = data.data.filter((a) => a.status === activeTab.value);
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

onMounted(loadAppeals);

const switchTab = (status) => {
  activeTab.value = status;
  loadAppeals();
};

const openAudit = (appeal, action) => {
  selectedAppeal.value = appeal;
  auditAction.value = action;
  auditRemark.value = "";
  showModal.value = true;
};

const doAudit = async () => {
  try {
    await adminAuditAppealApi(selectedAppeal.value.id, auditAction.value, auditRemark.value);
    showModal.value = false;
    selectedAppeal.value = null;
    loadAppeals();
  } catch (e) {
    alert(e?.response?.data?.message || "操作失败");
  }
};

const statusLabel = (s) => ({ 0: "待处理", 1: "已通过", 2: "已拒绝" }[s] || "未知");
const statusClass = (s) => ({ 0: "status-warn", 1: "status-ok", 2: "status-err" }[s] || "");

const formatDate = (t) => {
  if (!t) return "-";
  const d = new Date(t);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">申诉管理</p>
          <h3>工时申诉审核</h3>
        </div>
      </div>

      <!-- Tab 切换 -->
      <div style="display: flex; gap: 8px; margin-bottom: 20px;">
        <button
          v-for="tab in tabs"
          :key="tab.status"
          class="ghost-button"
          :class="{ active: activeTab === tab.status }"
          @click="switchTab(tab.status)"
          style="flex: 1;"
        >{{ tab.label }}</button>
      </div>

      <div class="table-wrap">
        <table class="vol-table">
          <thead>
            <tr>
              <th>志愿者ID</th>
              <th>考勤记录ID</th>
              <th>申诉原因</th>
              <th>状态</th>
              <th>审核备注</th>
              <th>申诉时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading"><td colspan="7" style="text-align:center; color:var(--muted);">加载中...</td></tr>
            <tr v-else-if="appeals.length === 0"><td colspan="7" style="text-align:center; color:var(--muted);">暂无数据</td></tr>
            <tr v-for="appeal in appeals" :key="appeal.id">
              <td data-label="志愿者ID">{{ appeal.volunteerId }}</td>
              <td data-label="考勤ID">{{ appeal.attendanceId }}</td>
              <td data-label="申诉原因" style="max-width: 200px;">
                <p style="overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">{{ appeal.reason }}</p>
              </td>
              <td data-label="状态"><span class="badge" :class="statusClass(appeal.status)">{{ statusLabel(appeal.status) }}</span></td>
              <td data-label="审核备注">{{ appeal.auditRemark || "-" }}</td>
              <td data-label="申诉时间">{{ formatDate(appeal.createTime) }}</td>
              <td data-label="操作">
                <span v-if="appeal.status === 0" class="action-links">
                  <a class="action-ok" @click="openAudit(appeal, 1)">通过</a>
                  <a class="action-err" @click="openAudit(appeal, 2)">拒绝</a>
                </span>
                <span v-else class="muted">--</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 审核弹窗 -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card" style="max-width: 480px;">
        <h3>{{ auditAction === 1 ? "通过申诉" : "拒绝申诉" }}</h3>
        <p style="margin: 12px 0; color: var(--muted); font-size: 14px;">
          申诉原因：{{ selectedAppeal?.reason }}
        </p>
        <label class="compact-field" style="margin-top: 12px;">
          <span>审核备注（可选）</span>
          <input v-model="auditRemark" placeholder="请输入审核备注" />
        </label>
        <div style="display: flex; gap: 12px; justify-content: flex-end; margin-top: 20px;">
          <button class="ghost-button" @click="showModal = false">取消</button>
          <button class="primary-button" :class="{ 'danger-button': auditAction === 2 }" @click="doAudit">
            {{ auditAction === 1 ? "确认通过" : "确认拒绝" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ghost-button.active { background: rgba(248, 194, 110, 0.15); color: var(--gold); border-color: var(--gold); }
.action-links { display: flex; gap: 12px; }
.action-links a { cursor: pointer; font-size: 13px; font-weight: 600; }
.action-ok { color: var(--teal); }
.action-err { color: var(--coral); }
.action-ok:hover, .action-err:hover { text-decoration: underline; }
.muted { color: var(--muted); }
.danger-button { background: var(--coral) !important; border-color: var(--coral) !important; }
</style>
