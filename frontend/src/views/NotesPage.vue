<template>
  <div class="notes-layout">
    <section class="panel panel-left">
      <div class="panel-header">
        <div>
          <div class="panel-title">笔记分类</div>
          <div class="panel-subtitle">管理你的知识库</div>
        </div>
        <el-button type="primary" plain @click="openCreate">新建</el-button>
      </div>

      <div class="category-actions">
        <el-input v-model="newCategoryName" placeholder="新增分类名称" size="small" />
        <el-button size="small" @click="addCategory">添加</el-button>
      </div>

      <div class="category-list">
        <div
          v-for="c in categories"
          :key="c.id"
          class="category-item"
          :class="{ active: query.categoryId === c.id }"
          @click="selectCategory(c.id)"
        >
          <span>{{ c.name }}</span>
          <div class="category-actions-inline">
            <el-button link size="small" @click.stop="openEditCategory(c)">编辑</el-button>
            <el-button link size="small" type="danger" @click.stop="removeCategory(c.id)">删除</el-button>
          </div>
        </div>
      </div>

      <div class="note-list">
        <div class="note-list-title">笔记列表</div>
        <div
          v-for="note in notes"
          :key="note.id"
          class="note-item"
          :class="{ active: selectedId === note.id }"
          @click="selectNote(note.id)"
        >
          <div class="note-title">{{ note.title }}</div>
          <div class="note-meta">更新：{{ note.updateTime || note.createTime }}</div>
        </div>
        <el-empty v-if="!notes.length" description="暂无笔记" :image-size="60" />
      </div>
    </section>

    <section class="panel panel-right">
      <div class="panel-header">
        <div>
          <div class="panel-title">内容编辑</div>
          <div class="panel-subtitle">支持完整 Markdown 与代码块</div>
        </div>
        <div class="panel-actions">
          <el-button v-if="selectedId" type="danger" plain @click="remove(selectedId)">删除</el-button>
          <el-button type="primary" @click="submit">保存</el-button>
        </div>
      </div>

      <div v-if="formVisible" class="editor-form">
        <el-form :model="form" label-width="80px">
          <el-form-item label="标题">
            <el-input v-model="form.title" placeholder="请输入标题" />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 260px">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="内容">
            <div class="editor-wrapper">
              <Editor v-model="form.content" :plugins="plugins" />
            </div>
          </el-form-item>
        </el-form>
      </div>
      <el-empty v-else description="选择左侧笔记进行编辑" />
    </section>

    <el-dialog v-model="categoryVisible" title="编辑分类" width="420px">
      <el-input v-model="categoryForm.name" placeholder="分类名称" />
      <template #footer>
        <el-button @click="categoryVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import 'bytemd/dist/index.css'
import gfm from '@bytemd/plugin-gfm'
import { Editor } from '@bytemd/vue-next'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createNote,
  createNoteCategory,
  deleteNote,
  deleteNoteCategory,
  fetchNoteCategories,
  fetchNoteDetail,
  fetchNotes,
  updateNote,
  updateNoteCategory
} from '../api/notes'

const plugins = [gfm()]
const categories = ref([])
const notes = ref([])
const query = reactive({ categoryId: undefined })
const newCategoryName = ref('')
const categoryVisible = ref(false)
const categoryForm = reactive({ id: null, name: '' })
const selectedId = ref(null)
const formVisible = ref(false)
const form = reactive({ id: null, title: '', categoryId: undefined, content: '' })

async function loadCategories() {
  categories.value = await fetchNoteCategories()
}

async function loadNotes() {
  notes.value = await fetchNotes({ categoryId: query.categoryId })
}

function selectCategory(id) {
  query.categoryId = id
  loadNotes()
}

async function addCategory() {
  if (!newCategoryName.value.trim()) return ElMessage.warning('请输入分类名')
  await createNoteCategory({ name: newCategoryName.value.trim() })
  newCategoryName.value = ''
  await loadCategories()
}

function openEditCategory(c) {
  categoryForm.id = c.id
  categoryForm.name = c.name
  categoryVisible.value = true
}

async function submitCategory() {
  if (!categoryForm.name.trim()) return ElMessage.warning('请输入分类名')
  await updateNoteCategory(categoryForm.id, { name: categoryForm.name.trim() })
  categoryVisible.value = false
  await loadCategories()
  await loadNotes()
}

async function removeCategory(id) {
  await ElMessageBox.confirm('确认删除该分类？若存在关联笔记将删除失败。', '提示', { type: 'warning' })
  await deleteNoteCategory(id)
  await loadCategories()
  if (query.categoryId === id) {
    query.categoryId = undefined
  }
  await loadNotes()
}

function openCreate() {
  if (!categories.value.length) {
    ElMessage.warning('请先创建笔记分类')
    return
  }
  formVisible.value = true
  selectedId.value = null
  form.id = null
  form.title = ''
  form.categoryId = categories.value[0]?.id
  form.content = ''
}

async function selectNote(id) {
  const detail = await fetchNoteDetail(id)
  selectedId.value = id
  formVisible.value = true
  form.id = detail.id
  form.title = detail.title
  form.categoryId = detail.categoryId
  form.content = detail.content || ''
}

async function submit() {
  if (!formVisible.value) return ElMessage.warning('请先选择或新建笔记')
  if (!form.title || !form.categoryId) return ElMessage.warning('请填写完整')
  const payload = {
    title: form.title,
    categoryId: form.categoryId,
    content: form.content || ''
  }
  if (form.id) await updateNote(form.id, payload)
  else await createNote(payload)
  ElMessage.success('保存成功')
  await loadNotes()
}

async function remove(id) {
  await ElMessageBox.confirm('确认删除该笔记？', '提示', { type: 'warning' })
  await deleteNote(id)
  selectedId.value = null
  formVisible.value = false
  await loadNotes()
}

onMounted(async () => {
  await loadCategories()
  await loadNotes()
})
</script>

<style scoped>
.notes-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 18px;
}

.panel {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 18px;
  border: 1px solid rgba(226, 232, 240, 0.9);
  padding: 16px;
  box-shadow: 0 16px 40px rgba(15, 23, 42, 0.08);
  min-height: 78vh;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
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

.category-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.category-list {
  display: grid;
  gap: 8px;
}

.category-item {
  padding: 10px 12px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid transparent;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.category-item.active,
.category-item:hover {
  background: #eef2ff;
  border-color: #c7d2fe;
}

.category-actions-inline {
  display: flex;
  gap: 4px;
}

.note-list {
  margin-top: 18px;
}

.note-list-title {
  font-weight: 600;
  margin-bottom: 8px;
}

.note-item {
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid transparent;
  margin-bottom: 8px;
  cursor: pointer;
  background: #fff;
  transition: all 0.2s ease;
}

.note-item:hover,
.note-item.active {
  border-color: #c7d2fe;
  background: #f5f7ff;
}

.note-title {
  font-weight: 600;
}

.note-meta {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 4px;
}

.editor-wrapper {
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  overflow: hidden;
}
</style>
