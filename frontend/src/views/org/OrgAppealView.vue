<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { orgAppealsApi, orgReviewAppealApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const appeals = ref([]);

const loadAppeals = async () => {
  try {
    const { data } = await orgAppealsApi(userStore.userId);
    appeals.value = data.data || [];
  } catch (error) {
    console.error("Failed to load appeals", error);
  } finally {
    loading.value = false;
  }
};

onMounted(loadAppeals);

const approve = async (id) => {
  try {
    await orgReviewAppealApi(id, userStore.userId, { status: 1 });
    await loadAppeals();
  } catch (error) {
    alert(error?.response?.data?.message || "操作失败");
  }
};

const reject = async (id) => {
  const remark = prompt("请输入拒绝原因（可选）：");
  try {
    await orgReviewAppealApi(id, userStore.userId, { status: 2, auditRemark: remark || "" });
    await loadAppeals();
  } catch (error) {
    alert(error?.response?.data?.message || "操作失败");
  }
};

const statusText = (status) => {
  const map = { 0: "待审核", 1: "已通过", 2: "已拒绝" };
  return map[status] || "未知";
};

const formatTime = (time) => {
  if (!time) return "-";
  const d = new Date(time);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <section class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">工时审核</p>
          <h3>申诉记录 ({{ appeals.length }})</h3>
        </div>
      </div>

      <div class="record-table" v-if="appeals.length > 0">
        <div class="record-table-head">
          <span>志愿者</span>
          <span>活动</span>
          <span>申诉原因</span>
          <span>提交时间</span>
          <span>状态</span>
          <span>操作</span>
        </div>
        <div v-for="item in appeals" :key="item.id" class="record-table-row" style="padding: 12px 16px;">
          <strong>{{ item.volunteerName }}</strong>
          <span style="font-size: 13px;">{{ item.activityTitle }}</span>
          <span style="font-size: 13px; max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" :title="item.reason">{{ item.reason || "-" }}</span>
          <span style="font-size: 12px;">{{ formatTime(item.createTime) }}</span>
          <span>
            <span class="soft-tag" :style="{
              background: item.status === 1 ? 'var(--teal)' : item.status === 2 ? 'var(--coral)' : 'var(--line)',
              color: item.status === 0 ? 'var(--muted)' : '#fff'
            }" style="padding: 2px 8px; border-radius: 6px; font-size: 12px;">
              {{ statusText(item.status) }}
            </span>
          </span>
          <span style="display: flex; gap: 6px;">
            <button v-if="item.status === 0" class="text-button" style="font-size: 12px; color: var(--teal);" @click="approve(item.id)">通过</button>
            <button v-if="item.status === 0" class="text-button" style="font-size: 12px; color: var(--coral);" @click="reject(item.id)">拒绝</button>
            <span v-else style="font-size: 12px; color: var(--muted);">
              {{ item.auditRemark ? item.auditRemark : "已处理" }}
            </span>
          </span>
        </div>
      </div>
      <div v-else style="padding: 30px; text-align: center; color: var(--muted);">
        <p>暂无申诉记录</p>
      </div>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>
