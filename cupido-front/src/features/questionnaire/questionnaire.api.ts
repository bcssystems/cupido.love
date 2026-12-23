import { apiRequest } from '@/lib/apiClient'
import type {
  QuestionResponse,
  SubmissionResponse,
  SubmitQuestionnairePayload,
} from './questionnaire.types'

export const questionnaireApi = {
  getQuestions: (campaignSlug: string) =>
    apiRequest<QuestionResponse[]>(`/campaigns/${encodeURIComponent(campaignSlug)}/questions`),
  submitSelf: (campaignId: string, payload: SubmitQuestionnairePayload) =>
    apiRequest<SubmissionResponse>(`/users/me/campaigns/${campaignId}/responses`, {
      method: 'POST',
      body: payload,
    }),
  submitInvitation: (token: string, payload: SubmitQuestionnairePayload) =>
    apiRequest<SubmissionResponse>(`/invitations/${encodeURIComponent(token)}/responses`, {
      method: 'POST',
      body: payload,
      retryOnUnauthorized: false,
    }),
}
