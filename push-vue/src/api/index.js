import axios from '../utils/axios'

/** 登录/注册失败时后端可能返回 400，仍带 JSON body { code, msg }；避免 axios 走 reject 导致只能拿到 “Request failed with status code 400” */
const accept4xxJson = {
  validateStatus(status) {
    return status >= 200 && status < 500
  }
}

export function apiLogin(payload) {
  return axios.post('/api/auth/login', payload, accept4xxJson).then(r => r.data)
}

export function apiRegister(payload) {
  return axios.post('/api/auth/register', payload, accept4xxJson).then(r => r.data)
}

export function apiResetPassword(payload) {
  return axios.post('/api/auth/reset-password', payload, accept4xxJson).then(r => r.data)
}

export function apiMe() {
  return axios.get('/api/auth/me').then(r => r.data)
}

export function apiListTags() {
  return axios.get('/api/tags').then(r => r.data)
}

export function apiBanners() {
  return axios.get('/api/banners').then(r => r.data)
}

export function apiRecommendGames(params) {
  return axios
    .get('/api/games/recommend', { params })
    .then(r => r.data)
}

export function apiSearchGames(params) {
  return axios
    .get('/api/games/recommend', { params })
    .then(r => r.data)
}

export function apiGameDetail(id) {
  return axios.get(`/api/games/${id}`).then(r => r.data)
}

export function apiGameComments(id, params) {
  return axios.get(`/api/games/${id}/comments`, { params }).then(r => r.data)
}

export function apiCreateGameComment(id, payload) {
  return axios.post(`/api/games/${id}/comments`, payload).then(r => r.data)
}

export function apiToggleGameCommentLike(gameId, commentId) {
  return axios.post(`/api/games/${gameId}/comments/${commentId}/like`).then(r => r.data)
}

export function apiDeleteGameComment(gameId, commentId) {
  return axios.delete(`/api/games/${gameId}/comments/${commentId}`).then(r => r.data)
}

export function apiToggleGameLike(id) {
  return axios.post(`/api/games/${id}/like`).then(r => r.data)
}

export function apiToggleGameFavorite(id) {
  return axios.post(`/api/games/${id}/favorite`).then(r => r.data)
}

export function apiRateGame(id, score) {
  return axios.post(`/api/games/${id}/rating`, { score }).then(r => r.data)
}

export function apiUpdateTags(payload) {
  return axios.post('/api/users/me/tags', payload).then(r => r.data)
}

export function apiChangePassword(payload) {
  return axios.post('/api/users/me/password', payload).then(r => r.data)
}

export function apiUploadAvatar(formData) {
  return axios.post('/api/users/me/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then(r => r.data)
}

export function apiMyFavorites(params) {
  return axios.get('/api/users/me/favorites', { params }).then(r => r.data)
}

// admin
export function adminListTags() {
  return axios.get('/api/admin/tags').then(r => r.data)
}

export function adminCreateTag(payload) {
  return axios.post('/api/admin/tags', payload).then(r => r.data)
}

export function adminUpdateTag(id, payload) {
  return axios.put(`/api/admin/tags/${id}`, payload).then(r => r.data)
}

export function adminDeleteTag(id) {
  return axios.delete(`/api/admin/tags/${id}`).then(r => r.data)
}

export function adminListGames() {
  return axios.get('/api/admin/games').then(r => r.data)
}

export function adminCreateGame(payload) {
  return axios.post('/api/admin/games', payload).then(r => r.data)
}

export function adminUpdateGame(id, payload) {
  return axios.put(`/api/admin/games/${id}`, payload).then(r => r.data)
}

export function adminDeleteGame(id) {
  return axios.delete(`/api/admin/games/${id}`).then(r => r.data)
}

export function adminListGameDetailImages(id) {
  return axios.get(`/api/admin/games/${id}/detail-images`).then(r => r.data)
}

export function adminSaveGameDetailImages(id, payload) {
  return axios.put(`/api/admin/games/${id}/detail-images`, payload).then(r => r.data)
}

export function adminListUsers() {
  return axios.get('/api/admin/users').then(r => r.data)
}

export function adminUpdateUserStatus(id, status) {
  return axios.patch(`/api/admin/users/${id}/status`, null, {
    params: { status }
  }).then(r => r.data)
}

export function adminUpdateUserRole(id, role) {
  return axios.patch(`/api/admin/users/${id}/role`, null, {
    params: { role }
  }).then(r => r.data)
}

export function adminUpdateUser(id, payload) {
  return axios.put(`/api/admin/users/${id}`, payload).then(r => r.data)
}

export function adminDeleteUser(id) {
  return axios.delete(`/api/admin/users/${id}`).then(r => r.data)
}

export function adminListBanners() {
  return axios.get('/api/admin/banners').then(r => r.data)
}

export function adminCreateBanner(payload) {
  return axios.post('/api/admin/banners', payload).then(r => r.data)
}

export function adminUpdateBanner(id, payload) {
  return axios.put(`/api/admin/banners/${id}`, payload).then(r => r.data)
}

export function adminDeleteBanner(id) {
  return axios.delete(`/api/admin/banners/${id}`).then(r => r.data)
}

