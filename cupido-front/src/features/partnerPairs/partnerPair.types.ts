import type { QuestionResponse } from '@/features/questionnaire/questionnaire.types'

export type PartnerPairStatus = 'PENDING' | 'ACTIVE' | 'CLOSED'
export interface PartnerPairResponse {
  pairId: string
  ownerUserId: string
  partnerUserId: string | null
  status: PartnerPairStatus
  expiresAt: string
  linkedAt: string | null
  invitationCode: string | null
}
export interface PartnerAnswerRequest {
  questionId: string
  value: unknown
}
export interface SubmitPartnerAnswersRequest {
  subjectUserId: string
  answers: PartnerAnswerRequest[]
}
export interface PartnerScoreResponse {
  pairId: string
  firstUserId: string
  firstUserName: string
  firstScore: number
  secondUserId: string
  secondUserName: string
  secondScore: number
  winnerUserId: string | null
  comparedQuestions: number
}
export type PartnerQuestion = QuestionResponse
