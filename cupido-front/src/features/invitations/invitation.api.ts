import { apiRequest } from '@/lib/apiClient'
import type { CreateInvitationPayload, InvitationResponse } from './invitation.types'

export const invitationApi = {
  list: () => apiRequest<InvitationResponse[]>('/users/me/invitations'),
  create: (payload: CreateInvitationPayload) =>
    apiRequest<InvitationResponse>('/users/me/invitations', { method: 'POST', body: payload }),
  revoke: (invitationId: string) =>
    apiRequest<void>(`/users/me/invitations/${invitationId}`, { method: 'DELETE' }),
}
