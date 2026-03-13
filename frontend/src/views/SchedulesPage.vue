<template>
  <div class="schedules-layout">
    <section class="panel overview-panel">
      <div class="panel-header">
        <div>
          <div class="panel-title">今日概览</div>
          <div class="panel-subtitle">保持节奏，完成你的关键任务</div>
        </div>
        <div class="panel-actions">
          <el-button type="primary" @click="openCreate">新增待办</el-button>
        </div>
      </div>

      <div class="overview-grid">
        <div class="overview-card">
          <div class="overview-title">待办</div>
          <div class="overview-value">{{ stats.pending }}</div>
        </div>
        <div class="overview-card success">
          <div class="overview-title">已完成</div>
          <div class="overview-value">{{ stats.completed }}</div>
        </div>
        <div class="overview-card danger">
          <div class="overview-title">未完成</div>
          <div class="overview-value">{{ stats.failed }}</div>
        </div>
      </div>

      <div class="toolbar">
        <el-date-picker v-model="range" type="daterange" value-format="YYYY-MM-DD" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
        <el-button @click="loadSchedules">查询</el-button>
        <el-button @click="loadToday">今天</el-button>
      </div>

      <div class="table-wrapper">
        <el-table v-if="schedules.length" :data="schedules" stripe>
          <el-table-column prop="taskDate" label="日期" width="140" />
          <el-table-column prop="content" label="内容" min-width="260" />
          <el-table-column label="优先级" width="140">
            <template #default="{ row }">
              <span class="priority-chip" :style="{ background: row.priorityColor }"></span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="140">
            <template #default="{ row }">
              <el-tag v-if="row.status === 0" type="info">待办</el-tag>
              <el-tag v-else-if="row.status === 1" type="success">已完成</el-tag>
              <el-tag v-else type="danger">未完成</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="快捷操作" width="220">
            <template #default="{ row }">
              <el-button link type="success" @click="setStatus(row.id, 1)">打勾</el-button>
              <el-button link type="danger" @click="setStatus(row.id, 2)">打叉</el-button>
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无日程" />
      </div>
    </section>

    <el-dialog v-model="visible" :title="form.id ? '编辑待办' : '新增待办'" width="620px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="任务日期">
          <el-date-picker v-model="form.taskDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="重要度">
          <el-color-picker v-model="form.priorityColor" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createSchedule, fetchSchedules, updateSchedule, updateScheduleStatus } from '../api/schedules'

const range = ref([])
const schedules = ref([])
const visible = ref(false)
const form = reactive({ id: null, taskDate: '', content: '', priorityColor: '#60a5fa' })

const stats = computed(() => {
  const result = { pending: 0, completed: 0, failed: 0 }
  schedules.value.forEach((item) => {
    if (item.status === 0) result.pending += 1
    if (item.status === 1) result.completed += 1
    if (item.status === 2) result.failed += 1
  })
  return result
})

async function loadSchedules() {
  const [startDate, endDate] = range.value || []
  schedules.value = await fetchSchedules({ startDate, endDate })
}

function loadToday() {
  const today = new Date()
  const yyyy = today.getFullYear()
  const mm = `${today.getMonth() + 1}`.padStart(2, '0')
  const dd = `${today.getDate()}`.padStart(2, '0')
  range.value = [`${yyyy}-${mm}-${dd}`, `${yyyy}-${mm}-${dd}`]
  loadSchedules()
}

function openCreate() {
  form.id = null
  form.taskDate = ''
  form.content = ''
  form.priorityColor = '#60a5fa'
  visible.value = true
}

function openEdit(row) {
  form.id = row.id
  form.taskDate = row.taskDate
  form.content = row.content
  form.priorityColor = row.priorityColor
  visible.value = true
}

async function submit() {
  if (!form.taskDate || !form.content) return ElMessage.warning('请填写完整')
  if (form.id) await updateSchedule(form.id, form)
  else await createSchedule(form)
  ElMessage.success('保存成功')
  visible.value = false
  await loadSchedules()
}

async function setStatus(id, status) {
  await updateScheduleStatus(id, status)
  ElMessage.success('状态更新成功')
  await loadSchedules()
}

onMounted(loadToday)
</script>

<style scoped>
.schedules-layout {
  display: grid;
  gap: 18px;
}

.panel {
  background: rgba(255, 255, 255, 0.92);
  border-radius: 18px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  padding: 18px;
  box-shadow: 0 16px 40px rgba(15, 23, 42, 0.08);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.panel-title {
  font-size: 18px;
  font-weight: 700;
}

.panel-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.panel-actions {
  display: flex;
  gap: 8px;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.overview-card {
  background: linear-gradient(135deg, #eff6ff, #ffffff);
  border-radius: 14px;
  padding: 14px;
  border: 1px solid #dbeafe;
}

.overview-card.success {
  background: linear-gradient(135deg, #ecfdf3, #ffffff);
  border-color: #bbf7d0;
}

.overview-card.danger {
  background: linear-gradient(135deg, #fef2f2, #ffffff);
  border-color: #fecaca;
}

.overview-title {
  font-size: 12px;
  color: #64748b;
}

.overview-value {
  font-size: 28px;
  font-weight: 700;
  margin-top: 6px;
}

.table-wrapper {
  margin-top: 12px;
}

.priority-chip {
  display: inline-block;
  width: 26px;
  height: 12px;
  border-radius: 999px;
}
</style>
