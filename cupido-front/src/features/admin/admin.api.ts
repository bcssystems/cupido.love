import { apiRequest } from '@/lib/apiClient'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import type {
  AssignmentPayload,
  CampaignPayload,
  CampaignQuestionResponse,
  QuestionPayload,
} from './admin.types'
import type { QuestionResponse } from '@/features/questionnaire/questionnaire.types'

export const adminApi = {
  createCampaign: (payload: CampaignPayload) =>
    apiRequest<CampaignResponse>('/admin/campaigns', { method: 'POST', body: payload }),
  updateCampaign: (campaignId: string, payload: Omit<CampaignPayload, 'slug'>) =>
    apiRequest<CampaignResponse>(`/admin/campaigns/${campaignId}`, {
      method: 'PUT',
      body: payload,
    }),
  transitionCampaign: (campaignId: string, status: CampaignResponse['status']) =>
    apiRequest<CampaignResponse>(`/admin/campaigns/${campaignId}/transition`, {
      method: 'POST',
      body: { status },
    }),
  listCampaigns: () => apiRequest<CampaignResponse[]>('/admin/campaigns'),
  getCampaign: (campaignId: string) =>
    apiRequest<CampaignResponse>(`/admin/campaigns/${campaignId}`),
  listQuestions: () => apiRequest<QuestionResponse[]>('/admin/questions'),
  updateQuestion: (questionId: string, payload: Omit<QuestionPayload, 'code'>) =>
    apiRequest<QuestionResponse>(`/admin/questions/${questionId}`, {
      method: 'PUT',
      body: payload,
    }),
  listCampaignQuestions: (campaignId: string) =>
    apiRequest<CampaignQuestionResponse[]>(`/admin/campaigns/${campaignId}/questions`),
  createQuestion: (payload: QuestionPayload) =>
    apiRequest<QuestionResponse>('/admin/questions', { method: 'POST', body: payload }),
  assignQuestion: (campaignId: string, questionId: string, payload: AssignmentPayload) =>
    apiRequest<void>(`/admin/campaigns/${campaignId}/questions/${questionId}`, {
      method: 'POST',
      body: payload,
    }),
}
