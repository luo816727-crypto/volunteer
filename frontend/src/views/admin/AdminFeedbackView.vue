<script setup>
import { ref, onMounted } from "vue";
import { adminFeedbackListApi, adminFeedbackReplyApi } from "../../api/modules";

const feedbacks = ref([]);
const loading = ref(true);
const showReplyModal = ref(false);
const selectedFeedback = ref(null);
const replyText = ref("");
const activeTab = ref("all");

const tabs = [
  { label: "全部", key: "all" },
  { label: "待处理", key: "pending" },
  { label: "已处理", key: "done" },
];

const loadFeedbacks = async () => {
  loading.value = true;
  try {
    const { data } = await adminFeedbackListApi(activeTab.value === "all" ? null : activeTab.value === "pending" ? 0 : 1);
    feedbacks.value = data.data || [];
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

onMounted(loadFeedbacks);

const switchTab = (key) => {
  activeTab.value = key;
  loadFeedbacks();
};

const openReply = (fb) => {
  selectedFeedback.value = fb;
  replyText.value = fb.reply || "";
  showReplyModal.value = true;
};

const submitReply = async () => {
  try {
    await adminFeedbackReplyApi(selectedFeedback.value.id, replyText.value);
    showReplyModal.value = false;
    selectedFeedback.value = null;
    loadFeedbacks();
  } catch (e) {
    alert(e?.response?.data?.message || "操作失败");
  }
};

const formatDate = (t) => {
  if (!t) return "-";
  const d = new Date(t);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};

const typeLabel = (t) => t === "suggestion" ? "意见建议" : "投诉反馈";
const statusLabel = (s) => s === 0 ? "待处理" : "已处理";
const statusClass = (s) => s === 0 ? "status-warn" : "status-ok";
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">反馈处理</p>
          <h3>用户反馈与投诉</h3>
        </div>
      </div>

      <div style="display: flex; gap: 8px; margin-bottom: 20px;">
        <button v-for="tab in tabs" :key="tab.key" class="ghost-button" :class="{ active: activeTab === tab.key }" @click="switchTab(tab.key)" style="flex:1;">{{ tab.label }}</button>
      </div>

      <div class="table-wrap">
        <table class="vol-table">
          <thead>
            <tr>
              <th>类型</th>
              <th>反馈内容</th>
              <th>联系方式</th>
              <th>状态</th>
              <th>时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading"><td colspan="6" style="text-align:center; color:var(--muted);">加载中...</td></tr>
            <tr v-else-if="feedbacks.length === 0"><td colspan="6" style="text-align:center; color:var(--muted);">暂无反馈</td></tr>
            <tr v-for="fb in feedbacks" :key="fb.id">
              <td data-label="类型"><span class="badge">{{ typeLabel(fb.type) }}</span></td>
              <td data-label="内容" style="max-width: 280px;"><p style="overflow:hidden; text-overflow:ellipsis; white-space:nowrap;">{{ fb.content }}</p></td>
              <td data-label="联系方式">{{ fb.contact || "-" }}</td>
              <td data-label="状态"><span class="badge" :class="statusClass(fb.status)">{{ statusLabel(fb.status) }}</span></td>
              <td data-label="时间">{{ formatDate(fb.createTime) }}</td>
              <td data-label="操作">
                <a class="action-edit" @click="openReply(fb)" style="cursor:pointer; font-size:13px; font-weight:600;">
                  {{ fb.status === 0 ? "回复处理" : "查看回复" }}
                </a>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 回复弹窗 -->
    <Teleport to="body">
      <div v-if="showReplyModal && selectedFeedback" class="modal-overlay" @click.self="showReplyModal = false">
        <div class="modal-card" style="max-width: 520px;">
          <h3 style="margin-bottom: 12px;">{{ selectedFeedback.status === 0 ? '回复反馈' : '反馈详情' }}</h3>
          <div class="detail-section">
            <p class="mini-label">用户反馈</p>
            <p style="background: #f8f6f3; padding: 12px; border-radius: 10px; margin-top: 4px; line-height: 1.6;">{{ selectedFeedback.content }}</p>
          </div>
          <div class="detail-section" style="margin-top: 16px;">
            <p class="mini-label">回复内容</p>
            <textarea v-model="replyText" class="reply-textarea" placeholder="请输入回复内容..." rows="4" :disabled="selectedFeedback.status === 1"></textarea>
          </div>
          <div style="display: flex; gap: 12px; justify-content: flex-end; margin-top: 16px;">
            <button class="ghost-button" @click="showReplyModal = false">取消</button>
            <button v-if="selectedFeedback.status === 0" class="primary-button" @click="submitReply">提交回复</button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.ghost-button.active { background: rgba(248, 194, 110, 0.15); color: var(--gold); border-color: var(--gold); }
.action-edit { color: var(--gold); }
.action-edit:hover { text-decoration: underline; }
.reply-textarea { width: 100%; padding: 12px; border-radius: 12px; border: 1px solid var(--line); font-size: 14px; font-family: inherit; background: rgba(255,255,255,0.6); resize: vertical; box-sizing: border-box; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.3); display: flex; align-items: center; justify-content: center; z-index: 200; }
.modal-card { background: #fff; border-radius: 20px; padding: 28px 24px; width: 90vw; max-height: 80vh; overflow-y: auto; box-shadow: 0 20px 60px rgba(0,0,0,0.15); animation: modalIn 0.2s ease; }
@keyframes modalIn { from { opacity: 0; transform: scale(0.95) translateY(8px); } to { opacity: 1; transform: scale(1) translateY(0); } }
.detail-section { margin-bottom: 8px; }
.primary-button { padding: 10px 24px; border-radius: 10px; font-size: 14px; font-weight: 600; color: #fff; background: var(--teal); transition: all 0.2s; }
.primary-button:hover { background: var(--teal-deep); }
.ghost-button { padding: 10px 24px; border-radius: 10px; font-size: 14px; font-weight: 500; color: var(--text); border: 1px solid var(--line); transition: all 0.2s; }
.ghost-button:hover { border-color: var(--teal); color: var(--teal); }
</style>
