import http from './http'

export function fetchBookmarkCategories() {
  return http.get('/api/bookmarks/categories')
}

export function createBookmarkCategory(payload) {
  return http.post('/api/bookmarks/categories', payload)
}

export function updateBookmarkCategory(id, payload) {
  return http.put(`/api/bookmarks/categories/${id}`, payload)
}

export function deleteBookmarkCategory(id) {
  return http.delete(`/api/bookmarks/categories/${id}`)
}

export function fetchBookmarks(params) {
  return http.get('/api/bookmarks', { params })
}

export function createBookmark(payload) {
  return http.post('/api/bookmarks', payload)
}

export function updateBookmark(id, payload) {
  return http.put(`/api/bookmarks/${id}`, payload)
}

export function deleteBookmark(id) {
  return http.delete(`/api/bookmarks/${id}`)
}

export function resolveFavicon(url) {
  if (!url) return ''
  try {
    const target = new URL(url)
    return `https://www.google.com/s2/favicons?domain=${target.hostname}&sz=64`
  } catch (error) {
    return ''
  }
}
