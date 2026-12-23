import type { AnswerValues, QuestionResponse } from './questionnaire.types'

export function validateAnswers(questions: QuestionResponse[], answers: AnswerValues) {
  const errors: Record<string, string> = {}
  for (const question of questions) {
    const value = answers[question.questionId]
    if (question.required && isEmpty(value))
      errors[question.questionId] = 'Esta pregunta es obligatoria.'
    if (isEmpty(value)) continue
    if (
      question.type === 'SINGLE_CHOICE' &&
      (!isString(value) || !question.options.some((option) => option.key === value))
    )
      errors[question.questionId] = 'Selecciona una opción válida.'
    if (
      question.type === 'MULTIPLE_CHOICE' &&
      (!Array.isArray(value) ||
        value.length === 0 ||
        value.some(
          (item) => !isString(item) || !question.options.some((option) => option.key === item),
        ))
    )
      errors[question.questionId] = 'Selecciona opciones válidas.'
    if (
      question.type === 'SCALE' &&
      (!Number.isInteger(value) || Number(value) < 1 || Number(value) > 5)
    )
      errors[question.questionId] = 'Elige un valor del 1 al 5.'
    if (
      question.type === 'SHORT_TEXT' &&
      (!isString(value) || value.trim().length < 1 || value.trim().length > 500)
    )
      errors[question.questionId] = 'Escribe entre 1 y 500 caracteres.'
    if (question.type === 'PLACE' && (!isPlace(value) || !value.placeId.trim()))
      errors[question.questionId] = 'Selecciona un lugar válido.'
  }
  return errors
}

function isEmpty(value: unknown) {
  return (
    value === undefined ||
    value === null ||
    value === '' ||
    (Array.isArray(value) && value.length === 0)
  )
}
function isString(value: unknown): value is string {
  return typeof value === 'string'
}
function isPlace(value: unknown): value is { placeId: string } {
  return (
    typeof value === 'object' &&
    value !== null &&
    'placeId' in value &&
    typeof value.placeId === 'string'
  )
}
