const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
const ACCESS = 'pv.access'
const REFRESH = 'pv.refresh'
let refreshInProgress

async function refreshToken() {
  if (refreshInProgress) return refreshInProgress
  refreshInProgress = refreshTokenOnce()
  try { return await refreshInProgress } finally { refreshInProgress = null }
}

async function refreshTokenOnce() {
  const refreshToken = localStorage.getItem(REFRESH)
  if (!refreshToken) return false
  try {
    const response = await fetch(`${API_URL}/auth/refresh`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ refreshToken }) })
    if (!response.ok) return false
    const tokens = await response.json()
    localStorage.setItem(ACCESS, tokens.accessToken)
    localStorage.setItem(REFRESH, tokens.refreshToken)
    if (tokens.usuario) localStorage.setItem('pv.user', JSON.stringify(tokens.usuario))
    return true
  } catch { return false }
}

export async function api(path, options = {}, retry = true) {
  const headers = new Headers(options.headers || {})
  const token = localStorage.getItem(ACCESS)
  if (token) headers.set('Authorization', `Bearer ${token}`)
  if (options.body && !(options.body instanceof FormData)) headers.set('Content-Type', 'application/json')
  const response = await fetch(`${API_URL}${path}`, { ...options, headers })
  if (response.status === 401 && retry && !path.startsWith('/auth/')) {
    if (await refreshToken()) return api(path, options, false)
    localStorage.removeItem(ACCESS); localStorage.removeItem(REFRESH); localStorage.removeItem('pv.user'); window.dispatchEvent(new Event('pv:logout'))
  }
  if (response.status === 204) return null
  const raw = await response.text()
  let data
  try { data = raw ? JSON.parse(raw) : null } catch { data = raw }
  if (response.status === 400 && path === '/caja/actual' && data?.message === 'No hay caja abierta') return null
  if (!response.ok) throw new Error(data?.message || data?.error || (typeof data === 'string' ? data : `Error ${response.status}`))
  return data
}

export const get = (path) => api(path)
export const post = (path, body) => api(path, { method: 'POST', body: JSON.stringify(body) })
export const put = (path, body) => api(path, { method: 'PUT', body: JSON.stringify(body) })
export const patch = (path, body, query = '') => api(`${path}${query}`, { method: 'PATCH', ...(body === undefined ? {} : { body: JSON.stringify(body) }) })
export async function login(credentials) {
  const tokens = await post('/auth/login', credentials)
  localStorage.setItem(ACCESS, tokens.accessToken); localStorage.setItem(REFRESH, tokens.refreshToken); localStorage.setItem('pv.user', JSON.stringify(tokens.usuario))
  return tokens.usuario
}
export async function logout() {
  const refreshToken = localStorage.getItem(REFRESH)
  try { if (refreshToken) await post('/auth/logout', { refreshToken }) } finally { localStorage.removeItem(ACCESS); localStorage.removeItem(REFRESH); localStorage.removeItem('pv.user') }
}
export function hasSession() { return Boolean(localStorage.getItem(ACCESS)) }
export function savedUser() { try { return JSON.parse(localStorage.getItem('pv.user') || 'null') } catch { return null } }
export const endpoints = {
  auth: { login: '/auth/login', refresh: '/auth/refresh', logout: '/auth/logout' },
  users: '/usuarios', categories: '/categorias', products: '/productos', sales: '/ventas', payments: '/pagos',
  cash: { current: '/caja/actual', open: '/caja/abrir', movements: '/caja/movimientos', closes: '/caja/cortes' },
  inventory: { stock: '/inventario', movements: '/inventario/movimientos', adjustments: '/inventario/ajustes', entries: '/entradas' },
  reports: '/reportes', containers: '/envases'
}
