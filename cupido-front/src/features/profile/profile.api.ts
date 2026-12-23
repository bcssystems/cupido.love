import { apiRequest } from '@/lib/apiClient'
import type { ProfilePayload, ProfileResponse } from './profile.types'

export const profileApi = {
  getProfile: () => apiRequest<ProfileResponse>('/users/me/profile'),
  updateProfile: (payload: ProfilePayload) =>
    apiRequest<ProfileResponse>('/users/me/profile', { method: 'PUT', body: payload }),
}
