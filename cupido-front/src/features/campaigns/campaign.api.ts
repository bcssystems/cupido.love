import { apiRequest } from '@/lib/apiClient'
import type { CampaignResponse, InvitationPreviewResponse } from './campaign.types'

export const campaignApi = {
  getActive: () => apiRequest<CampaignResponse>('/campaigns/active'),
  getBySlug: (slug: string) =>
    apiRequest<CampaignResponse>(`/campaigns/${encodeURIComponent(slug)}`),
  getInvitationPreview: (token: string) =>
    apiRequest<InvitationPreviewResponse>(`/invitations/${encodeURIComponent(token)}`),
}
