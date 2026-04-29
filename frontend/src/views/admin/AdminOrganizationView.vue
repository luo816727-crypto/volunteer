<script setup>
import { ref, onMounted } from "vue";
import { adminOrganizationsApi, adminAuditOrganizationApi } from "../../api/modules";

const orgs = ref([]);
const loading = ref(true);
const showModal = ref(false);
const selectedOrg = ref(null);
const auditAction = ref("");

const tabs = [
  { label: "待审核", status: 0 },
  { label: "已通过", status: 1 },
  { label: "已拒绝", status: 2 },
];
const activeTab = ref(0);

const loadOrgs = async () => {
  loading.value = true;
  try {
    const { data } = await adminOrganizationsApi(activeTab.value);
    orgs.value = data.data;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

onMounted(loadOrgs);

const switchTab = (status) => {
  activeTab.value = status;
  loadOrgs();
};

const confirmAudit = (org, action) => {
  selectedOrg.value = org;
  auditAction.value = action;
  showModal.value = true;
};

const doAudit = async () => {
  try {
    await adminAuditOrganizationApi(selectedOrg.value.id, auditAction.value);
    showModal.value = false;
    selectedOrg.value = null;
    loadOrgs();
  } catch (e) {
    alert(e?.response?.data?.message || "操作失败");
  }
};

const statusLabel = (s) => ({ 0: "待审核", 1: "已通过", 2: "已拒绝" }[s] || "未知");
const statusClass = (s) => ({ 0: "status-warn", 1: "status-ok", 2: "status-err" }[s] || "");
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">组织管理</p>
          <h3>组织入驻审核</h3>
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

      <!-- 表格 -->
      <div class="table-wrap">
        <table class="vol-table">
          <thead>
            <tr>
              <th>组织名称</th>
              <th>联系人</th>
              <th>联系电话</th>
              <th>注册编号</th>
              <th>审核状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading"><td colspan="6" style="text-align:center; color:var(--muted);">加载中...</td></tr>
            <tr v-else-if="orgs.length === 0"><td colspan="6" style="text-align:center; color:var(--muted);">暂无数据</td></tr>
            <tr v-for="org in orgs" :key="org.id">
              <td data-label="组织名称"><strong>{{ org.name }}</strong></td>
              <td data-label="联系人">{{ org.contactName || "-" }}</td>
              <td data-label="联系电话">{{ org.contactPhone || "-" }}</td>
              <td data-label="注册编号">{{ org.licenseNo || "-" }}</td>
              <td data-label="审核状态"><span class="badge" :class="statusClass(org.auditStatus)">{{ statusLabel(org.auditStatus) }}</span></td>
              <td data-label="操作">
                <span v-if="org.auditStatus === 0" class="action-links">
                  <a class="action-ok" @click="confirmAudit(org, 1)">通过</a>
                  <a class="action-err" @click="confirmAudit(org, 2)">拒绝</a>
                </span>
                <span v-else class="muted">--</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 确认弹窗 -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <h3>{{ auditAction === 1 ? "确认通过" : "确认拒绝" }}</h3>
        <p style="margin: 16px 0; color: var(--muted);">
          {{ auditAction === 1 ? `确定通过「${selectedOrg?.name}」的入驻申请？` : `确定拒绝「${selectedOrg?.name}」的入驻申请？` }}
        </p>
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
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
.tabs { display: flex; gap: 8px; margin-bottom: 20px; }
.ghost-button.active { background: rgba(248, 194, 110, 0.15); color: var(--gold); border-color: var(--gold); }
.action-links { display: flex; gap: 12px; }
.action-links a { cursor: pointer; font-size: 13px; font-weight: 600; }
.action-ok { color: var(--teal); }
.action-err { color: var(--coral); }
.action-ok:hover { text-decoration: underline; }
.action-err:hover { text-decoration: underline; }
.muted { color: var(--muted); }
.danger-button { background: var(--coral) !important; border-color: var(--coral) !important; }
</style>
