<script setup>
import { ref, onMounted } from "vue";
import { adminActivitiesApi, adminDeleteActivityApi, adminAuditActivityApi } from "../../api/modules";

const activities = ref([]);
const loading = ref(true);
const showDeleteModal = ref(false);
const showAuditModal = ref(false);
const selectedActivity = ref(null);

const tabs = [
  { label: "待审核", status: 0 },
  { label: "已通过", status: 1 },
  { label: "已拒绝", status: 2 },
  { label: "全部", status: null },
];
const activeTab = ref(0);

const loadActivities = async () => {
  loading.value = true;
  try {
    const params = tabs[activeTab.value].status !== null ? { auditStatus: tabs[activeTab.value].status } : {};
    const { data } = await adminActivitiesApi(params);
    activities.value = data.data;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

onMounted(loadActivities);

const switchTab = (idx) => {
  activeTab.value = idx;
  loadActivities();
};

const confirmDelete = (act) => {
  selectedActivity.value = act;
  showDeleteModal.value = true;
};

const doDelete = async () => {
  try {
    await adminDeleteActivityApi(selectedActivity.value.id);
    activities.value = activities.value.filter((a) => a.id !== selectedActivity.value.id);
    showDeleteModal.value = false;
    selectedActivity.value = null;
  } catch (e) {
    alert(e?.response?.data?.message || "删除失败");
  }
};

const openAudit = (act, status) => {
  selectedActivity.value = act;
  selectedActivity.value._auditAction = status;
  showAuditModal.value = true;
};

const doAudit = async () => {
  try {
    await adminAuditActivityApi(selectedActivity.value.id, selectedActivity.value._auditAction);
    showAuditModal.value = false;
    selectedActivity.value = null;
    loadActivities();
  } catch (e) {
    alert(e?.response?.data?.message || "操作失败");
  }
};

const formatDate = (t) => {
  if (!t) return "-";
  const d = new Date(t);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};

const statusLabel = (s) => s === 1 ? "已发布" : "草稿";
const statusClass = (s) => s === 1 ? "status-ok" : "status-warn";

const auditStatusLabel = (s) => s === 0 ? "待审核" : s === 1 ? "已通过" : "已拒绝";
const auditStatusClass = (s) => s === 0 ? "status-warn" : s === 1 ? "status-ok" : "status-err";
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">活动管理</p>
          <h3>活动审核</h3>
        </div>
        <span class="badge status-ok">{{ activities.length }} 项</span>
      </div>

      <!-- Tab 切换 -->
      <div style="display: flex; gap: 8px; margin-bottom: 20px;">
        <button
          v-for="(tab, idx) in tabs"
          :key="tab.label"
          class="ghost-button"
          :class="{ active: activeTab === idx }"
          @click="switchTab(idx)"
          style="flex: 1;"
        >{{ tab.label }}</button>
      </div>

      <div class="table-wrap">
        <table class="vol-table">
          <thead>
            <tr>
              <th>活动标题</th>
              <th>组织</th>
              <th>分类</th>
              <th>地点</th>
              <th>招募</th>
              <th>状态</th>
              <th>审核</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading"><td colspan="8" style="text-align:center; color:var(--muted);">加载中...</td></tr>
            <tr v-else-if="activities.length === 0"><td colspan="8" style="text-align:center; color:var(--muted);">暂无数据</td></tr>
            <tr v-for="act in activities" :key="act.id">
              <td data-label="标题"><strong>{{ act.title }}</strong></td>
              <td data-label="组织" style="font-size: 13px;">{{ act.organizationId }}</td>
              <td data-label="分类"><span class="badge">{{ act.category || "-" }}</span></td>
              <td data-label="地点" style="font-size: 13px;">{{ act.location || "-" }}</td>
              <td data-label="招募">{{ act.recruitNumber ?? "-" }}人</td>
              <td data-label="状态"><span class="badge" :class="statusClass(act.status)">{{ statusLabel(act.status) }}</span></td>
              <td data-label="审核">
                <span class="badge" :class="auditStatusClass(act.auditStatus)">{{ auditStatusLabel(act.auditStatus) }}</span>
              </td>
              <td data-label="操作">
                <span class="action-links">
                  <template v-if="act.auditStatus === 0">
                    <a class="action-ok" @click="openAudit(act, 1)">通过</a>
                    <a class="action-err" @click="openAudit(act, 2)">拒绝</a>
                  </template>
                  <a class="action-err" @click="confirmDelete(act)">删除</a>
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 删除确认 -->
    <div v-if="showDeleteModal" class="modal-overlay" @click.self="showDeleteModal = false">
      <div class="modal-card">
        <h3>确认删除</h3>
        <p style="margin: 16px 0; color: var(--muted);">
          确定删除活动「{{ selectedActivity?.title }}」？此操作不可恢复。
        </p>
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
          <button class="ghost-button" @click="showDeleteModal = false">取消</button>
          <button class="primary-button danger-button" @click="doDelete">确认删除</button>
        </div>
      </div>
    </div>

    <!-- 审核确认 -->
    <div v-if="showAuditModal" class="modal-overlay" @click.self="showAuditModal = false">
      <div class="modal-card">
        <h3>{{ selectedActivity?._auditAction === 1 ? "确认通过" : "确认拒绝" }}</h3>
        <p style="margin: 16px 0; color: var(--muted);">
          {{ selectedActivity?._auditAction === 1
            ? `确定通过活动「${selectedActivity?.title}」的审核？通过后将在志愿者端显示。`
            : `确定拒绝活动「${selectedActivity?.title}」？` }}
        </p>
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
          <button class="ghost-button" @click="showAuditModal = false">取消</button>
          <button class="primary-button" :class="{ 'danger-button': selectedActivity?._auditAction === 2 }" @click="doAudit">
            {{ selectedActivity?._auditAction === 1 ? "确认通过" : "确认拒绝" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ghost-button.active { background: rgba(248, 194, 110, 0.15); color: var(--gold); border-color: var(--gold); }
.action-links { display: flex; gap: 8px; flex-wrap: wrap; }
.action-links a { cursor: pointer; font-size: 13px; font-weight: 600; }
.action-ok { color: var(--teal); }
.action-err { color: var(--coral); }
.action-ok:hover, .action-err:hover { text-decoration: underline; }
.danger-button { background: var(--coral) !important; border-color: var(--coral) !important; }
</style>
