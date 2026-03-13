import { createRouter, createWebHistory } from 'vue-router'
import NotesPage from '../views/NotesPage.vue'
import BookmarksPage from '../views/BookmarksPage.vue'
import SchedulesPage from '../views/SchedulesPage.vue'
import EnglishPage from '../views/EnglishPage.vue'

const routes = [
  { path: '/', redirect: '/notes' },
  { path: '/notes', component: NotesPage },
  { path: '/bookmarks', component: BookmarksPage },
  { path: '/schedules', component: SchedulesPage },
  { path: '/english', component: EnglishPage }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
