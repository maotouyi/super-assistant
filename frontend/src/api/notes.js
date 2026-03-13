import http from './http'

export function fetchNoteCategories() {
  return http.get('/api/notes/categories')
}

export function createNoteCategory(payload) {
  return http.post('/api/notes/categories', payload)
}

export function updateNoteCategory(id, payload) {
  return http.put(`/api/notes/categories/${id}`, payload)
}

export function deleteNoteCategory(id) {
  return http.delete(`/api/notes/categories/${id}`)
}

export function fetchNotes(params) {
  return http.get('/api/notes', { params })
}

export function fetchNoteDetail(id) {
  return http.get(`/api/notes/${id}`)
}

export function createNote(payload) {
  return http.post('/api/notes', payload)
}

export function updateNote(id, payload) {
  return http.put(`/api/notes/${id}`, payload)
}

export function deleteNote(id) {
  return http.delete(`/api/notes/${id}`)
}
