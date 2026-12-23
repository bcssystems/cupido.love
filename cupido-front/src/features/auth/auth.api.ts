import { apiRequest } from '@/lib/apiClient'
import type { UserResponse } from '@/types/api'

export interface RegisterPayload {
  timezone: string
  displayName?: string
}

export const authApi = {
  signupStatus: () => apiRequest<{ ready: boolean }>('/auth/signup/status'),
  getMe: () => apiRequest<UserResponse>('/users/me'),
  register: (payload: RegisterPayload) =>
    apiRequest<UserResponse>('/auth/register', { method: 'POST', body: payload }),
  logout: () => apiRequest<void>('/auth/logout', { method: 'POST', retryOnUnauthorized: false }),
  oauthGoogleUrl: () => '/oauth2/authorization/google',
}
