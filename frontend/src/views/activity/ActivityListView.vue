<script setup>
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "../../stores/user";
import { volunteerActivitiesApi, volunteerApplyApi, publicActivitiesApi } from "../../api/modules";

const router = useRouter();
const userStore = useUserStore();
const isLoggedIn = computed(() => !!userStore.token);

const loading = ref(true);
const submitting = ref(false);
const activeFilter = ref("全部");
const activities = ref([]);

// 活动详情弹窗
const showDetail = ref(false);
const detailItem = ref(null);

// 报名确认弹窗
const showConfirm = ref(false);
const confirmItem = ref(null);

// 报名结果弹窗
const showResult = ref(false);
const resultData = ref(null);

const categories = ["全部", "环保服务", "关爱帮扶", "文化教育", "赛事保障", "应急救援", "医疗健康", "社区服务", "大型活动"];
const loadError = ref("");
const showFilters = ref(false);
const filterTime = ref("全部");
const filterStatus = ref("全部");
const filterLocation = ref("");

const timeOptions = ["全部", "本周末", "本月", "下月"];
const statusOptions = ["全部", "可报名", "已满员"];

onMounted(async () => {
  try {
    const api = isLoggedIn.value ? volunteerActivitiesApi(userStore.userId) : publicActivitiesApi();
    const res = await api;
    if (res.data && res.data.data) {
      activities.value = res.data.data;
    } else if (Array.isArray(res.data)) {
      activities.value = res.data;
    }
  } catch (error) {
    console.error("Failed to load activities", error);
    loadError.value = error?.response?.data?.message || error.message || "加载失败";
  } finally {
    loading.value = false;
  }
});

const filteredActivities = () => {
  let list = activities.value;

  // 分类筛选
  if (activeFilter.value !== "全部") {
    list = list.filter((a) => a.category === activeFilter.value);
  }

  // 时间筛选
  if (filterTime.value !== "全部") {
    const now = new Date();
    list = list.filter((a) => {
      if (!a.startTime) return false;
      const start = new Date(a.startTime);
      if (filterTime.value === "本周末") {
        const endOfWeek = new Date(now);
        endOfWeek.setDate(now.getDate() + (7 - now.getDay()));
        return start >= now && start <= endOfWeek;
      }
      if (filterTime.value === "本月") {
        return start.getMonth() === now.getMonth() && start.getFullYear() === now.getFullYear();
      }
      if (filterTime.value === "下月") {
        return start.getMonth() === (now.getMonth() + 1) % 12 && start.getFullYear() === (now.getMonth() === 11 ? now.getFullYear() + 1 : now.getFullYear());
      }
      return true;
    });
  }

  // 地点筛选
  if (filterLocation.value.trim()) {
    const kw = filterLocation.value.trim().toLowerCase();
    list = list.filter((a) => (a.location || "").toLowerCase().includes(kw));
  }

  // 状态筛选
  if (filterStatus.value !== "全部") {
    list = list.filter((a) => {
      const full = (a.applicationCount || 0) >= (a.recruitNumber || Infinity);
      return filterStatus.value === "可报名" ? !full : full;
    });
  }

  return list;
};

// 推荐活动（当前筛选为空时，取同分类或全部活动中的前3个）
const recommendedActivities = computed(() => {
  if (filteredActivities().length > 0) return [];
  // 取前3个活动作为推荐
  return activities.value.slice(0, 3);
});

const resetAllFilters = () => {
  activeFilter.value = "全部";
  filterTime.value = "全部";
  filterStatus.value = "全部";
  filterLocation.value = "";
  showFilters.value = false;
};

const setFilter = (filter) => {
  activeFilter.value = filter;
};

const formatDate = (time) => {
  if (!time) return "";
  const d = new Date(time);
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  const hh = String(d.getHours()).padStart(2, "0");
  const mm = String(d.getMinutes()).padStart(2, "0");
  return `${month}月${day}日 ${hh}:${mm}`;
};

const formatFullDate = (time) => {
  if (!time) return "";
  const d = new Date(time);
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};

const formatDateTime = (time) => {
  if (!time) return "未设置";
  const d = new Date(time);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};

const openDetail = (item) => {
  detailItem.value = item;
  showDetail.value = true;
};

const closeDetail = () => {
  showDetail.value = false;
  detailItem.value = null;
};

const openConfirm = () => {
  showDetail.value = false;
  confirmItem.value = detailItem.value;
  showConfirm.value = true;
};

const closeConfirm = () => {
  showConfirm.value = false;
  confirmItem.value = null;
};

// 检查报名条件
const checkRegistration = (item) => {
  const errors = [];
  const now = new Date();

  // 名额检查
  if (item.applicationCount >= item.recruitNumber) {
    errors.push("该活动报名人数已满");
  }

  // 报名时间窗口
  if (item.registrationStart && new Date(item.registrationStart) > now) {
    errors.push(`报名尚未开始（${formatDateTime(item.registrationStart)} 开始）`);
  }
  if (item.registrationEnd && new Date(item.registrationEnd) < now) {
    errors.push(`报名已截止（${formatDateTime(item.registrationEnd)} 截止）`);
  }

  return errors;
};

const submitApply = async () => {
  if (!confirmItem.value) return;

  // 前端预检
  const errors = checkRegistration(confirmItem.value);
  if (errors.length > 0) {
    alert("无法报名：\n" + errors.join("\n"));
    return;
  }

  submitting.value = true;
  try {
    const res = await volunteerApplyApi({
      activityId: confirmItem.value.id,
      volunteerId: userStore.userId
    });
    resultData.value = res.data.data || {
      auditMsg: "您的报名申请已成功提交，请等待组织审核。",
      auditStatus: 0,
      activityTitle: confirmItem.value.title
    };
    showConfirm.value = false;
    showResult.value = true;
    confirmItem.value = null;
    // 刷新活动列表
    const refreshApi = isLoggedIn.value ? volunteerActivitiesApi(userStore.userId) : publicActivitiesApi();
    const refreshRes = await refreshApi;
    activities.value = refreshRes.data.data || [];
  } catch (error) {
    alert(error?.response?.data?.message || "报名失败，请稍后重试");
  } finally {
    submitting.value = false;
  }
};

const retryLoad = () => { window.location.reload(); };

const goToApplications = () => {
  showResult.value = false;
  router.push("/applications");
};

const closeResult = () => {
  showResult.value = false;
};

const categoryColor = (cat) => {
  const map = {
    "环保服务": "#1e6f67",
    "关爱帮扶": "#ef7a52",
    "文化教育": "#d8a24f",
    "赛事保障": "#4a8db7",
    "应急救援": "#c0392b",
    "医疗健康": "#27ae60",
    "社区服务": "#8e44ad",
    "大型活动": "#e67e22"
  };
  return map[cat] || "#6f6257";
};

const hasAdditionalConditions = (item) => {
  return item.additionalConditions || item.identityRequirement || item.minAge || item.maxAge;
};

const getRegistrationStatus = (item) => {
  const now = new Date();
  if (item.applicationCount >= item.recruitNumber) return { text: "已满", cls: "status-err" };
  if (item.registrationStart && new Date(item.registrationStart) > now) return { text: "未开始", cls: "status-warn" };
  if (item.registrationEnd && new Date(item.registrationEnd) < now) return { text: "已截止", cls: "status-err" };
  return { text: "报名中", cls: "status-ok" };
};
</script>

<template>
  <div class="page-stack" v-if="!loading">

    <!-- 页面标题 -->
    <div class="section-title">
      <h2>发现活动</h2>
      <p>浏览并报名参与各类志愿服务</p>
    </div>

    <!-- 搜索栏 -->
    <section class="search-section">
      <div class="search-bar-wrap">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="opacity:0.4; flex-shrink:0;"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
        <input
          v-model="filterLocation"
          placeholder="搜索活动名称、地点或关键词"
          class="search-input"
          @keyup.enter="() => {}"
        />
        <button class="filter-toggle-btn" @click="showFilters = !showFilters" :class="{ active: showFilters }">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="4" y1="6" x2="20" y2="6"/><line x1="8" y1="12" x2="20" y2="12"/><line x1="12" y1="18" x2="20" y2="18"/></svg>
          筛选
        </button>
      </div>

      <!-- 筛选面板 -->
      <div v-if="showFilters" class="filter-panel">
        <div class="filter-group">
          <span class="filter-label">活动时间</span>
          <div class="filter-options">
            <button v-for="t in timeOptions" :key="t" class="filter-opt" :class="{ active: filterTime === t }" @click="filterTime = t">{{ t }}</button>
          </div>
        </div>
        <div class="filter-group">
          <span class="filter-label">报名状态</span>
          <div class="filter-options">
            <button v-for="s in statusOptions" :key="s" class="filter-opt" :class="{ active: filterStatus === s }" @click="filterStatus = s">{{ s }}</button>
          </div>
        </div>
        <button class="reset-filter-btn" @click="resetAllFilters">重置筛选</button>
      </div>
    </section>

    <!-- 分类筛选 -->
    <section class="filter-bar">
      <button
        v-for="item in categories"
        :key="item"
        class="filter-chip"
        :class="{ active: activeFilter === item }"
        @click="setFilter(item)"
      >
        {{ item }}
      </button>
    </section>

    <!-- 活动列表 -->
    <section class="activity-grid" v-if="filteredActivities().length > 0">
      <article
        v-for="item in filteredActivities()"
        :key="item.id"
        class="activity-card"
        @click="openDetail(item)"
      >
        <div class="card-top">
          <span class="cat-tag" :style="{ background: categoryColor(item.category) + '18', color: categoryColor(item.category) }">
            {{ item.category }}
          </span>
          <span class="applied-tag" v-if="item.applied">已报名</span>
          <span class="reg-status" :class="getRegistrationStatus(item).cls" v-else>{{ getRegistrationStatus(item).text }}</span>
        </div>
        <h3 class="card-title">{{ item.title }}</h3>
        <div class="card-meta">
          <span class="meta-item">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            {{ formatDate(item.startTime) }}
          </span>
          <span class="meta-item">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
            {{ item.location }}
          </span>
        </div>
        <div class="card-footer">
          <span class="org-name">{{ item.organizationName }}</span>
          <span class="recruit-info">{{ item.applicationCount || 0 }}/{{ item.recruitNumber }}人 · {{ item.serviceHours }}h</span>
        </div>
      </article>
    </section>

    <!-- 错误状态 -->
    <section v-else-if="loadError" class="empty-state">
      <div class="empty-icon" style="color: var(--coral);">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
      </div>
      <p>活动加载失败：{{ loadError }}</p>
      <button class="retry-btn" @click="retryLoad">重新加载</button>
    </section>
    <!-- 空状态（友好提示 + 推荐） -->
    <section v-else class="empty-state">
      <div class="empty-icon" style="color: var(--gold);">
        <svg width="52" height="52" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4"/><path d="M12 8h.01"/></svg>
      </div>
      <p class="empty-msg">暂无匹配的志愿活动，换个关键词或分类试试吧～</p>
      <button class="reset-cat-btn" @click="resetAllFilters">查看全部活动</button>

      <!-- 推荐活动 -->
      <div v-if="recommendedActivities.length > 0" class="recommend-section">
        <div class="recommend-title">💡 为你推荐</div>
        <div class="activity-grid">
          <article
            v-for="item in recommendedActivities"
            :key="'rec-' + item.id"
            class="activity-card"
            @click="openDetail(item)"
          >
            <div class="card-top">
              <span class="cat-tag" :style="{ background: categoryColor(item.category) + '18', color: categoryColor(item.category) }">{{ item.category }}</span>
              <span class="reg-status" :class="getRegistrationStatus(item).cls">{{ getRegistrationStatus(item).text }}</span>
            </div>
            <h3 class="card-title">{{ item.title }}</h3>
            <div class="card-meta">
              <span class="meta-item">📅 {{ formatDate(item.startTime) }}</span>
              <span class="meta-item">📍 {{ item.location }}</span>
            </div>
            <div class="card-footer">
              <span class="org-name">{{ item.organizationName }}</span>
              <span class="recruit-info">{{ item.applicationCount || 0 }}/{{ item.recruitNumber }}人</span>
            </div>
          </article>
        </div>
      </div>
    </section>

    <!-- ========== 活动详情弹窗 ========== -->
    <Teleport to="body">
      <div v-if="showDetail && detailItem" class="modal-overlay" @click.self="closeDetail">
        <div class="modal-panel detail-panel">
          <button class="modal-close" @click="closeDetail">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>

          <div class="detail-header">
            <span class="cat-tag" :style="{ background: categoryColor(detailItem.category) + '18', color: categoryColor(detailItem.category) }">
              {{ detailItem.category }}
            </span>
            <span class="applied-tag" v-if="detailItem.applied">已报名</span>
          </div>

          <h2 class="detail-title">{{ detailItem.title }}</h2>
          <p class="detail-org">{{ detailItem.organizationName }}</p>

          <div class="detail-info-grid">
            <div class="info-item">
              <span class="info-label">活动时间</span>
              <span class="info-value">{{ formatFullDate(detailItem.startTime) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">活动地点</span>
              <span class="info-value">{{ detailItem.location }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">服务时长</span>
              <span class="info-value">{{ detailItem.serviceHours }} 小时</span>
            </div>
            <div class="info-item">
              <span class="info-label">招募人数</span>
              <span class="info-value">{{ detailItem.applicationCount || 0 }}/{{ detailItem.recruitNumber }} 人</span>
            </div>
          </div>

          <!-- 报名条件 -->
          <div class="detail-section" v-if="hasAdditionalConditions(detailItem)">
            <h4 class="section-label">报名条件</h4>
            <div class="conditions-list">
              <div class="condition-item" v-if="detailItem.registrationStart || detailItem.registrationEnd">
                <span class="condition-icon">📅</span>
                <span class="condition-text">
                  报名时间：{{ detailItem.registrationStart ? formatDateTime(detailItem.registrationStart) : "立即" }}
                  ~ {{ detailItem.registrationEnd ? formatDateTime(detailItem.registrationEnd) : "长期有效" }}
                </span>
              </div>
              <div class="condition-item" v-if="detailItem.minAge || detailItem.maxAge">
                <span class="condition-icon">🎂</span>
                <span class="condition-text">
                  年龄要求：{{ detailItem.minAge || 0 }} ~ {{ detailItem.maxAge || "不限" }} 岁
                </span>
              </div>
              <div class="condition-item" v-if="detailItem.identityRequirement">
                <span class="condition-icon">👤</span>
                <span class="condition-text">身份要求：{{ detailItem.identityRequirement }}</span>
              </div>
              <div class="condition-item" v-if="detailItem.additionalConditions">
                <span class="condition-icon">📋</span>
                <span class="condition-text">附加条件：{{ detailItem.additionalConditions }}</span>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-label">活动内容</h4>
            <p class="detail-content">{{ detailItem.content }}</p>
          </div>

          <template v-if="isLoggedIn">
            <button
              v-if="!detailItem.applied"
              class="apply-button"
              :class="{ disabled: getRegistrationStatus(detailItem).cls !== 'status-ok' }"
              :disabled="getRegistrationStatus(detailItem).cls !== 'status-ok'"
              @click="openConfirm"
            >
              {{ getRegistrationStatus(detailItem).text === "报名中" ? "报名参加" : getRegistrationStatus(detailItem).text }}
            </button>
            <button v-else class="applied-button" disabled>
              已报名
            </button>
          </template>
          <button v-else class="apply-button" style="background: var(--gold);" @click="router.push('/login')">
            登录后报名
          </button>
        </div>
      </div>
    </Teleport>

    <!-- ========== 报名确认弹窗 ========== -->
    <Teleport to="body">
      <div v-if="showConfirm && confirmItem" class="modal-overlay" @click.self="closeConfirm">
        <div class="modal-panel confirm-panel">
          <div class="confirm-icon">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
          </div>
          <h3 class="confirm-title">确认报名</h3>
          <div class="confirm-summary">
            <div class="summary-row">
              <span class="summary-label">活动</span>
              <span class="summary-value">{{ confirmItem.title }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">时间</span>
              <span class="summary-value">{{ formatFullDate(confirmItem.startTime) }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">地点</span>
              <span class="summary-value">{{ confirmItem.location }}</span>
            </div>
            <div class="summary-row">
              <span class="summary-label">组织</span>
              <span class="summary-value">{{ confirmItem.organizationName }}</span>
            </div>
          </div>

          <!-- 报名条件提醒 -->
          <div class="confirm-conditions" v-if="hasAdditionalConditions(confirmItem)">
            <h4 class="section-label" style="text-align: left; margin-bottom: 8px; color: var(--text);">报名须知</h4>
            <div class="conditions-list" style="text-align: left;">
              <div class="condition-item" v-if="confirmItem.identityRequirement">
                <span class="condition-icon">👤</span>
                <span class="condition-text">{{ confirmItem.identityRequirement }}</span>
              </div>
              <div class="condition-item" v-if="confirmItem.additionalConditions">
                <span class="condition-icon">📋</span>
                <span class="condition-text">{{ confirmItem.additionalConditions }}</span>
              </div>
            </div>
          </div>

          <div class="confirm-actions">
            <button class="secondary-button" @click="closeConfirm">取消</button>
            <button class="primary-button" @click="submitApply" :disabled="submitting">
              {{ submitting ? "提交中..." : "确认报名" }}
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- ========== 报名结果弹窗 ========== -->
    <Teleport to="body">
      <div v-if="showResult && resultData" class="modal-overlay" @click.self="closeResult">
        <div class="modal-panel result-panel">
          <div class="result-icon pending-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
          </div>
          <h3 class="result-title">报名已提交</h3>
          <div class="result-status">待审核</div>
          <p class="result-msg">{{ resultData.auditMsg || "您的报名申请已成功提交，请等待组织审核。" }}</p>
          <div class="result-actions">
            <button class="primary-button" @click="goToApplications">查看我的报名</button>
            <button class="secondary-button" @click="closeResult">继续浏览</button>
          </div>
        </div>
      </div>
    </Teleport>

  </div>

  <!-- 加载状态 -->
  <div v-else class="loading-state">
    <div class="loader"></div>
    <p>加载中...</p>
  </div>
</template>

<style scoped>
/* ===== Section Title ===== */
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

/* ===== Filter Bar ===== */
/* ===== Search Section ===== */
.search-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.search-bar-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 4px 4px 16px;
  border-radius: 12px;
  border: 1px solid var(--line);
  background: var(--surface);
}
.search-input {
  flex: 1;
  padding: 10px 0;
  font-size: 14px;
  background: none;
  border: none;
  outline: none;
  color: var(--text);
}
.search-input::placeholder {
  color: var(--muted);
  opacity: 0.7;
}
.filter-toggle-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  color: var(--muted);
  background: rgba(0,0,0,0.03);
  transition: all 0.2s;
}
.filter-toggle-btn:hover {
  background: rgba(0,0,0,0.06);
  color: var(--text);
}
.filter-toggle-btn.active {
  color: var(--teal-deep);
  background: rgba(30,111,103,0.08);
}

/* ===== Filter Panel ===== */
.filter-panel {
  padding: 16px;
  border-radius: 12px;
  background: var(--surface);
  border: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  gap: 14px;
  animation: slideDown 0.2s ease;
}
@keyframes slideDown {
  from { opacity: 0; transform: translateY(-8px); }
  to { opacity: 1; transform: translateY(0); }
}
.filter-group {
  display: flex;
  align-items: center;
  gap: 12px;
}
.filter-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text);
  min-width: 60px;
}
.filter-options {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
.filter-opt {
  padding: 5px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--muted);
  background: rgba(0,0,0,0.03);
  transition: all 0.15s;
}
.filter-opt:hover {
  background: rgba(0,0,0,0.06);
}
.filter-opt.active {
  color: #fff;
  background: var(--teal);
}
.reset-filter-btn {
  align-self: flex-end;
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--coral);
  background: rgba(239,122,82,0.08);
  transition: all 0.15s;
}
.reset-filter-btn:hover {
  background: rgba(239,122,82,0.15);
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 16px 20px;
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  border-radius: 16px;
  backdrop-filter: blur(18px);
  box-shadow: var(--shadow-md);
}
.filter-chip {
  padding: 7px 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 500;
  color: var(--muted);
  background: rgba(255,255,255,0.6);
  box-shadow: inset 0 0 0 1px rgba(30,111,103,0.08);
  transition: all 0.2s;
}
.filter-chip.active {
  color: #fff;
  background: var(--teal);
  box-shadow: none;
}
.filter-chip:hover:not(.active) {
  background: rgba(30,111,103,0.06);
}

/* ===== Activity Grid ===== */
.activity-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

/* ===== Activity Card ===== */
.activity-card {
  padding: 20px;
  border-radius: 16px;
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  box-shadow: 0 2px 12px rgba(88,58,34,0.06);
  backdrop-filter: blur(18px);
  cursor: pointer;
  transition: all 0.25s ease;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.activity-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(88,58,34,0.1);
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.cat-tag {
  display: inline-flex;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  line-height: 1.6;
}

.applied-tag {
  display: inline-flex;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #7d3d0d;
  background: #ffe7bf;
}

.reg-status {
  display: inline-flex;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  line-height: 1.4;
  color: var(--text);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--muted);
}
.meta-item svg {
  opacity: 0.5;
  flex-shrink: 0;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 8px;
  border-top: 1px solid rgba(109,77,50,0.08);
}
.org-name {
  font-size: 13px;
  color: var(--muted);
}
.recruit-info {
  font-size: 12px;
  font-weight: 600;
  color: var(--teal);
}

/* ===== Conditions ===== */
.conditions-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f8f6f3;
}
.condition-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  line-height: 1.5;
}
.condition-icon {
  flex-shrink: 0;
  font-size: 14px;
}
.condition-text {
  color: #3a322c;
}

.confirm-conditions {
  margin: 12px 0;
  padding: 12px;
  border-radius: 10px;
  background: #fff8e6;
  border: 1px solid #f0dba8;
}

/* ===== Empty State ===== */
.empty-state {
  padding: 40px 20px;
  text-align: center;
}
.empty-icon {
  opacity: 0.4;
  margin-bottom: 16px;
}
.empty-msg {
  color: var(--muted);
  font-size: 15px;
  margin-bottom: 16px;
  line-height: 1.6;
}
.retry-btn {
  padding: 8px 20px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  background: var(--teal);
}
.retry-btn:hover {
  background: var(--teal-deep);
}
.reset-cat-btn {
  padding: 8px 24px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: var(--gold);
  transition: all 0.2s;
}
.reset-cat-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(216,162,79,0.3);
}

/* ===== Recommended ===== */
.recommend-section {
  margin-top: 32px;
  text-align: left;
}
.recommend-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text);
  margin-bottom: 14px;
  text-align: center;
}

/* ===== Loading ===== */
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

/* ===== Modal Shared ===== */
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
  top: 16px;
  right: 16px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(0,0,0,0.04);
  color: var(--muted);
  transition: all 0.2s;
}
.modal-close:hover {
  background: rgba(0,0,0,0.08);
  color: var(--text);
  transform: none;
}

/* ===== Detail Panel ===== */
.detail-panel {
  width: 520px;
  max-width: 92vw;
  position: relative;
}
.detail-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}
.detail-title {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
  color: var(--text);
  margin-bottom: 4px;
}
.detail-org {
  font-size: 14px;
  color: var(--muted);
  margin-bottom: 20px;
}

.detail-info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 20px;
}
.info-item {
  padding: 12px 14px;
  border-radius: 10px;
  background: #f8f6f3;
}
.info-label {
  display: block;
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 4px;
  font-weight: 500;
}
.info-value {
  font-size: 14px;
  color: var(--text);
  font-weight: 600;
}

.detail-section {
  margin-bottom: 20px;
}
.section-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--muted);
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}
.detail-content {
  font-size: 14px;
  line-height: 1.7;
  color: #3a322c;
  white-space: pre-line;
}

.apply-button {
  width: 100%;
  padding: 12px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  background: var(--teal);
  transition: all 0.2s;
}
.apply-button:hover {
  background: var(--teal-deep);
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(30,111,103,0.25);
}
.apply-button.disabled {
  background: #aaa;
  cursor: not-allowed;
}
.apply-button.disabled:hover {
  transform: none;
  box-shadow: none;
}

.applied-button {
  width: 100%;
  padding: 12px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  color: var(--muted);
  background: #f0eeeb;
  cursor: not-allowed;
}

/* ===== Confirm Panel ===== */
.confirm-panel {
  width: 420px;
  max-width: 92vw;
  text-align: center;
}
.confirm-icon {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
  color: var(--teal);
}
.confirm-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 16px;
}
.confirm-summary {
  text-align: left;
  margin-bottom: 12px;
}
.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid rgba(109,77,50,0.06);
}
.summary-row:last-child {
  border-bottom: none;
}
.summary-label {
  font-size: 13px;
  color: var(--muted);
  font-weight: 500;
}
.summary-value {
  font-size: 14px;
  color: var(--text);
  font-weight: 600;
  text-align: right;
  max-width: 60%;
}

.confirm-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

/* ===== Result Panel ===== */
.result-panel {
  width: 380px;
  max-width: 92vw;
  text-align: center;
}
.result-icon {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}
.pending-icon {
  color: var(--gold);
}
.result-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px;
}
.result-status {
  display: inline-block;
  padding: 4px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  background: #fff3cd;
  color: #856404;
  margin-bottom: 14px;
}
.result-msg {
  font-size: 14px;
  color: var(--muted);
  line-height: 1.6;
  margin-bottom: 20px;
}
.result-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

/* ===== Buttons ===== */
.primary-button {
  padding: 10px 24px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: var(--teal);
  transition: all 0.2s;
}
.primary-button:hover {
  background: var(--teal-deep);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(30,111,103,0.2);
}
.primary-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.secondary-button {
  padding: 10px 24px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text);
  background: #f0eeeb;
  transition: all 0.2s;
}
.secondary-button:hover {
  background: #e5e2de;
  transform: translateY(-1px);
}

/* ===== Responsive ===== */
@media (max-width: 860px) {
  .activity-grid {
    grid-template-columns: 1fr;
  }
  .detail-info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
