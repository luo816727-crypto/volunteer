<script setup>
import { ref, onMounted } from "vue";
import { publicNoticesApi } from "../../api/modules";

const notices = ref([]);
const loading = ref(true);
const showModal = ref(false);
const selectedNotice = ref(null);

onMounted(async () => {
  try {
    const { data } = await publicNoticesApi();
    notices.value = data.data || [];
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
});

const openNotice = (n) => {
  selectedNotice.value = n;
  showModal.value = true;
};

const formatDate = (t) => {
  if (!t) return "";
  const d = new Date(t);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};

const formatFullDate = (t) => {
  if (!t) return "";
  const d = new Date(t);
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">平台公告</p>
          <h3>通知中心</h3>
        </div>
      </div>

      <div v-if="loading" style="padding: 30px; text-align: center; color: var(--muted);"><p>加载中...</p></div>
      <div v-else-if="notices.length === 0" style="padding: 30px; text-align: center; color: var(--muted);"><p>暂无公告</p></div>
      <div v-else class="notice-list">
        <div v-for="notice in notices" :key="notice.id" class="notice-row" @click="openNotice(notice)">
          <span class="notice-badge">公告</span>
          <div class="notice-body">
            <span class="notice-title">{{ notice.title }}</span>
            <span class="notice-date">{{ formatDate(notice.publishTime) }}</span>
          </div>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="opacity:0.3; flex-shrink:0;"><polyline points="9 18 15 12 9 6"/></svg>
        </div>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <Teleport to="body">
      <div v-if="showModal && selectedNotice" class="modal-overlay" @click.self="showModal = false">
        <div class="modal-card" style="max-width: 520px;">
          <div class="modal-header">
            <h3>{{ selectedNotice.title }}</h3>
            <button class="close-x" @click="showModal = false">✕</button>
          </div>
          <div class="modal-date">{{ formatFullDate(selectedNotice.publishTime) }}</div>
          <div class="modal-body">{{ selectedNotice.content }}</div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.notice-list { display: flex; flex-direction: column; gap: 8px; }
.notice-row {
  display: flex; align-items: center; gap: 12px;
  padding: 14px 16px; border-radius: 12px;
  background: var(--surface); border: 1px solid rgba(255,255,255,0.72);
  cursor: pointer; transition: all 0.2s;
}
.notice-row:hover { background: rgba(30,111,103,0.04); }
.notice-badge {
  padding: 4px 10px; border-radius: 6px; font-size: 12px; font-weight: 600;
  color: #fff; background: var(--teal); flex-shrink: 0;
}
.notice-body { flex: 1; display: flex; flex-direction: column; gap: 2px; min-width: 0; }
.notice-title { font-size: 14px; font-weight: 600; color: var(--text); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.notice-date { font-size: 12px; color: var(--muted); }

/* Modal */
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.3); display: flex; align-items: center; justify-content: center; z-index: 200; }
.modal-card { background: #fff; border-radius: 20px; padding: 28px 24px; width: 90vw; max-height: 80vh; overflow-y: auto; box-shadow: 0 20px 60px rgba(0,0,0,0.15); animation: modalIn 0.2s ease; }
@keyframes modalIn { from { opacity: 0; transform: scale(0.95) translateY(8px); } to { opacity: 1; transform: scale(1) translateY(0); } }
.modal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.modal-header h3 { font-size: 18px; font-weight: 700; }
.close-x { width: 32px; height: 32px; display: flex; align-items: center; justify-content: center; border-radius: 50%; color: var(--muted); font-size: 18px; }
.close-x:hover { background: rgba(0,0,0,0.05); color: var(--text); }
.modal-date { font-size: 13px; color: var(--muted); margin-bottom: 16px; }
.modal-body { font-size: 14px; line-height: 1.7; white-space: pre-line; }
</style>
