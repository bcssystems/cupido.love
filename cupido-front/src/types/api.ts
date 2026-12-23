export interface ApiResponse<T> {
  success: boolean
  data: T
  pagination?: unknown
  timestamp: string
}

export interface UserResponse {
  id: string
  email: string
  displayName: string | null
  timezone: string
  role?: 'USER' | 'ADMIN'
}

export interface ApiErrorShape {
  code?: string
  message?: string
  errors?: Record<string, string>
}
