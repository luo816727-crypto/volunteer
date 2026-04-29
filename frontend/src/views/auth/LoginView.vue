<script setup>
import { computed, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "../../stores/user";
import { loginApi, registerApi } from "../../api/modules";

const router = useRouter();
const userStore = useUserStore();

const mode = ref("login");
const loading = ref(false);
const activeRole = ref("VOLUNTEER");

const roles = [
  { key: "VOLUNTEER", title: "志愿者", desc: "报名活动、签到签退、查看工时" },
  { key: "ORGANIZATION", title: "志愿组织", desc: "发布活动、审核报名、处理工时" },
  { key: "ADMIN", title: "系统管理员", desc: "审核组织、管理用户、监督平台" }
];

const demoAccounts = [
  { role: "VOLUNTEER", label: "志愿者", username: "volunteer01", password: "123456" },
  { role: "ORGANIZATION", label: "志愿组织", username: "org001", password: "123456" },
  { role: "ADMIN", label: "系统管理员", username: "admin01", password: "123456" }
];

const loginForm = reactive({
  username: "volunteer01",
  password: "123456"
});

const registerForm = reactive({
  username: "",
  password: "",
  confirmPassword: "",
  realName: "",
  phone: "",
  email: ""
});

const isAdminRole = computed(() => activeRole.value === "ADMIN");
const currentRoleLabel = computed(() => roles.find((item) => item.key === activeRole.value)?.title || "志愿者");
const currentDemoAccount = computed(() => demoAccounts.find((item) => item.role === activeRole.value));

const setRole = (role) => {
  activeRole.value = role;
  if (role === "ADMIN") {
    mode.value = "login";
  }
  const demo = demoAccounts.find((item) => item.role === role);
  if (demo) {
    loginForm.username = demo.username;
    loginForm.password = demo.password;
  }
};

const switchMode = (value) => {
  if (isAdminRole.value && value === "register") {
    return;
  }
  mode.value = value;
};

const fillDemoAccount = () => {
  const demo = currentDemoAccount.value;
  if (!demo) return;
  loginForm.username = demo.username;
  loginForm.password = demo.password;
  mode.value = "login";
};

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    window.alert("请输入用户名和密码");
    return;
  }
  loading.value = true;
  try {
    const payload = {
      username: loginForm.username,
      password: loginForm.password,
      role: activeRole.value
    };
    const { data } = await loginApi(payload);
    userStore.setUser(data.data);
    // 根据角色跳转不同首页
    const home = { VOLUNTEER: "/dashboard", ORGANIZATION: "/org/dashboard", ADMIN: "/admin/dashboard" };
    router.push(home[activeRole.value] || "/");
  } catch (error) {
    window.alert(error?.response?.data?.message || "登录失败");
  } finally {
    loading.value = false;
  }
};

const handleRegister = async () => {
  if (isAdminRole.value) {
    window.alert("管理员账号不能在此注册");
    return;
  }
  if (!registerForm.username || !registerForm.password || !registerForm.realName || !registerForm.phone) {
    window.alert("请把注册信息填写完整");
    return;
  }
  if (registerForm.password !== registerForm.confirmPassword) {
    window.alert("两次输入的密码不一致");
    return;
  }
  loading.value = true;
  try {
    const payload = {
      username: registerForm.username,
      password: registerForm.password,
      realName: registerForm.realName,
      phone: registerForm.phone,
      email: registerForm.email,
      role: activeRole.value
    };
    const { data } = await registerApi(payload);
    userStore.setUser(data.data);
    const home = { VOLUNTEER: "/dashboard", ORGANIZATION: "/org/dashboard", ADMIN: "/admin/dashboard" };
    router.push(home[activeRole.value] || "/");
  } catch (error) {
    window.alert(error?.response?.data?.message || "注册失败");
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div class="login-scene-single">
    <div class="login-orb orb-left"></div>
    <div class="login-orb orb-right"></div>

    <div class="login-card">
      <!-- Brand -->
      <div class="login-card-brand">
        <div class="login-card-icon">VS</div>
        <div>
          <h1>志愿服务管理系统</h1>
          <p>志愿者 · 志愿组织 · 系统管理员</p>
        </div>
      </div>

      <!-- Role Selector -->
      <div class="login-role-strip">
        <button
          v-for="item in roles"
          :key="item.key"
          class="login-role-btn"
          :class="{ active: activeRole === item.key }"
          @click="setRole(item.key)"
        >
          {{ item.title }}
        </button>
      </div>

      <!-- Login / Register Tabs -->
      <div class="login-tab-bar">
        <button class="login-tab" :class="{ active: mode === 'login' }" @click="switchMode('login')">登录</button>
        <button
          class="login-tab"
          :class="{ active: mode === 'register', disabled: isAdminRole }"
          :disabled="isAdminRole"
          @click="switchMode('register')"
        >
          注册
        </button>
      </div>

      <!-- Login Form -->
      <div v-if="mode === 'login'" class="login-form-body">
        <div class="login-role-hint">
          <span>当前：</span>
          <strong>{{ currentRoleLabel }}</strong>
        </div>

        <label>
          <span>用户名</span>
          <input v-model="loginForm.username" placeholder="请输入用户名" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </label>

        <div class="login-demo-tip">
          <span>演示账号：{{ currentDemoAccount?.username }} / {{ currentDemoAccount?.password }}</span>
        </div>

        <button class="login-btn-primary" :disabled="loading" @click="handleLogin">
          {{ loading ? "登录中..." : "登录" }}
        </button>

        <div class="login-foot-actions">
          <button type="button" class="login-text-link" @click="fillDemoAccount">一键填入演示账号</button>
        </div>
      </div>

      <!-- Register Form -->
      <div v-else class="login-form-body">
        <div class="login-role-hint">
          <span>当前：</span>
          <strong>{{ currentRoleLabel }}</strong>
        </div>

        <label>
          <span>用户名</span>
          <input v-model="registerForm.username" placeholder="4-20位用户名" />
        </label>
        <label>
          <span>真实姓名</span>
          <input v-model="registerForm.realName" placeholder="请输入真实姓名" />
        </label>
        <div class="login-row-2">
          <label>
            <span>手机号</span>
            <input v-model="registerForm.phone" placeholder="请输入手机号" />
          </label>
          <label>
            <span>邮箱</span>
            <input v-model="registerForm.email" placeholder="请输入邮箱" />
          </label>
        </div>
        <label>
          <span>密码</span>
          <input v-model="registerForm.password" type="password" placeholder="6-20位密码" />
        </label>
        <label>
          <span>确认密码</span>
          <input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" />
        </label>

        <button class="login-btn-primary" :disabled="loading" @click="handleRegister">
          {{ loading ? "注册中..." : "注册并进入系统" }}
        </button>

        <div class="login-foot-actions">
          <button type="button" class="login-text-link" @click="switchMode('login')">已有账号？去登录</button>
        </div>
      </div>
    </div>
  </div>
</template>
