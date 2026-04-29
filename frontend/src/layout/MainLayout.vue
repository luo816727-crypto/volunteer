<script setup>
import { computed, ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "../stores/user";
import { volunteerApplicationsApi, orgDashboardApi } from "../api/modules";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const isLoggedIn = computed(() => !!userStore.token);
const isOrg = computed(() => userStore.role === "ORGANIZATION");
const isAdmin = computed(() => userStore.role === "ADMIN");

const showUserMenu = ref(false);
const showMobileMenu = ref(false);
const unreadCount = ref(0);

const userAvatar = computed(() => (userStore.realName || userStore.username || "?").charAt(0).toUpperCase());
const displayName = computed(() => userStore.realName || userStore.username || "用户");

// 检查未读通知
onMounted(async () => {
  if (!isLoggedIn.value || !userStore.userId) return;
  try {
    if (!isOrg.value && !isAdmin.value) {
      const { data } = await volunteerApplicationsApi(userStore.userId);
      const apps = data.data || [];
      // 报名有审核结果的（已通过/已拒绝）算未读通知
      unreadCount.value = apps.filter(a => a.auditStatus === 1 || a.auditStatus === 2).length;
    }
  } catch (e) {
    // silent
  }
});

const navLinks = [
  { label: "首页", path: "/", exact: true },
  { label: "活动信息", path: "/activities" },
  { label: "平台公告", path: "/notices" },
  { label: "个人中心", path: isLoggedIn.value ? "/profile" : "/login" },
];

const isActive = (link) => {
  if (link.exact) return route.path === link.path;
  return route.path.startsWith(link.path);
};

const goPage = (path) => {
  router.push(path);
  showMobileMenu.value = false;
  showUserMenu.value = false;
};

const handleLogout = () => {
  userStore.clearUser();
  showUserMenu.value = false;
  router.push("/");
};
</script>

<template>
  <div class="platform-shell">
    <!-- ===== 顶部导航栏（登录前后完全一致） ===== -->
    <header class="top-nav">
      <div class="nav-inner">
        <!-- 品牌标识 -->
        <div class="brand" @click="goPage('/')">
          <svg width="26" height="26" viewBox="0 0 32 32" fill="none">
            <circle cx="16" cy="16" r="14" fill="var(--teal)" opacity="0.2"/>
            <path d="M16 6C12 6 8 10 8 16s4 10 8 10 8-4 8-10-4-10-8-10z" fill="var(--teal)" opacity="0.5"/>
            <path d="M16 10c-2 0-4 2.5-4 6s2 6 4 6 4-2.5 4-6-2-6-4-6z" fill="var(--teal)"/>
            <circle cx="16" cy="16" r="2" fill="#fff"/>
          </svg>
          <span class="brand-name">微光志愿平台</span>
        </div>

        <!-- 导航链接（登录前后一致） -->
        <nav class="nav-links desktop-only">
          <button
            v-for="link in navLinks"
            :key="link.label"
            class="nav-link"
            :class="{ active: isActive(link) }"
            @click="goPage(link.path)"
          >{{ link.label }}</button>
        </nav>

        <!-- 右上角：唯一变化区域 -->
        <div class="nav-right desktop-only">
          <template v-if="isLoggedIn">
            <div class="user-trigger" @click.stop="showUserMenu = !showUserMenu">
              <div class="nav-avatar">
                {{ userAvatar }}
                <span v-if="unreadCount > 0" class="badge-dot"></span>
              </div>
              <span class="nav-username">{{ displayName }}</span>
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="opacity:0.5"><polyline points="6 9 12 15 18 9"/></svg>
            </div>
            <div v-if="showUserMenu" class="user-dropdown" @click.stop>
              <div class="dropdown-header">
                <div class="dropdown-avatar">{{ userAvatar }}</div>
                <div>
                  <strong>{{ displayName }}</strong>
                  <span style="font-size:12px; color:var(--muted);">{{ isAdmin ? "管理员" : isOrg ? "志愿组织" : "志愿者" }}</span>
                </div>
              </div>
              <div class="dropdown-divider"></div>
              <template v-if="isAdmin">
                <button class="dropdown-item" @click="goPage('/admin/dashboard')">管理后台</button>
              </template>
              <template v-else-if="isOrg">
                <button class="dropdown-item" @click="goPage('/org/dashboard')">管理后台</button>
                <button class="dropdown-item" @click="goPage('/org/profile')">个人中心</button>
              </template>
              <template v-else>
                <button class="dropdown-item" @click="goPage('/dashboard')">志愿者首页</button>
                <button class="dropdown-item" @click="goPage('/applications')">
                  我的报名
                  <span v-if="unreadCount > 0" class="badge-text">{{ unreadCount }}</span>
                </button>
                <button class="dropdown-item" @click="goPage('/profile')">个人中心</button>
              </template>
              <div class="dropdown-divider"></div>
              <button class="dropdown-item logout-item" @click="handleLogout">退出登录</button>
            </div>
          </template>
          <template v-else>
            <button class="nav-btn ghost-btn" @click="goPage('/login')">登录</button>
            <button class="nav-btn primary-btn" @click="goPage('/login?register=1')">注册</button>
          </template>
        </div>

        <!-- 移动端汉堡 -->
        <button class="mobile-menu-btn desktop-hidden" @click="showMobileMenu = !showMobileMenu">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
          </svg>
        </button>
      </div>

      <!-- 移动端菜单 -->
      <div v-if="showMobileMenu" class="mobile-menu">
        <button v-for="link in navLinks" :key="link.label" class="mobile-nav-link" :class="{ active: isActive(link) }" @click="goPage(link.path)">{{ link.label }}</button>
        <div class="mobile-divider"></div>
        <template v-if="isLoggedIn">
          <template v-if="isAdmin">
            <button class="mobile-nav-link" @click="goPage('/admin/dashboard')">管理后台</button>
          </template>
          <template v-else-if="isOrg">
            <button class="mobile-nav-link" @click="goPage('/org/dashboard')">管理后台</button>
            <button class="mobile-nav-link" @click="goPage('/org/profile')">个人中心</button>
          </template>
          <template v-else>
            <button class="mobile-nav-link" @click="goPage('/dashboard')">志愿者首页</button>
            <button class="mobile-nav-link" @click="goPage('/applications')">我的报名</button>
            <button class="mobile-nav-link" @click="goPage('/profile')">个人中心</button>
          </template>
          <button class="mobile-nav-link logout-link" @click="handleLogout">退出登录</button>
        </template>
        <template v-else>
          <button class="mobile-nav-link" @click="goPage('/login')">登录</button>
          <button class="mobile-nav-link" @click="goPage('/login?register=1')">注册</button>
        </template>
      </div>
    </header>

    <!-- 下拉遮罩 -->
    <div v-if="showUserMenu" class="overlay" @click="showUserMenu = false"></div>

    <!-- ===== 主内容区（登录前后完全一致） ===== -->
    <main class="platform-main">
      <router-view />
    </main>

    <!-- ===== 页脚 ===== -->
    <footer class="platform-footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <svg width="18" height="18" viewBox="0 0 32 32" fill="none">
            <circle cx="16" cy="16" r="14" fill="var(--teal)" opacity="0.2"/>
            <path d="M16 6C12 6 8 10 8 16s4 10 8 10 8-4 8-10-4-10-8-10z" fill="var(--teal)" opacity="0.5"/>
            <path d="M16 10c-2 0-4 2.5-4 6s2 6 4 6 4-2.5 4-6-2-6-4-6z" fill="var(--teal)"/>
            <circle cx="16" cy="16" r="2" fill="#fff"/>
          </svg>
          <span>微光志愿平台</span>
        </div>
        <p class="footer-text">汇聚微光，照亮他人 —— 让每一份善意都有回响</p>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.platform-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg);
}

/* ===== 顶部导航 ===== */
.top-nav {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255,255,255,0.92);
  backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(0,0,0,0.06);
}
.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 24px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}
.brand svg { flex-shrink: 0; }
.brand-name {
  font-size: 17px;
  font-weight: 700;
  color: var(--teal-deep);
  letter-spacing: 0.02em;
}

/* 导航链接 */
.nav-links {
  display: flex;
  gap: 4px;
  flex: 1;
}
.nav-link {
  padding: 7px 14px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--muted);
  transition: all 0.2s;
}
.nav-link:hover {
  color: var(--text);
  background: rgba(0,0,0,0.04);
}
.nav-link.active {
  color: var(--teal-deep);
  background: rgba(30,111,103,0.08);
  font-weight: 600;
}

/* 右上角用户区域 */
.nav-right {
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
  flex-shrink: 0;
}
.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s;
}
.user-trigger:hover {
  background: rgba(0,0,0,0.04);
}
.nav-avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  font-size: 14px;
  font-weight: 700;
  color: var(--teal-deep);
  background: linear-gradient(135deg, #f8c26e 0%, #fff1d6 100%);
  flex-shrink: 0;
  position: relative;
}
.badge-dot {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--coral);
  border: 2px solid #fff;
}
.badge-text {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 9px;
  font-size: 11px;
  font-weight: 700;
  color: #fff;
  background: var(--coral);
  margin-left: 6px;
}
.nav-username {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.nav-btn {
  padding: 8px 20px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.2s;
}
.ghost-btn {
  color: var(--text);
  background: rgba(0,0,0,0.04);
}
.ghost-btn:hover { background: rgba(0,0,0,0.08); }
.primary-btn {
  color: #fff;
  background: var(--teal);
}
.primary-btn:hover {
  background: var(--teal-deep);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(30,111,103,0.25);
}

/* 下拉菜单 */
.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  width: 200px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 12px 40px rgba(0,0,0,0.12);
  overflow: hidden;
  z-index: 101;
  animation: dropIn 0.15s ease;
}
@keyframes dropIn {
  from { opacity: 0; transform: translateY(-6px); }
  to { opacity: 1; transform: translateY(0); }
}
.dropdown-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
}
.dropdown-avatar {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  font-size: 16px;
  font-weight: 700;
  color: var(--teal-deep);
  background: linear-gradient(135deg, #f8c26e 0%, #fff1d6 100%);
  flex-shrink: 0;
}
.dropdown-divider { height: 1px; background: rgba(0,0,0,0.06); }
.dropdown-item {
  display: block;
  width: 100%;
  padding: 12px 16px;
  font-size: 14px;
  text-align: left;
  color: var(--text);
  transition: background 0.15s;
}
.dropdown-item:hover { background: rgba(0,0,0,0.04); }
.logout-item { color: var(--coral); }
.overlay { position: fixed; inset: 0; z-index: 99; }

/* ===== 主内容区 ===== */
.platform-main {
  flex: 1;
  padding: 24px 32px;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  box-sizing: border-box;
}

/* ===== 页脚 ===== */
.platform-footer {
  padding: 28px 24px;
  border-top: 1px solid rgba(0,0,0,0.06);
  background: rgba(0,0,0,0.02);
}
.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 8px;
  text-align: center;
}
.footer-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--teal-deep);
}
.footer-text { font-size: 13px; color: var(--muted); }

/* ===== 移动端 ===== */
.desktop-hidden { display: none; }
.mobile-menu-btn {
  padding: 6px;
  border-radius: 8px;
  color: var(--text);
  margin-left: auto;
}
.mobile-menu-btn:hover { background: rgba(0,0,0,0.04); }
.mobile-menu {
  padding: 8px 16px 16px;
  border-top: 1px solid rgba(0,0,0,0.06);
}
.mobile-nav-link {
  display: block;
  width: 100%;
  padding: 12px 16px;
  border-radius: 10px;
  font-size: 15px;
  text-align: left;
  color: var(--text);
}
.mobile-nav-link:hover { background: rgba(0,0,0,0.04); }
.mobile-nav-link.active { color: var(--teal-deep); font-weight: 600; }
.mobile-divider { height: 1px; margin: 8px 0; background: rgba(0,0,0,0.06); }
.logout-link { color: var(--coral); }

@media (max-width: 768px) {
  .desktop-only { display: none !important; }
  .desktop-hidden { display: flex; }
  .platform-main { padding: 16px; }
  .nav-inner { gap: 12px; padding: 0 12px; }
}
@media (min-width: 769px) {
  .desktop-hidden { display: none !important; }
}
</style>
