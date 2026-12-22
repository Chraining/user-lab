<script setup>
import { computed, ref } from 'vue'
import axios from 'axios'

const api = axios.create({ baseURL: 'http://localhost:8080/api' })

// Token stays in memory only (never stored in localStorage/sessionStorage)
const token = ref('')
const currentUser = ref('')
const permissions = ref([])

const loginUser = ref('')
const loginPass = ref('')
const authError = ref('')

const users = ref([])
const name = ref('')
const email = ref('')
const editingId = ref(null)
const errorMsg = ref('')
const statusMsg = ref('')

const question = ref('')
const answer = ref('')
const sources = ref([])
const aiLoading = ref(false)
const aiError = ref('')

const isLoggedIn = computed(() => Boolean(token.value))

api.interceptors.request.use((config) => {
  if (token.value) {
    config.headers.Authorization = `Bearer ${token.value}`
  }
  return config
})

function formatError(err) {
  const status = err?.response?.status
  const msg = err?.response?.data?.message || err?.message || '请求失败'
  return status ? `HTTP ${status}: ${msg}` : msg
}

async function login() {
  authError.value = ''
  errorMsg.value = ''
  statusMsg.value = ''
  aiError.value = ''
  try {
    const res = await api.post('/auth/login', {
      username: loginUser.value,
      password: loginPass.value
    })
    token.value = res.data.token
    currentUser.value = res.data.username
    permissions.value = res.data.permissions || []
    loginPass.value = ''
    statusMsg.value = `已登录账号：${currentUser.value}`
    await loadUsers()
  } catch (err) {
    authError.value = formatError(err)
  }
}

function logout() {
  token.value = ''
  currentUser.value = ''
  permissions.value = []
  users.value = []
  resetForm()
  errorMsg.value = ''
  authError.value = ''
  question.value = ''
  answer.value = ''
  sources.value = []
  aiError.value = ''
  statusMsg.value = '已退出登录（内存态令牌与会话状态已清除）'
}

async function loadUsers() {
  errorMsg.value = ''
  try {
    const res = await api.get('/users')
    users.value = res.data
  } catch (err) {
    errorMsg.value = formatError(err)
  }
}

async function submitForm() {
  errorMsg.value = ''
  statusMsg.value = ''
  try {
    const payload = { name: name.value, email: email.value }
    if (editingId.value === null) {
      const res = await api.post('/users', payload)
      statusMsg.value = `已新增用户 #${res.data.id} (${res.data.name})`
    } else {
      const res = await api.put(`/users/${editingId.value}`, payload)
      statusMsg.value = `已更新用户 #${res.data.id} (${res.data.name})`
    }
    resetForm()
    await loadUsers()
  } catch (err) {
    errorMsg.value = formatError(err)
  }
}

function startEdit(u) {
  editingId.value = u.id
  name.value = u.name
  email.value = u.email
  errorMsg.value = ''
  statusMsg.value = `正在编辑用户 #${u.id}`
}

function resetForm() {
  editingId.value = null
  name.value = ''
  email.value = ''
}

async function removeUser(id) {
  errorMsg.value = ''
  statusMsg.value = ''
  try {
    await api.delete(`/users/${id}`)
    statusMsg.value = `已删除用户 #${id}`
    if (editingId.value === id) resetForm()
    await loadUsers()
  } catch (err) {
    errorMsg.value = formatError(err)
  }
}

async function askAssistant() {
  aiError.value = ''
  answer.value = ''
  sources.value = []
  aiLoading.value = true
  try {
    const res = await api.post('/ai/ask', { question: question.value })
    answer.value = res.data.answer
    sources.value = res.data.sources || []
  } catch (err) {
    aiError.value = formatError(err)
  } finally {
    aiLoading.value = false
  }
}
</script>

<template>
  <main class="page">
    <header class="head">
      <h1>用户管理系统</h1>
      <p class="subtitle">在此维护用户信息</p>
    </header>

    <section class="card auth-card">
      <div class="bar">
        <h2>身份认证与权限状态</h2>
        <button v-if="isLoggedIn" id="btn-logout" type="button" class="secondary" @click="logout">退出登录</button>
      </div>

      <form v-if="!isLoggedIn" class="form-row" @submit.prevent="login">
        <input id="login-username" v-model="loginUser" placeholder="用户名（admin / viewer）" />
        <input id="login-password" v-model="loginPass" type="password" placeholder="密码" />
        <button id="btn-login" type="submit">登录</button>
      </form>

      <div v-else class="session-info">
        <span>当前账号：<strong>{{ currentUser }}</strong></span>
        <span class="badge-list">
          权限：<code v-for="p in permissions" :key="p" class="perm">{{ p }}</code>
        </span>
      </div>
      <p v-if="authError" class="notice err">{{ authError }}</p>
    </section>

    <section class="card ai-card">
      <h2>学习搭子（课程资料 RAG 问答助手）</h2>
      <form class="form-row" @submit.prevent="askAssistant">
        <input id="ai-question" v-model="question" placeholder="输入课程相关问题（最多 500 字）" />
        <button id="btn-ask" type="submit" :disabled="aiLoading">{{ aiLoading ? '思考中...' : '提问' }}</button>
      </form>
      <p v-if="aiError" id="ai-error" class="notice err">{{ aiError }}</p>
      <div v-if="answer" id="ai-answer-box" class="ai-answer">
        <div class="ai-meta" v-if="sources.length">
          检索命中片段：
          <code v-for="s in sources" :key="s.id" class="perm">{{ s.id }} (score={{ s.score }})</code>
        </div>
        <div id="ai-answer-text" class="answer-text">{{ answer }}</div>
      </div>
    </section>

    <section class="card">
      <h2>{{ editingId === null ? '新增用户' : `编辑用户 #${editingId}` }}</h2>
      <form class="form-row" @submit.prevent="submitForm">
        <input id="input-name" v-model="name" placeholder="姓名" />
        <input id="input-email" v-model="email" placeholder="邮箱（如 alice@example.com）" />
        <button id="btn-submit" type="submit">{{ editingId === null ? '新增' : '保存修改' }}</button>
        <button v-if="editingId !== null" id="btn-cancel" type="button" class="secondary" @click="resetForm">取消</button>
      </form>
      <p v-if="statusMsg" class="notice ok">{{ statusMsg }}</p>
      <p v-if="errorMsg" class="notice err">{{ errorMsg }}</p>
    </section>

    <section class="card">
      <div class="bar">
        <h2>用户列表（共 {{ users.length }} 条）</h2>
        <button id="btn-refresh" type="button" class="secondary" @click="loadUsers">刷新</button>
      </div>
      <table>
        <thead>
          <tr><th>ID</th><th>姓名</th><th>邮箱</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td>{{ u.id }}</td>
            <td>{{ u.name }}</td>
            <td>{{ u.email }}</td>
            <td class="ops">
              <button type="button" class="secondary" @click="startEdit(u)">编辑</button>
              <button type="button" class="danger" @click="removeUser(u.id)">删除</button>
            </td>
          </tr>
          <tr v-if="users.length === 0">
            <td colspan="4" class="empty">{{ isLoggedIn ? '暂无用户数据' : '请先登录后查看用户列表' }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  </main>
</template>

<style scoped>
.page { max-width: 920px; margin: 24px auto; padding: 0 20px; font-family: "Microsoft YaHei", system-ui, sans-serif; color: #0f172a; }
.head { margin-bottom: 16px; }
.head h1 { margin: 0 0 6px; font-size: 28px; color: #1e293b; }
.subtitle { margin: 0; font-size: 14px; color: #64748b; }
.card { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 16px 20px; margin-bottom: 16px; box-shadow: 0 2px 8px rgba(15, 23, 42, 0.04); }
.auth-card { border-left: 4px solid #2563eb; }
.ai-card { border-left: 4px solid #059669; }
.card h2 { margin: 0 0 10px; font-size: 17px; color: #334155; }
.session-info { display: flex; gap: 18px; align-items: center; flex-wrap: wrap; font-size: 14px; }
.perm { background: #eff6ff; color: #1d4ed8; padding: 2px 8px; border-radius: 4px; margin-right: 6px; font-size: 13px; }
.ai-answer { margin-top: 12px; padding: 12px 14px; background: #f8fafc; border: 1px solid #cbd5e1; border-radius: 8px; }
.ai-meta { margin-bottom: 8px; font-size: 13px; color: #475569; }
.answer-text { white-space: pre-wrap; line-height: 1.65; font-size: 14px; color: #0f172a; }
.form-row { display: flex; gap: 10px; flex-wrap: wrap; }
input { flex: 1; min-width: 180px; padding: 9px 12px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; }
button { padding: 9px 16px; border: none; border-radius: 6px; background: #2563eb; color: #fff; font-size: 14px; cursor: pointer; }
button:disabled { opacity: 0.6; cursor: not-allowed; }
button.secondary { background: #64748b; }
button.danger { background: #dc2626; }
.bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.bar h2 { margin: 0; }
.notice { margin: 12px 0 0; padding: 8px 12px; border-radius: 6px; font-size: 13px; }
.ok { background: #ecfdf5; color: #065f46; border: 1px solid #a7f3d0; }
.err { background: #fef2f2; color: #991b1b; border: 1px solid #fecaca; }
table { width: 100%; border-collapse: collapse; font-size: 14px; }
th, td { text-align: left; padding: 10px 12px; border-bottom: 1px solid #e2e8f0; }
th { background: #f8fafc; color: #475569; }
.ops { display: flex; gap: 8px; }
.empty { text-align: center; color: #94a3b8; padding: 20px; }
</style>
