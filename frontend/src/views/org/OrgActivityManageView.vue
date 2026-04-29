<script setup>
import { ref, onMounted } from "vue";
import { useUserStore } from "../../stores/user";
import { orgActivitiesApi, orgCreateActivityApi, orgUpdateActivityApi, orgDeleteActivityApi, orgToggleActivityStatusApi } from "../../api/modules";

const userStore = useUserStore();
const loading = ref(true);
const activities = ref([]);
const showModal = ref(false);
const editingId = ref(null);
const submitting = ref(false);

const form = ref({
  title: "", category: "", location: "", recruitNumber: 10,
  serviceHours: 0, startTime: "", endTime: "", content: "",
  registrationStart: "", registrationEnd: "", minAge: null, maxAge: null,
  identityRequirement: "", additionalConditions: ""
});

const categories = ["环保服务", "关爱帮扶", "文化教育", "赛事保障", "应急救援", "医疗健康", "社区服务", "大型活动"];

const loadActivities = async () => {
  try {
    const { data } = await orgActivitiesApi(userStore.userId);
    activities.value = data.data || [];
  } catch (error) {
    console.error("Failed to load activities", error);
  } finally {
    loading.value = false;
  }
};

onMounted(loadActivities);

const openCreate = () => {
  editingId.value = null;
  form.value = {
    title: "", category: "", location: "", recruitNumber: 10,
    serviceHours: 0, startTime: "", endTime: "", content: "",
    registrationStart: "", registrationEnd: "", minAge: null, maxAge: null,
    identityRequirement: "", additionalConditions: ""
  };
  showModal.value = true;
};

const openEdit = (item) => {
  editingId.value = item.id;
  form.value = {
    title: item.title, category: item.category || "", location: item.location || "",
    recruitNumber: item.recruitNumber, serviceHours: item.serviceHours || 0,
    startTime: item.startTime || "", endTime: item.endTime || "", content: item.content || "",
    registrationStart: item.registrationStart || "", registrationEnd: item.registrationEnd || "",
    minAge: item.minAge, maxAge: item.maxAge,
    identityRequirement: item.identityRequirement || "", additionalConditions: item.additionalConditions || ""
  };
  showModal.value = true;
};

const closeModal = () => { showModal.value = false; };

const saveActivity = async () => {
  submitting.value = true;
  try {
    if (editingId.value) {
      await orgUpdateActivityApi(editingId.value, userStore.userId, form.value);
    } else {
      await orgCreateActivityApi(userStore.userId, form.value);
    }
    showModal.value = false;
    await loadActivities();
  } catch (error) {
    alert(error?.response?.data?.message || "操作失败");
  } finally {
    submitting.value = false;
  }
};

const confirmDelete = async (id) => {
  if (!confirm("确定删除此活动？")) return;
  try {
    await orgDeleteActivityApi(id, userStore.userId);
    await loadActivities();
  } catch (error) {
    alert(error?.response?.data?.message || "删除失败");
  }
};

const toggleStatus = async (id) => {
  try {
    await orgToggleActivityStatusApi(id, userStore.userId);
    await loadActivities();
  } catch (error) {
    alert(error?.response?.data?.message || "操作失败");
  }
};

const formatTime = (time) => {
  if (!time) return "";
  const d = new Date(time);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")} ${String(d.getHours()).padStart(2, "0")}:${String(d.getMinutes()).padStart(2, "0")}`;
};

const auditStatusLabel = (s) => s === 0 ? "待审核" : s === 1 ? "已通过" : "已拒绝";
const auditStatusClass = (s) => s === 0 ? "status-warn" : s === 1 ? "status-ok" : "status-err";
</script>

<template>
  <div class="page-stack" v-if="!loading">
    <section class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">活动管理</p>
          <h3>全部活动</h3>
        </div>
        <button class="primary-button" style="padding: 8px 18px; font-size: 14px;" @click="openCreate">新建活动</button>
      </div>

      <div class="table-wrap" v-if="activities.length > 0">
        <table class="vol-table">
          <thead>
            <tr>
              <th>活动名称</th>
              <th>类别</th>
              <th>时间</th>
              <th>报名/审核</th>
              <th>状态</th>
              <th>审核</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in activities" :key="item.id">
              <td data-label="活动名称"><strong>{{ item.title }}</strong></td>
              <td data-label="类别">{{ item.category }}</td>
              <td data-label="时间" style="font-size: 13px;">{{ formatTime(item.startTime) }}</td>
              <td data-label="报名/审核">{{ item.approvedCount }}/{{ item.recruitNumber }}</td>
              <td data-label="状态">
                <span class="badge" :style="{ background: item.status === 1 ? 'var(--teal)' : 'var(--line)', color: item.status === 1 ? '#fff' : 'var(--muted)' }" style="padding: 2px 8px; border-radius: 6px; font-size: 12px;">
                  {{ item.status === 1 ? "已发布" : "已下架" }}
                </span>
              </td>
              <td data-label="审核">
                <span class="badge" :class="auditStatusClass(item.auditStatus)" style="font-size: 12px;">
                  {{ auditStatusLabel(item.auditStatus) }}
                </span>
              </td>
              <td data-label="操作">
                <span class="action-links">
                  <a class="action-edit" @click="openEdit(item)">编辑</a>
                  <a :class="item.status === 1 ? 'action-warn' : 'action-ok'" @click="toggleStatus(item.id)">{{ item.status === 1 ? "下架" : "发布" }}</a>
                  <a class="action-err" @click="confirmDelete(item.id)">删除</a>
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else style="padding: 30px; text-align: center; color: var(--muted);">
        <p>暂无活动</p>
      </div>
    </section>

    <!-- Create/Edit Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
      <div class="modal-card modal-scroll">
        <div class="panel-head">
          <div>
            <p class="mini-label">{{ editingId ? "编辑" : "新建" }}</p>
            <h3>{{ editingId ? "编辑活动" : "新建活动" }}</h3>
          </div>
          <button class="text-button" @click="closeModal">✕</button>
        </div>
        <div style="display: grid; gap: 14px; margin-top: 12px;">
          <label class="compact-field">
            <span>活动标题</span>
            <input v-model="form.title" placeholder="请输入活动标题" />
          </label>
          <label class="compact-field">
            <span>活动类别</span>
            <select v-model="form.category">
              <option value="">请选择</option>
              <option v-for="c in categories" :key="c" :value="c">{{ c }}</option>
            </select>
          </label>
          <label class="compact-field">
            <span>地点</span>
            <input v-model="form.location" placeholder="请输入活动地点" />
          </label>
          <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
            <label class="compact-field">
              <span>招募人数</span>
              <input v-model.number="form.recruitNumber" type="number" />
            </label>
            <label class="compact-field">
              <span>服务时长(h)</span>
              <input v-model.number="form.serviceHours" type="number" step="0.5" />
            </label>
          </div>
          <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
            <label class="compact-field">
              <span>开始时间</span>
              <input v-model="form.startTime" type="datetime-local" />
            </label>
            <label class="compact-field">
              <span>结束时间</span>
              <input v-model="form.endTime" type="datetime-local" />
            </label>
          </div>

          <!-- 报名限制 -->
          <fieldset style="border: 1px solid var(--line); border-radius: 12px; padding: 14px;">
            <legend style="font-size: 13px; font-weight: 600; color: var(--muted); padding: 0 8px;">报名条件设置</legend>
            <div style="display: grid; gap: 12px;">
              <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <label class="compact-field">
                  <span>报名开始时间</span>
                  <input v-model="form.registrationStart" type="datetime-local" />
                </label>
                <label class="compact-field">
                  <span>报名截止时间</span>
                  <input v-model="form.registrationEnd" type="datetime-local" />
                </label>
              </div>
              <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <label class="compact-field">
                  <span>年龄下限</span>
                  <input v-model.number="form.minAge" type="number" placeholder="如：12" />
                </label>
                <label class="compact-field">
                  <span>年龄上限</span>
                  <input v-model.number="form.maxAge" type="number" placeholder="如：70" />
                </label>
              </div>
              <label class="compact-field">
                <span>身份要求</span>
                <input v-model="form.identityRequirement" placeholder="如：学生优先、会游泳者优先" />
              </label>
              <label class="compact-field">
                <span>附加条件说明</span>
                <textarea v-model="form.additionalConditions" rows="2" placeholder="如：需自带水杯、需参加岗前培训等"></textarea>
              </label>
            </div>
          </fieldset>

          <label class="compact-field">
            <span>活动内容</span>
            <textarea v-model="form.content" rows="3" placeholder="请输入活动内容描述"></textarea>
          </label>
          <div style="display: flex; gap: 10px; margin-top: 4px;">
            <button class="primary-button" :disabled="submitting" @click="saveActivity" style="flex:1;">
              {{ submitting ? "保存中..." : "保存" }}
            </button>
            <button class="ghost-button" @click="closeModal">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
  <div v-else style="padding: 40px; text-align: center; color: var(--muted);">
    <p>加载中...</p>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.3);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-card {
  background: #fff; border-radius: 20px; padding: 24px;
  width: 560px; max-width: 90vw; max-height: 85vh; overflow-y: auto;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15);
}
.modal-scroll {
  max-height: 90vh;
}
.compact-field select,
.compact-field textarea {
  width: 100%; padding: 10px 14px; border: 1px solid var(--line);
  border-radius: 12px; font-size: 14px; background: rgba(255,255,255,0.6);
  font-family: inherit; box-sizing: border-box;
}
.compact-field textarea { resize: vertical; }
.action-links { display: flex; gap: 8px; }
.action-links a { cursor: pointer; font-size: 13px; font-weight: 600; }
.action-edit { color: var(--gold); }
.action-ok { color: var(--teal); }
.action-warn { color: #e67e22; }
.action-err { color: var(--coral); }
.action-links a:hover { text-decoration: underline; }
</style>
