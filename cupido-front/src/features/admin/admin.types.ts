import type { CampaignStatus } from '@/features/campaigns/campaign.types'
import type { QuestionType } from '@/features/questionnaire/questionnaire.types'

export type QuestionCategory =
  | 'VALUES'
  | 'DATING_PREFERENCES'
  | 'ROMANTIC_EXPECTATIONS'
  | 'INTERESTS'
  | 'PERSONALITY'
  | 'LIFESTYLE'
export interface CampaignPayload {
  name: string
  slug: string
  startsAt: string
  registrationEndsAt: string
  matchingClosesAt: string
  twinsReleaseAt: string
  timezone: string
}
export interface QuestionOptionPayload {
  key: string
  label: string
  sortOrder: number
}
export interface QuestionPayload {
  code: string
  prompt: string
  type: QuestionType
  category: QuestionCategory
  options: QuestionOptionPayload[]
}
export interface AssignmentPayload {
  displayOrder: number
  required: boolean
}
export type AdminCampaignStatus = CampaignStatus
export interface CampaignQuestionResponse {
  questionId: string
  code: string
  prompt: string
  type: QuestionType
  category: QuestionCategory
  required: boolean
  displayOrder: number
  options: QuestionOptionPayload[]
}
