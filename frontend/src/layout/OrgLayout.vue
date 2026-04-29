<script setup>
import { computed, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "../stores/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const showUserMenu = ref(false);
const sidebarOpen = ref(false);

const userAvatar = computed(() => (userStore.realName || userStore.username || "?").charAt(0).toUpperCase());
const displayName = computed(() => userStore.realName || userStore.username || "用户");

const sidebarMenus = [
  { icon: "📊", label: "数据概览", path: "/org/dashboard" },
  { icon: "📋", label: "活动管理", path: "/org/activities" },
  { icon: "📝", label: "报名审核", path: "/org/applications" },
  { icon: "✅", label: "签到管理", path: "/org/attendance" },
  { icon: "⏱", label: "工时审核", path: "/org/appeals" },
  { icon: "📈", label: "数据统计", path: "/org/stats" },
  { icon: "⚙️", label: "个人中心", path: "/org/profile" },
  { icon: "📢", label: "平台公告", path: "/org/notices" },
  { icon: "💬", label: "意见反馈", path: "/org/feedback" },
];

const isActive = (path) => {
  if (path === "/org/dashboard") return route.path === "/org/dashboard";
  return route.path.startsWith(path);
};

const goPage = (path) => {
  router.push(path);
  sidebarOpen.value = false;
  showUserMenu.value = false;
};

const handleLogout = () => {
  userStore.clearUser();
  router.push("/");
};
</script>

<template>
  <div class="org-shell">
    <!-- ===== 顶部导航 ===== -->
    <header class="org-topnav">
      <div class="topnav-inner">
        <!-- 侧边栏切换（移动端） -->
        <button class="menu-toggle mobile-only" @click="sidebarOpen = !sidebarOpen">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
          </svg>
        </button>

        <!-- 品牌 -->
        <div class="brand" @click="goPage('/org/dashboard')">
          <svg width="24" height="24" viewBox="0 0 32 32" fill="none">
            <circle cx="16" cy="16" r="14" fill="var(--teal)" opacity="0.2"/>
            <path d="M16 6C12 6 8 10 8 16s4 10 8 10 8-4 8-10-4-10-8-10z" fill="var(--teal)" opacity="0.5"/>
            <path d="M16 10c-2 0-4 2.5-4 6s2 6 4 6 4-2.5 4-6-2-6-4-6z" fill="var(--teal)"/>
            <circle cx="16" cy="16" r="2" fill="#fff"/>
          </svg>
          <span class="brand-name">微光志愿平台</span>
        </div>

        <!-- 右侧：组织信息 -->
        <div class="topnav-right">
          <div class="user-trigger" @click.stop="showUserMenu = !showUserMenu">
            <div class="nav-avatar">{{ userAvatar }}</div>
            <span class="nav-username">{{ displayName }}</span>
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="opacity:0.5"><polyline points="6 9 12 15 18 9"/></svg>
          </div>
          <div v-if="showUserMenu" class="user-dropdown" @click.stop>
            <div class="dropdown-header">
              <div class="dropdown-avatar">{{ userAvatar }}</div>
              <div>
                <strong>{{ displayName }}</strong>
                <span style="font-size:12px; color:var(--muted);">志愿组织</span>
              </div>
            </div>
            <div class="dropdown-divider"></div>
            <button class="dropdown-item" @click="goPage('/org/profile')">个人中心</button>
            <button class="dropdown-item" @click="goPage('/')">返回首页</button>
            <div class="dropdown-divider"></div>
            <button class="dropdown-item logout-item" @click="handleLogout">退出登录</button>
          </div>
        </div>
      </div>
    </header>

    <!-- 下拉遮罩 -->
    <div v-if="showUserMenu" class="overlay" @click="showUserMenu = false"></div>
    <div v-if="sidebarOpen" class="overlay mobile-only" @click="sidebarOpen = false"></div>

    <!-- ===== 主体 ===== -->
    <div class="org-body">
      <!-- 侧边栏 -->
      <aside class="org-sidebar" :class="{ open: sidebarOpen }">
        <nav class="sidebar-menu">
          <button
            v-for="menu in sidebarMenus"
            :key="menu.path"
            class="sidebar-item"
            :class="{ active: isActive(menu.path) }"
            @click="goPage(menu.path)"
          >
            <span class="s-icon">{{ menu.icon }}</span>
            <span class="s-label">{{ menu.label }}</span>
          </button>
        </nav>
        <div class="sidebar-footer">
          <button class="sidebar-item logout-item" @click="handleLogout">
            <span class="s-icon">🚪</span>
            <span class="s-label">退出登录</span>
          </button>
        </div>
      </aside>

      <!-- 内容区 -->
      <main class="org-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.org-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg);
}

/* ===== 顶部导航 ===== */
.org-topnav {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(0,0,0,0.06);
}
.topnav-inner {
  height: 60px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  gap: 24px;
  max-width: 1400px;
  margin: 0 auto;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}
.brand-name {
  font-size: 17px;
  font-weight: 700;
  color: var(--teal-deep);
}
.topnav-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  position: relative;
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
.user-trigger:hover { background: rgba(0,0,0,0.04); }
.nav-avatar {
  width: 32px; height: 32px;
  border-radius: 10px;
  display: grid; place-items: center;
  font-size: 14px; font-weight: 700;
  color: var(--teal-deep);
  background: linear-gradient(135deg, #f8c26e 0%, #fff1d6 100%);
  flex-shrink: 0;
}
.nav-username {
  font-size: 14px; font-weight: 600;
  color: var(--text);
  max-width: 120px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}

/* 下拉 */
.user-dropdown {
  position: absolute; top: 100%; right: 0; margin-top: 8px;
  width: 200px; background: #fff; border-radius: 14px;
  box-shadow: 0 12px 40px rgba(0,0,0,0.12); overflow: hidden; z-index: 101;
  animation: dropIn 0.15s ease;
}
@keyframes dropIn {
  from { opacity: 0; transform: translateY(-6px); }
  to { opacity: 1; transform: translateY(0); }
}
.dropdown-header {
  display: flex; align-items: center; gap: 12px; padding: 16px;
}
.dropdown-avatar {
  width: 40px; height: 40px; border-radius: 12px;
  display: grid; place-items: center;
  font-size: 16px; font-weight: 700;
  color: var(--teal-deep);
  background: linear-gradient(135deg, #f8c26e 0%, #fff1d6 100%);
  flex-shrink: 0;
}
.dropdown-divider { height: 1px; background: rgba(0,0,0,0.06); }
.dropdown-item {
  display: block; width: 100%; padding: 12px 16px;
  font-size: 14px; text-align: left; color: var(--text);
  transition: background 0.15s;
}
.dropdown-item:hover { background: rgba(0,0,0,0.04); }
.logout-item { color: var(--coral) !important; }
.overlay { position: fixed; inset: 0; z-index: 99; }

/* ===== 主体 ===== */
.org-body {
  flex: 1;
  display: flex;
  min-height: 0;
}

/* ===== 侧边栏 ===== */
.org-sidebar {
  width: 210px;
  min-width: 210px;
  background: rgba(255,255,255,0.7);
  border-right: 1px solid rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
  padding: 12px 0;
  height: calc(100vh - 60px);
  position: sticky;
  top: 60px;
  overflow-y: auto;
}
.sidebar-menu {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 0 8px;
}
.sidebar-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--muted);
  transition: all 0.15s;
  text-align: left;
  width: 100%;
}
.sidebar-item:hover {
  background: rgba(0,0,0,0.04);
  color: var(--text);
}
.sidebar-item.active {
  background: rgba(30,111,103,0.08);
  color: var(--teal-deep);
  font-weight: 600;
}
.s-icon {
  font-size: 16px;
  width: 20px;
  text-align: center;
  flex-shrink: 0;
}
.s-label {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.sidebar-footer {
  padding: 8px;
  border-top: 1px solid rgba(0,0,0,0.06);
  margin-top: 8px;
}
.sidebar-footer .logout-item:hover {
  background: rgba(239,122,82,0.08);
}

/* ===== 内容区 ===== */
.org-content {
  flex: 1;
  padding: 24px 32px;
  min-height: calc(100vh - 60px);
  max-width: 1000px;
  width: 100%;
  box-sizing: border-box;
}

/* ===== 移动端 ===== */
.mobile-only { display: none; }
.menu-toggle {
  padding: 6px; border-radius: 8px; color: var(--text); background: none;
}
.menu-toggle:hover { background: rgba(0,0,0,0.04); }

@media (max-width: 768px) {
  .mobile-only { display: flex; }
  .org-sidebar {
    position: fixed;
    top: 60px; left: 0; bottom: 0;
    z-index: 90;
    background: #fff;
    box-shadow: 4px 0 24px rgba(0,0,0,0.1);
    transition: transform 0.25s ease;
    transform: translateX(-100%);
    height: auto;
  }
  .org-sidebar.open {
    transform: translateX(0);
  }
  .org-content { padding: 16px; }
  .topnav-inner { padding: 0 12px; }
}
@media (min-width: 769px) {
  .mobile-only { display: none !important; }
}
</style>
