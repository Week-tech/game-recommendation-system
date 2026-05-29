import Cookies from 'js-cookie'

const TOKEN_KEY = 'token'
const ROLE_KEY = 'role'

export function setAuth(token, role) {
  if (token) Cookies.set(TOKEN_KEY, token)
  if (role) Cookies.set(ROLE_KEY, role)
}

export function getToken() {
  return Cookies.get(TOKEN_KEY)
}

export function getRole() {
  return Cookies.get(ROLE_KEY)
}

export function clearAuth() {
  Cookies.remove(TOKEN_KEY)
  Cookies.remove(ROLE_KEY)
}

