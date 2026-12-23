import type { UserResponse } from '@/types/api'

export function isAdmin(user: UserResponse | null) {
  return user?.role === 'ADMIN'
}
