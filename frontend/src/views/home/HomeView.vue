<script setup>
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "../../stores/user";
import { publicBannersApi, publicActivitiesApi, publicNoticesApi, publicStatsApi, publicFeedbackApi } from "../../api/modules";

const router = useRouter();
const userStore = useUserStore();
const isLoggedIn = computed(() => !!userStore.token);

// ===== 轮播图 =====
const banners = ref([]);
const currentSlide = ref(0);
const slideTimer = ref(null);

// ===== 活动 =====
const activities = ref([]);
const loadingActivities = ref(true);
const keyword = ref("");
const activeCategory = ref("");

// ===== 统计 =====
const stats = ref({ totalVolunteers: 0, totalOrganizations: 0, totalActivities: 0, totalServiceHours: 0, totalParticipants: 0 });
const statsLoading = ref(true);

// ===== 公告 =====
const notices = ref([]);
const noticesLoading = ref(true);
const showNoticeModal = ref(false);
const selectedNotice = ref(null);

// ===== 反馈 =====
const feedbackForm = ref({ content: "", contact: "", type: "suggestion" });
const feedbackSubmitting = ref(false);
const feedbackDone = ref(false);

const categories = ["全部", "环保服务", "关爱帮扶", "文化教育", "赛事保障", "应急救援", "医疗健康", "社区服务", "大型活动"];

onMounted(() => {
  loadBanners();
  loadActivities();
  loadStats();
  loadNotices();
  startSlide();
});

// ===== 轮播 =====
const loadBanners = async () => {
  try {
    const { data } = await publicBannersApi();
    banners.value = data.data || [];
    // 如果没有 banner，使用默认占位
    if (banners.value.length === 0) {
      banners.value = [
        { title: "汇聚微光，照亮他人", subtitle: "加入志愿者行列，用行动传递温暖与力量", sortOrder: 1 },
        { title: "2026年度优秀志愿者评选", subtitle: "服务时长超过50小时即可获得提名", sortOrder: 2 },
        { title: "夏季大型志愿服务活动", subtitle: "环保行动、社区服务、文化教育等多类活动等您参与", sortOrder: 3 },
      ];
    }
  } catch (e) {
    // fallback banners
    banners.value = [
      { title: "汇聚微光，照亮他人", subtitle: "加入志愿者行列，用行动传递温暖与力量" },
      { title: "2026年度优秀志愿者评选", subtitle: "服务时长超过50小时即可获得提名" },
    ];
  }
};

const startSlide = () => {
  slideTimer.value = setInterval(() => {
    if (banners.value.length > 1) {
      currentSlide.value = (currentSlide.value + 1) % banners.value.length;
    }
  }, 5000);
};

const goSlide = (idx) => {
  currentSlide.value = idx;
  clearInterval(slideTimer.value);
  startSlide();
};

const prevSlide = () => {
  currentSlide.value = (currentSlide.value - 1 + banners.value.length) % banners.value.length;
  clearInterval(slideTimer.value);
  startSlide();
};

const nextSlide = () => {
  currentSlide.value = (currentSlide.value + 1) % banners.value.length;
  clearInterval(slideTimer.value);
  startSlide();
};

// ===== 活动 =====
const loadActivities = async () => {
  loadingActivities.value = true;
  try {
    const params = {};
    if (keyword.value.trim()) params.keyword = keyword.value.trim();
    if (activeCategory.value && activeCategory.value !== "全部") params.category = activeCategory.value;
    const { data } = await publicActivitiesApi(params);
    activities.value = data.data || [];
  } catch (e) {
    console.error(e);
  } finally {
    loadingActivities.value = false;
  }
};

const setCategory = (cat) => {
  activeCategory.value = cat === "全部" ? "" : cat;
  loadActivities();
};

const doSearch = () => {
  loadActivities();
};

const goActivity = (id) => {
  if (isLoggedIn.value) {
    router.push(`/activities?highlight=${id}`);
  } else {
    router.push(`/login?redirect=/activities`);
  }
};

const formatDate = (time) => {
  if (!time) return "";
  const d = new Date(time);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};

// ===== 统计 =====
const loadStats = async () => {
  try {
    const { data } = await publicStatsApi();
    stats.value = data.data;
  } catch (e) {
    console.error(e);
  } finally {
    statsLoading.value = false;
  }
};

// ===== 公告 =====
const loadNotices = async () => {
  try {
    const { data } = await publicNoticesApi();
    notices.value = data.data || [];
  } catch (e) {
    console.error(e);
  } finally {
    noticesLoading.value = false;
  }
};

const openNotice = (notice) => {
  selectedNotice.value = notice;
  showNoticeModal.value = true;
};

const closeNotice = () => {
  showNoticeModal.value = false;
  selectedNotice.value = null;
};

// ===== 反馈 =====
const submitFeedback = async () => {
  if (!feedbackForm.value.content.trim()) {
    alert("请输入反馈内容");
    return;
  }
  feedbackSubmitting.value = true;
  try {
    await publicFeedbackApi({
      content: feedbackForm.value.content,
      contact: feedbackForm.value.contact,
      type: feedbackForm.value.type,
      volunteerId: userStore.userId || undefined
    });
    feedbackDone.value = true;
  } catch (e) {
    alert(e?.response?.data?.message || "提交失败，请稍后重试");
  } finally {
    feedbackSubmitting.value = false;
  }
};

const resetFeedback = () => {
  feedbackForm.value = { content: "", contact: "", type: "suggestion" };
  feedbackDone.value = false;
};

const formatPublishDate = (t) => {
  if (!t) return "";
  const d = new Date(t);
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`;
};

const formatFullDate = (time) => {
  if (!time) return "";
  const d = new Date(time);
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};

const categoryColor = (cat) => {
  const map = {
    "环保服务": "#1e6f67", "关爱帮扶": "#ef7a52", "文化教育": "#d8a24f",
    "赛事保障": "#4a8db7", "应急救援": "#c0392b", "医疗健康": "#27ae60",
    "社区服务": "#8e44ad", "大型活动": "#e67e22"
  };
  return map[cat] || "#6f6257";
};
</script>

<template>
  <div class="home-page">

    <!-- ===== Banner 轮播 ===== -->
    <section class="carousel-section" v-if="banners.length > 0">
      <div class="carousel-track" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
        <div class="carousel-slide" v-for="(banner, idx) in banners" :key="idx">
          <div class="slide-bg" :style="{ background: `linear-gradient(135deg, ${['#1a6b63,#2d8a7a','#8b5cf6,#6d28d9','#e67e22,#d35400'][idx % 3]})` }"></div>
          <div class="slide-content">
            <h2>{{ banner.title }}</h2>
            <p>{{ banner.subtitle }}</p>
            <button class="slide-btn" @click="banner.linkUrl ? router.push(banner.linkUrl) : null">
              {{ banner.linkUrl ? '了解更多' : '汇聚微光' }}
            </button>
          </div>
        </div>
      </div>
      <!-- 导航按钮 -->
      <button class="carousel-btn carousel-prev" @click="prevSlide">‹</button>
      <button class="carousel-btn carousel-next" @click="nextSlide">›</button>
      <!-- 指示器 -->
      <div class="carousel-dots">
        <span
          v-for="(_, idx) in banners"
          :key="idx"
          class="dot"
          :class="{ active: currentSlide === idx }"
          @click="goSlide(idx)"
        ></span>
      </div>
    </section>

    <!-- ===== 平台数据统计 ===== -->
    <section class="section stats-section">
      <div class="section-header">
        <h3>平台数据</h3>
        <p>用数据见证公益力量</p>
      </div>
      <div class="stats-grid">
        <div class="stat-card" v-if="!statsLoading">
          <div class="stat-number">{{ stats.totalVolunteers }}</div>
          <div class="stat-label">注册志愿者</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ stats.totalParticipants }}</div>
          <div class="stat-label">参与人次</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ stats.totalActivities }}</div>
          <div class="stat-label">发布活动</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ stats.totalServiceHours }}</div>
          <div class="stat-label">累计服务时长</div>
        </div>
        <div class="stat-card">
          <div class="stat-number">{{ stats.totalOrganizations }}</div>
          <div class="stat-label">入驻组织</div>
        </div>
      </div>
    </section>

    <!-- ===== 活动展示区 ===== -->
    <section class="section activities-section">
      <div class="section-header">
        <h3>志愿活动</h3>
        <p>浏览并报名参与各类志愿服务</p>
      </div>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <div class="search-input-wrap">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="opacity:0.4; flex-shrink:0;"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <input
            v-model="keyword"
            placeholder="搜索活动名称或地点..."
            @keyup.enter="doSearch"
          />
          <button class="search-btn" @click="doSearch">搜索</button>
        </div>
      </div>

      <!-- 分类筛选项 -->
      <div class="category-bar">
        <button
          v-for="cat in categories"
          :key="cat"
          class="cat-chip"
          :class="{ active: (cat === '全部' && !activeCategory) || activeCategory === cat }"
          @click="setCategory(cat)"
        >{{ cat }}</button>
      </div>

      <!-- 活动卡片列表 -->
      <div class="activity-grid" v-if="!loadingActivities && activities.length > 0">
        <article
          v-for="item in activities"
          :key="item.id"
          class="activity-card"
          @click="goActivity(item.id)"
        >
          <div class="card-top">
            <span class="cat-tag" :style="{ background: categoryColor(item.category) + '18', color: categoryColor(item.category) }">
              {{ item.category }}
            </span>
            <span class="recruit-badge" :class="item.applicationCount >= item.recruitNumber ? 'full' : 'open'">
              {{ item.applicationCount >= item.recruitNumber ? '已满' : `${item.recruitNumber - item.applicationCount}个名额` }}
            </span>
          </div>
          <h4 class="card-title">{{ item.title }}</h4>
          <div class="card-org">{{ item.organizationName }}</div>
          <div class="card-meta">
            <span class="meta-item">📅 {{ formatDate(item.startTime) }}</span>
            <span class="meta-item">📍 {{ item.location }}</span>
          </div>
          <div v-if="item.content" class="card-desc">{{ item.content.length > 80 ? item.content.slice(0, 80) + '...' : item.content }}</div>
          <div class="card-footer">
            <span>{{ item.applicationCount || 0 }}/{{ item.recruitNumber }}人</span>
            <span>{{ item.serviceHours }}h</span>
          </div>
        </article>
      </div>
      <div v-else-if="!loadingActivities" class="empty-section">
        <p>暂无符合条件活动</p>
      </div>
      <div v-else class="empty-section">
        <p>加载中...</p>
      </div>
    </section>

    <!-- ===== 公告模块 ===== -->
    <section class="section notices-section">
      <div class="section-header">
        <h3>平台公告</h3>
        <p>实时掌握平台最新动态</p>
      </div>
      <div class="notices-list" v-if="!noticesLoading && notices.length > 0">
        <div
          v-for="notice in notices"
          :key="notice.id"
          class="notice-item"
          @click="openNotice(notice)"
        >
          <div class="notice-badge">公告</div>
          <div class="notice-info">
            <span class="notice-title">{{ notice.title }}</span>
            <span class="notice-date">{{ formatPublishDate(notice.publishTime) }}</span>
          </div>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="opacity:0.3; flex-shrink:0;"><polyline points="9 18 15 12 9 6"/></svg>
        </div>
      </div>
      <div v-else-if="!noticesLoading" class="empty-section">
        <p>暂无公告</p>
      </div>
    </section>

    <!-- ===== 反馈与投诉 ===== -->
    <section class="section feedback-section">
      <div class="section-header">
        <h3>反馈与投诉</h3>
        <p>您的意见是我们改进的动力</p>
      </div>
      <div class="feedback-card" v-if="!feedbackDone">
        <div class="feedback-type-bar">
          <button
            class="type-btn"
            :class="{ active: feedbackForm.type === 'suggestion' }"
            @click="feedbackForm.type = 'suggestion'"
          >💡 意见建议</button>
          <button
            class="type-btn"
            :class="{ active: feedbackForm.type === 'complaint' }"
            @click="feedbackForm.type = 'complaint'"
          >📢 投诉反馈</button>
        </div>
        <textarea
          v-model="feedbackForm.content"
          class="feedback-textarea"
          placeholder="请详细描述您的问题或建议..."
          rows="4"
        ></textarea>
        <div class="feedback-bottom">
          <input
            v-model="feedbackForm.contact"
            class="feedback-input"
            placeholder="联系方式（选填，手机号或邮箱）"
          />
          <button class="submit-btn" :disabled="feedbackSubmitting" @click="submitFeedback">
            {{ feedbackSubmitting ? "提交中..." : "提交反馈" }}
          </button>
        </div>
      </div>
      <div class="feedback-done" v-else>
        <div class="done-icon">✅</div>
        <h4>感谢您的反馈！</h4>
        <p>我们会认真对待每一条意见</p>
        <button class="ghost-button" @click="resetFeedback">继续提交</button>
      </div>
    </section>

    <!-- ===== 公告详情弹窗 ===== -->
    <Teleport to="body">
      <div v-if="showNoticeModal && selectedNotice" class="modal-overlay" @click.self="closeNotice">
        <div class="modal-card" style="max-width: 520px;">
          <div class="modal-header">
            <h3>{{ selectedNotice.title }}</h3>
            <button class="close-x" @click="closeNotice">✕</button>
          </div>
          <div class="modal-date">{{ formatFullDate(selectedNotice.publishTime) }}</div>
          <div class="modal-content">{{ selectedNotice.content }}</div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 40px;
  padding-bottom: 32px;
}

/* ===== Section ===== */
.section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.section-header {
  text-align: center;
}
.section-header h3 {
  font-size: 22px;
  font-weight: 700;
  color: var(--text);
  margin-bottom: 4px;
}
.section-header p {
  font-size: 14px;
  color: var(--muted);
}

/* ===== Carousel ===== */
.carousel-section {
  position: relative;
  overflow: hidden;
  border-radius: 20px;
  background: #1a6b63;
  height: 280px;
}
.carousel-track {
  display: flex;
  transition: transform 0.6s ease;
  height: 100%;
}
.carousel-slide {
  min-width: 100%;
  height: 100%;
  position: relative;
  display: flex;
  align-items: center;
}
.slide-bg {
  position: absolute;
  inset: 0;
}
.slide-content {
  position: relative;
  z-index: 1;
  padding: 48px;
  color: #fff;
  max-width: 600px;
}
.slide-content h2 {
  font-size: 32px;
  font-weight: 800;
  margin-bottom: 12px;
  line-height: 1.2;
}
.slide-content p {
  font-size: 16px;
  opacity: 0.85;
  margin-bottom: 24px;
  line-height: 1.6;
}
.slide-btn {
  padding: 10px 28px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(4px);
  transition: all 0.2s;
}
.slide-btn:hover {
  background: rgba(255,255,255,0.3);
}
.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255,255,255,0.15);
  color: #fff;
  font-size: 24px;
  z-index: 2;
  transition: background 0.2s;
}
.carousel-btn:hover { background: rgba(255,255,255,0.3); }
.carousel-prev { left: 16px; }
.carousel-next { right: 16px; }
.carousel-dots {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  z-index: 2;
}
.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255,255,255,0.4);
  cursor: pointer;
  transition: all 0.2s;
}
.dot.active {
  width: 24px;
  border-radius: 4px;
  background: #fff;
}

/* ===== Stats ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}
.stat-card {
  padding: 28px 16px;
  text-align: center;
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  border-radius: 16px;
  backdrop-filter: blur(18px);
  box-shadow: 0 2px 12px rgba(88,58,34,0.04);
}
.stat-number {
  font-size: 32px;
  font-weight: 800;
  color: var(--teal-deep);
  margin-bottom: 6px;
}
.stat-label {
  font-size: 13px;
  color: var(--muted);
  font-weight: 500;
}

/* ===== Search ===== */
.search-bar {
  max-width: 480px;
  margin: 0 auto;
  width: 100%;
}
.search-input-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 4px 4px 16px;
  border-radius: 12px;
  border: 1px solid var(--line);
  background: var(--surface);
}
.search-input-wrap input {
  flex: 1;
  padding: 10px 0;
  font-size: 14px;
  background: none;
  border: none;
  outline: none;
  color: var(--text);
}
.search-btn {
  padding: 8px 20px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  background: var(--teal);
  transition: all 0.2s;
}
.search-btn:hover {
  background: var(--teal-deep);
}

/* ===== Category Bar ===== */
.category-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}
.cat-chip {
  padding: 6px 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 500;
  color: var(--muted);
  background: var(--surface);
  border: 1px solid var(--line);
  transition: all 0.2s;
}
.cat-chip.active {
  color: #fff;
  background: var(--teal);
  border-color: var(--teal);
}
.cat-chip:hover:not(.active) {
  border-color: var(--teal);
  color: var(--teal);
}

/* ===== Activity Grid ===== */
.activity-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.activity-card {
  padding: 20px;
  border-radius: 16px;
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  box-shadow: 0 2px 12px rgba(88,58,34,0.04);
  cursor: pointer;
  transition: all 0.25s ease;
  display: flex;
  flex-direction: column;
  gap: 10px;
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
.recruit-badge {
  display: inline-flex;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}
.recruit-badge.open {
  color: var(--teal-deep);
  background: rgba(30,111,103,0.1);
}
.recruit-badge.full {
  color: var(--coral);
  background: rgba(239,122,82,0.1);
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text);
  line-height: 1.4;
}
.card-org {
  font-size: 13px;
  color: var(--muted);
}
.card-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.meta-item {
  font-size: 13px;
  color: var(--muted);
}
.card-desc {
  font-size: 13px;
  color: var(--muted);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.card-footer {
  display: flex;
  justify-content: space-between;
  padding-top: 8px;
  border-top: 1px solid rgba(0,0,0,0.06);
  font-size: 13px;
  font-weight: 600;
  color: var(--teal);
}

/* ===== Notices ===== */
.notices-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 680px;
  margin: 0 auto;
  width: 100%;
}
.notice-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 12px;
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  cursor: pointer;
  transition: all 0.2s;
}
.notice-item:hover {
  background: rgba(30,111,103,0.04);
}
.notice-badge {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  background: var(--teal);
  flex-shrink: 0;
}
.notice-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.notice-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-date {
  font-size: 12px;
  color: var(--muted);
}

/* ===== Feedback ===== */
.feedback-card {
  max-width: 560px;
  margin: 0 auto;
  width: 100%;
  padding: 24px;
  border-radius: 16px;
  background: var(--surface);
  border: 1px solid rgba(255,255,255,0.72);
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.feedback-type-bar {
  display: flex;
  gap: 10px;
}
.type-btn {
  flex: 1;
  padding: 10px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--muted);
  background: rgba(0,0,0,0.03);
  transition: all 0.2s;
}
.type-btn.active {
  color: var(--teal-deep);
  background: rgba(30,111,103,0.08);
  font-weight: 600;
}
.feedback-textarea {
  width: 100%;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid var(--line);
  font-size: 14px;
  font-family: inherit;
  background: rgba(255,255,255,0.6);
  resize: vertical;
  box-sizing: border-box;
}
.feedback-bottom {
  display: flex;
  gap: 10px;
}
.feedback-input {
  flex: 1;
  padding: 10px 14px;
  border-radius: 10px;
  border: 1px solid var(--line);
  font-size: 14px;
  background: rgba(255,255,255,0.6);
}
.submit-btn {
  padding: 10px 24px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  background: var(--teal);
  transition: all 0.2s;
  white-space: nowrap;
}
.submit-btn:hover {
  background: var(--teal-deep);
}
.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.feedback-done {
  max-width: 560px;
  margin: 0 auto;
  width: 100%;
  padding: 48px 24px;
  text-align: center;
  background: var(--surface);
  border-radius: 16px;
}
.done-icon {
  font-size: 40px;
  margin-bottom: 12px;
}
.feedback-done h4 {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
}
.feedback-done p {
  color: var(--muted);
  margin-bottom: 20px;
}
.ghost-button {
  padding: 8px 20px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text);
  border: 1px solid var(--line);
  transition: all 0.2s;
}
.ghost-button:hover {
  border-color: var(--teal);
  color: var(--teal);
}

/* ===== Modal ===== */
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.3);
  display: flex; align-items: center; justify-content: center; z-index: 200;
}
.modal-card {
  background: #fff; border-radius: 20px; padding: 28px 24px;
  width: 90vw; max-height: 80vh; overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15);
  animation: modalIn 0.2s ease;
}
@keyframes modalIn {
  from { opacity: 0; transform: scale(0.95) translateY(8px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.modal-header h3 {
  font-size: 18px;
  font-weight: 700;
}
.close-x {
  width: 32px; height: 32px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 50%;
  color: var(--muted);
  font-size: 18px;
}
.close-x:hover {
  background: rgba(0,0,0,0.05);
  color: var(--text);
}
.modal-date {
  font-size: 13px;
  color: var(--muted);
  margin-bottom: 16px;
}
.modal-content {
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-line;
}

/* ===== Empty ===== */
.empty-section {
  padding: 40px;
  text-align: center;
  color: var(--muted);
}

/* ===== Responsive ===== */
@media (max-width: 900px) {
  .activity-grid { grid-template-columns: repeat(2, 1fr); }
  .stats-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 640px) {
  .activity-grid { grid-template-columns: 1fr; }
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .carousel-section { height: 200px; }
  .slide-content { padding: 28px; }
  .slide-content h2 { font-size: 22px; }
}
</style>
