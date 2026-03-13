<template>
  <div class="app-shell">
    <div class="orb orb-1"></div>
    <div class="orb orb-2"></div>
    <div class="orb orb-3"></div>

    <header class="topbar">
      <div class="brand">
        <div class="brand-glow"></div>
        <div>
          <div class="brand-title">Super Assistant</div>
          <div class="brand-subtitle">Personal OS</div>
        </div>
      </div>
      <div class="topbar-actions">
        <el-input v-model="search" placeholder="全局搜索 / 快捷指令" :prefix-icon="Search" clearable />
        <el-button class="ghost" @click="commandVisible = true">Command</el-button>
      </div>
    </header>

    <nav class="floating-nav">
      <div class="nav-pill" :class="{ active: $route.path === '/notes' }" @click="go('/notes')">
        <span>笔记</span>
      </div>
      <div class="nav-pill" :class="{ active: $route.path === '/bookmarks' }" @click="go('/bookmarks')">
        <span>书签</span>
      </div>
      <div class="nav-pill" :class="{ active: $route.path === '/schedules' }" @click="go('/schedules')">
        <span>日程</span>
      </div>
      <div class="nav-pill" :class="{ active: $route.path === '/english' }" @click="go('/english')">
        <span>英语学习</span>
      </div>
    </nav>

    <main class="content">
      <section class="content-inner">
        <router-view />
      </section>
    </main>

    <el-dialog v-model="commandVisible" title="快捷指令" width="520px">
      <div class="command-list">
        <div class="command-item" @click="go('/notes')">打开 笔记</div>
        <div class="command-item" @click="go('/bookmarks')">打开 书签</div>
        <div class="command-item" @click="go('/schedules')">打开 日程</div>
        <div class="command-item" @click="go('/english')">打开 英语学习</div>
      </div>
      <template #footer>
        <el-button @click="commandVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'

const router = useRouter()
const search = ref('')
const commandVisible = ref(false)

function go(path) {
  commandVisible.value = false
  router.push(path)
}

function handleKeydown(event) {
  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    commandVisible.value = true
  }
}

onMounted(() => window.addEventListener('keydown', handleKeydown))
onUnmounted(() => window.removeEventListener('keydown', handleKeydown))
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background: radial-gradient(circle at 20% 20%, rgba(80, 120, 255, 0.25), transparent 45%),
    radial-gradient(circle at 80% 10%, rgba(255, 90, 221, 0.2), transparent 40%),
    radial-gradient(circle at 10% 90%, rgba(39, 200, 255, 0.18), transparent 40%),
    #0b1020;
  color: #e2e8f0;
  padding-bottom: 42px;
}

.orb {
  position: absolute;
  width: 360px;
  height: 360px;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.6;
  animation: float 12s ease-in-out infinite;
}

.orb-1 {
  background: #5b7cfa;
  top: -100px;
  left: -60px;
}

.orb-2 {
  background: #ff6bf0;
  top: 30px;
  right: -120px;
  animation-delay: 2s;
}

.orb-3 {
  background: #22d3ee;
  bottom: -160px;
  left: 20%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) translateX(0px);
  }
  50% {
    transform: translateY(18px) translateX(-12px);
  }
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 28px;
  margin: 20px auto 0;
  width: min(1120px, 92vw);
  border-radius: 18px;
  background: rgba(15, 23, 42, 0.68);
  border: 1px solid rgba(148, 163, 184, 0.2);
  backdrop-filter: blur(12px);
  box-shadow: 0 20px 60px rgba(15, 23, 42, 0.4);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-glow {
  width: 14px;
  height: 14px;
  border-radius: 999px;
  background: linear-gradient(180deg, #7c9dff, #ff76e9);
  box-shadow: 0 0 14px rgba(124, 157, 255, 0.9);
}

.brand-title {
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.6px;
}

.brand-subtitle {
  font-size: 12px;
  color: #94a3b8;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 360px;
}

.ghost {
  background: rgba(148, 163, 184, 0.15);
  border: 1px solid rgba(148, 163, 184, 0.3);
  color: #e2e8f0;
}

.floating-nav {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin: 18px auto 0;
  width: min(1120px, 92vw);
  padding: 12px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(148, 163, 184, 0.25);
  backdrop-filter: blur(10px);
  box-shadow: 0 16px 50px rgba(0, 0, 0, 0.35);
}

.nav-pill {
  padding: 8px 18px;
  border-radius: 999px;
  color: #cbd5f5;
  cursor: pointer;
  transition: all 0.2s ease;
  background: transparent;
}

.nav-pill:hover {
  color: #fff;
  background: rgba(124, 157, 255, 0.2);
}

.nav-pill.active {
  color: #fff;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.7), rgba(236, 72, 153, 0.7));
  box-shadow: 0 10px 24px rgba(79, 70, 229, 0.3);
}

.content {
  display: flex;
  justify-content: center;
}

.content-inner {
  width: min(1120px, 92vw);
  margin: 18px auto 28px;
}

.command-list {
  display: grid;
  gap: 10px;
}

.command-item {
  padding: 12px 14px;
  border-radius: 12px;
  background: #0f172a;
  color: #e2e8f0;
  cursor: pointer;
  border: 1px solid rgba(148, 163, 184, 0.2);
  transition: all 0.2s ease;
}

.command-item:hover {
  background: #1e293b;
}
</style>
