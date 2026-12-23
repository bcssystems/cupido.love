export type QuestionType = 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'SCALE' | 'SHORT_TEXT' | 'PLACE'

export interface QuestionOptionResponse {
  optionId: string
  key: string
  label: string
  sortOrder: number
}
export interface QuestionResponse {
  questionId: string
  code: string
  prompt: string
  type: QuestionType
  category: string
  required: boolean
  options: QuestionOptionResponse[]
}
export interface AnswerPayload {
  questionId: string
  value: unknown
}
export interface SubmitQuestionnairePayload {
  answers: AnswerPayload[]
}
export interface SubmissionResponse {
  submissionId: string
  source: string
  submittedAt: string
  answerCount: number
}
export type AnswerValues = Record<string, unknown>
