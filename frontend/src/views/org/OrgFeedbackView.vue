<script setup>
import { ref, computed } from "vue";
import { useUserStore } from "../../stores/user";
import { publicFeedbackApi } from "../../api/modules";

const userStore = useUserStore();
const submitting = ref(false);
const done = ref(false);
const form = ref({ content: "", contact: "", type: "suggestion" });

const submitFeedback = async () => {
  if (!form.value.content.trim()) return alert("请输入反馈内容");
  submitting.value = true;
  try {
    await publicFeedbackApi({
      content: form.value.content,
      contact: form.value.contact,
      type: form.value.type,
      volunteerId: userStore.userId
    });
    done.value = true;
  } catch (e) {
    alert(e?.response?.data?.message || "提交失败");
  } finally {
    submitting.value = false;
  }
};

const resetForm = () => {
  form.value = { content: "", contact: "", type: "suggestion" };
  done.value = false;
};
</script>

<template>
  <div class="page-stack">
    <div class="panel-card">
      <div class="panel-head">
        <div>
          <p class="mini-label">意见反馈</p>
          <h3>向我们提出建议或投诉</h3>
        </div>
      </div>

      <div v-if="!done" class="feedback-body">
        <div class="type-bar">
          <button class="type-btn" :class="{ active: form.type === 'suggestion' }" @click="form.type = 'suggestion'">💡 意见建议</button>
          <button class="type-btn" :class="{ active: form.type === 'complaint' }" @click="form.type = 'complaint'">📢 投诉反馈</button>
        </div>
        <textarea
          v-model="form.content"
          class="fb-textarea"
          placeholder="请详细描述您的问题或建议..."
          rows="5"
        ></textarea>
        <div class="fb-bottom">
          <input v-model="form.contact" class="fb-input" placeholder="联系方式（选填，手机号或邮箱）" />
          <button class="submit-btn" :disabled="submitting" @click="submitFeedback">
            {{ submitting ? "提交中..." : "提交反馈" }}
          </button>
        </div>
      </div>
      <div v-else class="done-card">
        <div class="done-icon">✅</div>
        <h4>感谢您的反馈！</h4>
        <p>我们会认真对待每一条意见</p>
        <button class="ghost-button" @click="resetForm">继续提交</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.feedback-body { display: flex; flex-direction: column; gap: 16px; max-width: 600px; }
.type-bar { display: flex; gap: 10px; }
.type-btn { flex: 1; padding: 10px; border-radius: 10px; font-size: 14px; font-weight: 500; color: var(--muted); background: rgba(0,0,0,0.03); transition: all 0.2s; }
.type-btn.active { color: var(--teal-deep); background: rgba(30,111,103,0.08); font-weight: 600; }
.fb-textarea { width: 100%; padding: 12px 14px; border-radius: 12px; border: 1px solid var(--line); font-size: 14px; font-family: inherit; background: rgba(255,255,255,0.6); resize: vertical; box-sizing: border-box; }
.fb-bottom { display: flex; gap: 10px; }
.fb-input { flex: 1; padding: 10px 14px; border-radius: 10px; border: 1px solid var(--line); font-size: 14px; background: rgba(255,255,255,0.6); }
.submit-btn { padding: 10px 24px; border-radius: 10px; font-size: 14px; font-weight: 600; color: #fff; background: var(--teal); white-space: nowrap; transition: all 0.2s; }
.submit-btn:hover { background: var(--teal-deep); }
.submit-btn:disabled { opacity: 0.6; cursor: not-allowed; }
.done-card { padding: 40px 20px; text-align: center; }
.done-icon { font-size: 40px; margin-bottom: 12px; }
.done-card h4 { font-size: 18px; font-weight: 700; margin-bottom: 8px; }
.done-card p { color: var(--muted); margin-bottom: 20px; }
.ghost-button { padding: 8px 20px; border-radius: 10px; font-size: 14px; font-weight: 500; color: var(--text); border: 1px solid var(--line); transition: all 0.2s; }
.ghost-button:hover { border-color: var(--teal); color: var(--teal); }
</style>
