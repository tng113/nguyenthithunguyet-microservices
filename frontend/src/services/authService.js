// Mock Authentication tập trung – sẽ thay bằng Auth Service/JWT ở các Lab sau.
const SESSION_KEY = 'wellnest-admin-authenticated'

const mockUsers = [
  { id: 1, username: 'admin@wellnest.local', password: 'admin123', fullName: 'Nguyễn Thị Thu Nguyệt', role: 'Admin' },
  { id: 2, username: 'letan@wellnest.local', password: 'letan123', fullName: 'Lễ tân WellNest', role: 'Receptionist' },
]

export function login(username, password) {
  const user = mockUsers.find(u => u.username === username.trim().toLowerCase() && u.password === password)
  if (!user) return null
  sessionStorage.setItem(SESSION_KEY, String(user.id))
  return getCurrentUser()
}

export function logout() {
  sessionStorage.removeItem(SESSION_KEY)
}

export function getCurrentUser() {
  const id = Number(sessionStorage.getItem(SESSION_KEY))
  const user = mockUsers.find(u => u.id === id)
  if (!user) return null
  return { id: user.id, username: user.username, fullName: user.fullName, role: user.role }
}
