<script setup>
import { ref, onMounted } from "vue";
import { adminNoticesApi, adminCreateNoticeApi, adminUpdateNoticeApi, adminDeleteNoticeApi } from "../../api/modules";
import { useUserStore } from "../../stores/user";

const userStore = useUserStore();
const notices = ref([]);
const loading = ref(true);

const showEditor = ref(false);
const editing = ref(false);
const form = ref({ id: null, title: "", content: "" });

onMounted(loadNotices);

async function loadNotices() {
  loading.value = true;
  try {
    const { data } = await adminNoticesApi();
    notices.value = data.data;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
}

function openCreate() {
  editing.value = false;
  form.value = { id: null, title: "", content: "" };
  showEditor.value = true;
}

function openEdit(notice) {
  editing.value = true;
  form.value = { id: notice.id, title: notice.title, content: notice.content };
  showEditor.value = true;
}

async function saveNotice() {
  if (!form.value.title.trim()) return alert("请输入公告标题");
  if (!form.value.content.trim()) return alert("请输入公告内容");
  try {
    if (editing.value) {
      await adminUpdateNoticeApi(form.value.id, { title: form.value.title, content: form.value.content });
    } else {
      await adminCreateNoticeApi({
        title: form.value.title,
        content: form.value.content,
        publisherId: userStore.userId
      });
    }
    showEditor.value = false;
    loadNotices();
  } catch (e) {
    alert(e?.response?.data?.message || "保存失败");
  }
}

async function confirmDelete(notice) {
  if (!confirm(`确定删除公告「${notice.title}」？`)) return;
  try {
    await adminDeleteNoticeApi(notice.id);
    loadNotices();
  } catch (e) {
    alert(e?.response?.data?.message || "删除失败");
  }
}

const formatDate = (t) => {
  if (!t) return "-";
  const d = new Date(t);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">公告管理</p>
          <h3>平台公告</h3>
        </div>
        <button class="primary-button" @click="openCreate">发布公告</button>
      </div>

      <div class="table-wrap">
        <table class="vol-table">
          <thead>
            <tr>
              <th>标题</th>
              <th>内容</th>
              <th>发布时间</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading"><td colspan="5" style="text-align:center; color:var(--muted);">加载中...</td></tr>
            <tr v-else-if="notices.length === 0"><td colspan="5" style="text-align:center; color:var(--muted);">暂无公告</td></tr>
            <tr v-for="notice in notices" :key="notice.id">
              <td data-label="标题"><strong>{{ notice.title }}</strong></td>
              <td data-label="内容" style="max-width: 300px;">
                <p style="overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: var(--muted);">{{ notice.content }}</p>
              </td>
              <td data-label="发布时间">{{ formatDate(notice.publishTime) }}</td>
              <td data-label="状态"><span class="badge status-ok">已发布</span></td>
              <td data-label="操作">
                <span class="action-links">
                  <a class="action-edit" @click="openEdit(notice)">编辑</a>
                  <a class="action-err" @click="confirmDelete(notice)">删除</a>
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 编辑/新建弹窗 -->
    <div v-if="showEditor" class="modal-overlay" @click.self="showEditor = false">
      <div class="modal-card" style="max-width: 560px;">
        <h3>{{ editing ? "编辑公告" : "发布公告" }}</h3>
        <div style="display: grid; gap: 16px; margin: 20px 0;">
          <label class="compact-field">
            <span>公告标题</span>
            <input v-model="form.title" placeholder="请输入公告标题" />
          </label>
          <label class="compact-field" style="display: grid; gap: 6px;">
            <span>公告内容</span>
            <textarea
              v-model="form.content"
              placeholder="请输入公告内容"
              rows="6"
              style="padding: 12px; border-radius: 12px; border: 1px solid rgba(255,255,255,0.1); background: rgba(255,255,255,0.06); color: var(--text); font-size: 14px; resize: vertical;"
            ></textarea>
          </label>
        </div>
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
          <button class="ghost-button" @click="showEditor = false">取消</button>
          <button class="primary-button" @click="saveNotice">{{ editing ? "保存" : "发布" }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.action-links { display: flex; gap: 12px; }
.action-links a { cursor: pointer; font-size: 13px; font-weight: 600; }
.action-edit { color: var(--gold); }
.action-err { color: var(--coral); }
.action-edit:hover, .action-err:hover { text-decoration: underline; }
</style>
