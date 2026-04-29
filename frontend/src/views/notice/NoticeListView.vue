<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { publicNoticesApi, volunteerNoticesApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const notices = ref([]);

onMounted(async () => {
  try {
    const api = userStore.token ? volunteerNoticesApi : publicNoticesApi;
    const { data } = await api();
    notices.value = data.data || [];
  } catch (error) {
    console.error("Failed to load notices", error);
  } finally {
    loading.value = false;
  }
});

const formatTime = (time) => {
  if (!time) return "";
  const d = new Date(time);
  const now = new Date();
  const diff = now - d;
  const days = Math.floor(diff / (1000 * 60 * 60 * 24));
  if (days === 0) return "今天 " + String(d.getHours()).padStart(2, "0") + ":" + String(d.getMinutes()).padStart(2, "0");
  if (days === 1) return "昨天 " + String(d.getHours()).padStart(2, "0") + ":" + String(d.getMinutes()).padStart(2, "0");
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <section class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">平台公告</p>
          <h3>重要消息集中查看</h3>
        </div>
      </div>

      <div class="notice-timeline" v-if="notices.length > 0">
        <article v-for="item in notices" :key="item.id" class="notice-card">
          <div class="notice-card-top">
            <span class="soft-tag">{{ item.publisherName || "系统公告" }}</span>
            <small>{{ formatTime(item.publishTime) }}</small>
          </div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.content }}</p>
        </article>
      </div>
      <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
        <p>暂无公告</p>
      </div>
    </section>
  </div>
  <div v-else style="padding: 60px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>
