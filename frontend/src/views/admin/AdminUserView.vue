<script setup>
import { ref, onMounted } from "vue";
import { adminUsersApi, adminToggleUserStatusApi, adminDeleteUserApi } from "../../api/modules";

const users = ref([]);
const loading = ref(true);
const showDeleteModal = ref(false);
const selectedUser = ref(null);

const roleLabel = (r) => ({ VOLUNTEER: "志愿者", ORGANIZATION: "组织", ADMIN: "管理员" }[r] || r);

onMounted(async () => {
  try {
    const { data } = await adminUsersApi();
    users.value = data.data;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
});

const toggleStatus = async (user) => {
  if (user.role === "ADMIN") return alert("不能操作管理员账号");
  try {
    await adminToggleUserStatusApi(user.id);
    user.status = user.status === 1 ? 0 : 1;
  } catch (e) {
    alert(e?.response?.data?.message || "操作失败");
  }
};

const confirmDelete = (user) => {
  if (user.role === "ADMIN") return alert("不能删除管理员账号");
  selectedUser.value = user;
  showDeleteModal.value = true;
};

const doDelete = async () => {
  try {
    await adminDeleteUserApi(selectedUser.value.id);
    users.value = users.value.filter((u) => u.id !== selectedUser.value.id);
    showDeleteModal.value = false;
    selectedUser.value = null;
  } catch (e) {
    alert(e?.response?.data?.message || "删除失败");
  }
};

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
          <p class="mini-label">用户管理</p>
          <h3>全部用户</h3>
        </div>
        <span class="badge status-ok">{{ users.length }} 人</span>
      </div>

      <div class="table-wrap">
        <table class="vol-table">
          <thead>
            <tr>
              <th>用户名</th>
              <th>真实姓名</th>
              <th>角色</th>
              <th>手机号</th>
              <th>邮箱</th>
              <th>状态</th>
              <th>注册时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading"><td colspan="8" style="text-align:center; color:var(--muted);">加载中...</td></tr>
            <tr v-else-if="users.length === 0"><td colspan="8" style="text-align:center; color:var(--muted);">暂无数据</td></tr>
            <tr v-for="user in users" :key="user.id">
              <td data-label="用户名"><strong>{{ user.username }}</strong></td>
              <td data-label="姓名">{{ user.realName }}</td>
              <td data-label="角色"><span class="badge" :class="user.role === 'ADMIN' ? 'status-warn' : user.role === 'ORGANIZATION' ? 'status-ok' : ''">{{ roleLabel(user.role) }}</span></td>
              <td data-label="手机号">{{ user.phone || "-" }}</td>
              <td data-label="邮箱">{{ user.email || "-" }}</td>
              <td data-label="状态">
                <span class="badge" :class="user.status === 1 ? 'status-ok' : 'status-err'">
                  {{ user.status === 1 ? "正常" : "禁用" }}
                </span>
              </td>
              <td data-label="注册时间">{{ formatDate(user.createTime) }}</td>
              <td data-label="操作">
                <span class="action-links">
                  <a :class="user.status === 1 ? 'action-err' : 'action-ok'" @click="toggleStatus(user)">
                    {{ user.status === 1 ? "禁用" : "启用" }}
                  </a>
                  <a class="action-err" @click="confirmDelete(user)">删除</a>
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
          确定删除用户「{{ selectedUser?.username }}」（{{ selectedUser?.realName }}）？此操作不可恢复。
        </p>
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
          <button class="ghost-button" @click="showDeleteModal = false">取消</button>
          <button class="primary-button danger-button" @click="doDelete">确认删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.action-links { display: flex; gap: 12px; }
.action-links a { cursor: pointer; font-size: 13px; font-weight: 600; }
.action-ok { color: var(--teal); }
.action-err { color: var(--coral); }
.action-ok:hover, .action-err:hover { text-decoration: underline; }
.danger-button { background: var(--coral) !important; border-color: var(--coral) !important; }
</style>
