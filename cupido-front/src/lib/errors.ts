import type { ApiErrorShape } from '@/types/api'

export class ApiError extends Error {
  readonly status: number
  readonly code?: string
  readonly fieldErrors?: Record<string, string>

  constructor(status: number, payload?: ApiErrorShape | null) {
    super(payload?.message || defaultMessage(status))
    this.name = 'ApiError'
    this.status = status
    this.code = payload?.code
    this.fieldErrors = payload?.errors
  }
}

function defaultMessage(status: number) {
  if (status === 401) return 'Tu sesión ha terminado. Inicia sesión nuevamente.'
  if (status === 403) return 'No tienes permisos para realizar esta acción.'
  if (status === 400 || status === 422) return 'Revisa los datos e inténtalo nuevamente.'
  if (status === 404) return 'No encontramos el recurso solicitado.'
  if (status === 409) return 'La acción no es válida para el estado actual.'
  if (status === 429) return 'Has realizado demasiados intentos. Espera un momento.'
  return 'No pudimos completar la solicitud. Inténtalo nuevamente.'
}
