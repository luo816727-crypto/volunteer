<script setup>
import { ref, reactive, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { volunteerProfileApi, volunteerUpdateProfileApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const saving = ref(false);
const editing = ref(false);

const profile = ref({
  id: 0, realName: "", username: "", phone: "", email: "",
  totalServiceHours: "0", completedActivities: 0,
  pendingActivities: 0, pendingAppeals: 0,
  badges: [], createTime: null
});

const editForm = reactive({ phone: "", email: "" });

onMounted(async () => {
  try {
    const { data } = await volunteerProfileApi(userStore.userId);
    profile.value = data.data;
    editForm.phone = data.data.phone || "";
    editForm.email = data.data.email || "";
  } catch (error) {
    console.error("Failed to load profile", error);
  } finally {
    loading.value = false;
  }
});

const startEdit = () => { editing.value = true; };
const cancelEdit = () => {
  editForm.phone = profile.value.phone || "";
  editForm.email = profile.value.email || "";
  editing.value = false;
};

const saveProfile = async () => {
  saving.value = true;
  try {
    await volunteerUpdateProfileApi({
      userId: String(profile.value.id),
      phone: editForm.phone,
      email: editForm.email
    });
    profile.value.phone = editForm.phone;
    profile.value.email = editForm.email;
    editing.value = false;
    alert("保存成功");
  } catch (error) {
    alert(error?.response?.data?.message || "保存失败");
  } finally {
    saving.value = false;
  }
};

const formatDate = (time) => {
  if (!time) return "-";
  const d = new Date(time);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
};
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <!-- 个人信息头 -->
    <section class="profile-hero">
      <div class="profile-main">
        <div class="profile-avatar">{{ (profile.realName || profile.username).charAt(0) }}</div>
        <div>
          <p class="mini-label">个人中心</p>
          <h3>{{ profile.realName || profile.username }}</h3>
          <span>{{ profile.phone || "" }} {{ profile.email || "" }}</span>
        </div>
      </div>
      <div class="profile-side">
        <strong>{{ profile.totalServiceHours }}h</strong>
        <span>累计服务</span>
      </div>
    </section>

    <!-- 账号与联系信息 -->
    <section class="dashboard-main-grid" style="grid-template-columns: 1fr 1fr;">
      <!-- 账号信息 -->
      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">账号信息</p>
            <h3>我的账号</h3>
          </div>
        </div>
        <div style="display: grid; gap: 12px;">
          <div class="info-row">
            <span class="info-label">用户名</span>
            <span class="info-value">{{ profile.username }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">真实姓名</span>
            <span class="info-value">{{ profile.realName }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">角色</span>
            <span class="info-value">志愿者</span>
          </div>
          <div class="info-row">
            <span class="info-label">注册时间</span>
            <span class="info-value">{{ formatDate(profile.createTime) }}</span>
          </div>
        </div>
      </article>

      <!-- 联系信息（可编辑） -->
      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">联系信息</p>
            <h3>{{ editing ? "编辑资料" : "联系方式" }}</h3>
          </div>
          <button v-if="!editing" class="text-button" @click="startEdit">编辑</button>
        </div>

        <div v-if="!editing" style="display: grid; gap: 12px;">
          <div class="info-row">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ profile.phone || "未设置" }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">邮箱</span>
            <span class="info-value">{{ profile.email || "未设置" }}</span>
          </div>
        </div>

        <div v-else style="display: grid; gap: 14px;">
          <label class="compact-field">
            <span>手机号</span>
            <input v-model="editForm.phone" placeholder="请输入手机号" />
          </label>
          <label class="compact-field">
            <span>邮箱</span>
            <input v-model="editForm.email" placeholder="请输入邮箱" />
          </label>
          <div style="display: flex; gap: 10px; margin-top: 4px;">
            <button class="primary-button" :disabled="saving" @click="saveProfile" style="flex:1;">
              {{ saving ? "保存中..." : "保存" }}
            </button>
            <button class="ghost-button" @click="cancelEdit">取消</button>
          </div>
        </div>
      </article>
    </section>

    <!-- 统计与徽章 -->
    <section class="dashboard-main-grid" style="grid-template-columns: 1fr 1fr;">
      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">服务统计</p>
            <h3>参与概览</h3>
          </div>
        </div>
        <div style="display: grid; gap: 10px;">
          <div class="info-row">
            <span class="info-label">已完成活动</span>
            <span class="info-value" style="font-weight: 700;">{{ profile.completedActivities }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">待参加活动</span>
            <span class="info-value" style="font-weight: 700;">{{ profile.pendingActivities }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">待处理申诉</span>
            <span class="info-value" style="font-weight: 700;">{{ profile.pendingAppeals }}</span>
          </div>
        </div>
      </article>

      <article class="panel-card">
        <div class="panel-head">
          <div>
            <p class="mini-label">成长徽章</p>
            <h3>我的标签</h3>
          </div>
        </div>
        <div class="preference-tags" v-if="profile.badges.length > 0">
          <span v-for="item in profile.badges" :key="item">{{ item }}</span>
        </div>
        <p v-else style="color: var(--muted); margin-top: 8px;">参与更多活动获取徽章</p>
      </article>
    </section>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>
