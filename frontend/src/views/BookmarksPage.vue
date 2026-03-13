<template>
  <div class="bookmarks-layout">
    <section class="panel">
      <div class="panel-header">
        <div>
          <div class="panel-title">书签收藏夹</div>
          <div class="panel-subtitle">快速访问你的高频链接</div>
        </div>
        <el-button type="primary" @click="openCreate">新增书签</el-button>
      </div>

      <div class="toolbar">
        <el-select v-model="query.categoryId" clearable placeholder="按分类筛选" style="width: 200px" @change="loadBookmarks">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button @click="loadBookmarks">刷新</el-button>
      </div>

      <div class="category-panel">
        <div class="category-title">分类管理</div>
        <div class="category-actions">
          <el-input v-model="newCategoryName" placeholder="新增分类" size="small" />
          <el-button size="small" @click="addCategory">添加</el-button>
        </div>
        <div class="category-tags" v-if="categories.length">
          <el-tag v-for="c in categories" :key="c.id" class="tag-item" closable @close="removeCategory(c.id)">
            <span>{{ c.name }}</span>
            <el-button link size="small" @click.stop="openEditCategory(c)">编辑</el-button>
          </el-tag>
        </div>
        <el-empty v-else description="暂无分类" :image-size="60" />
      </div>

      <div class="card-grid" v-if="bookmarks.length">
        <div v-for="item in bookmarks" :key="item.id" class="bookmark-card">
          <div class="bookmark-header">
            <div class="bookmark-favicon">
              <img :src="faviconUrl(item.url)" alt="favicon" />
            </div>
            <div>
              <div class="bookmark-title">{{ item.title }}</div>
              <div class="bookmark-url" @click="openLink(item.url)">{{ item.url }}</div>
            </div>
          </div>
          <div class="bookmark-desc">{{ item.description || '暂无描述' }}</div>
          <div class="bookmark-meta">
            <el-tag size="small" type="info">{{ categoryName(item.categoryId) }}</el-tag>
          </div>
          <div class="bookmark-actions">
            <el-button link type="primary" @click="openEdit(item)">编辑</el-button>
            <el-button link type="danger" @click="remove(item.id)">删除</el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无书签" />
    </section>

    <el-dialog v-model="visible" :title="form.id ? '编辑书签' : '新增书签'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="链接"><el-input v-model="form.url" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>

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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createBookmark,
  createBookmarkCategory,
  deleteBookmark,
  deleteBookmarkCategory,
  fetchBookmarkCategories,
  fetchBookmarks,
  updateBookmark,
  updateBookmarkCategory
} from '../api/bookmarks'

const categories = ref([])
const bookmarks = ref([])
const query = reactive({ categoryId: undefined })
const newCategoryName = ref('')
const visible = ref(false)
const categoryVisible = ref(false)
const categoryForm = reactive({ id: null, name: '' })
const form = reactive({ id: null, title: '', url: '', categoryId: undefined, description: '' })

const categoryMap = computed(() => {
  const map = {}
  categories.value.forEach((item) => {
    map[item.id] = item.name
  })
  return map
})

function categoryName(id) {
  return categoryMap.value[id] || `分类#${id}`
}

function openLink(url) {
  window.open(url, '_blank')
}

function faviconUrl(url) {
  try {
    const { origin } = new URL(url)
    return `${origin}/favicon.ico`
  } catch (error) {
    return 'https://www.google.com/s2/favicons?domain=google.com&sz=64'
  }
}

async function loadCategories() {
  categories.value = await fetchBookmarkCategories()
}

async function loadBookmarks() {
  bookmarks.value = await fetchBookmarks({ categoryId: query.categoryId })
}

async function addCategory() {
  if (!newCategoryName.value.trim()) return ElMessage.warning('请输入分类名')
  await createBookmarkCategory({ name: newCategoryName.value.trim() })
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
  await updateBookmarkCategory(categoryForm.id, { name: categoryForm.name.trim() })
  categoryVisible.value = false
  await loadCategories()
  await loadBookmarks()
}

async function removeCategory(id) {
  await ElMessageBox.confirm('确认删除该分类？若存在关联书签将删除失败。', '提示', { type: 'warning' })
  await deleteBookmarkCategory(id)
  await loadCategories()
}

function openCreate() {
  if (!categories.value.length) {
    ElMessage.warning('请先创建书签分类')
    return
  }
  form.id = null
  form.title = ''
  form.url = ''
  form.categoryId = categories.value[0]?.id
  form.description = ''
  visible.value = true
}

function openEdit(row) {
  form.id = row.id
  form.title = row.title
  form.url = row.url
  form.categoryId = row.categoryId
  form.description = row.description
  visible.value = true
}

async function submit() {
  if (!form.title || !form.url || !form.categoryId) return ElMessage.warning('请填写完整')
  const payload = {
    title: form.title,
    url: form.url,
    categoryId: form.categoryId,
    description: form.description
  }
  if (form.id) await updateBookmark(form.id, payload)
  else await createBookmark(payload)
  ElMessage.success('保存成功')
  visible.value = false
  await loadBookmarks()
}

async function remove(id) {
  await ElMessageBox.confirm('确认删除该书签？', '提示', { type: 'warning' })
  await deleteBookmark(id)
  ElMessage.success('删除成功')
  await loadBookmarks()
}

onMounted(async () => {
  await loadCategories()
  await loadBookmarks()
})
</script>

<style scoped>
.bookmarks-layout {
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

.category-panel {
  background: #f8fafc;
  border-radius: 14px;
  padding: 12px;
  margin-bottom: 16px;
}

.category-title {
  font-weight: 600;
  margin-bottom: 8px;
}

.category-actions {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.category-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}

.bookmark-card {
  border-radius: 14px;
  padding: 14px;
  border: 1px solid #e2e8f0;
  background: #fff;
  display: flex;
  flex-direction: column;
  gap: 6px;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.08);
}

.bookmark-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bookmark-favicon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
}

.bookmark-favicon img {
  width: 20px;
  height: 20px;
}

.bookmark-title {
  font-weight: 600;
}

.bookmark-url {
  font-size: 12px;
  color: #2563eb;
  cursor: pointer;
}

.bookmark-desc {
  font-size: 12px;
  color: #64748b;
}

.bookmark-meta {
  margin-top: 4px;
}

.bookmark-actions {
  display: flex;
  gap: 8px;
}
</style>
