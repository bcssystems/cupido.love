import { getCsrfToken } from './csrf'
import { ApiError } from './errors'
import type { ApiErrorShape, ApiResponse } from '@/types/api'

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '/api/v1').replace(/\/$/, '')
type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'

interface RequestOptions extends Omit<RequestInit, 'body' | 'method'> {
  method?: HttpMethod
  body?: unknown
  retryOnUnauthorized?: boolean
}

let refreshPromise: Promise<void> | null = null

async function rawRequest<T>(path: string, options: RequestOptions = {}) {
  const method = options.method || 'GET'
  const headers = new Headers(options.headers)
  if (options.body !== undefined) headers.set('Content-Type', 'application/json')
  if (method !== 'GET') {
    const csrfResponse = await fetch(`${API_BASE_URL}/auth/csrf`, { credentials: 'include' })
    const csrfPayload = (await csrfResponse.json()) as {
      data?: { token?: string }
      token?: string
    }
    const csrfToken = csrfPayload.data?.token || csrfPayload.token || getCsrfToken()
    if (csrfToken) headers.set('X-XSRF-TOKEN', csrfToken)
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
    credentials: 'include',
    headers,
    method,
  })

  if (response.status === 204) return undefined as T
  const contentType = response.headers.get('content-type') || ''
  const payload = contentType.includes('application/json') ? await response.json() : null
  if (!response.ok) throw new ApiError(response.status, payload as ApiErrorShape | null)
  if (payload && typeof payload === 'object' && 'success' in payload) {
    return (payload as ApiResponse<T>).data
  }
  return payload as T
}

async function refreshSession() {
  if (!refreshPromise) {
    refreshPromise = rawRequest<void>('/auth/refresh', {
      method: 'POST',
      retryOnUnauthorized: false,
    }).finally(() => {
      refreshPromise = null
    })
  }
  return refreshPromise
}

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  try {
    return await rawRequest<T>(path, options)
  } catch (error) {
    const canRefresh = options.retryOnUnauthorized !== false && !path.startsWith('/auth/')
    if (!(error instanceof ApiError) || error.status !== 401 || !canRefresh) throw error
    await refreshSession()
    return rawRequest<T>(path, { ...options, retryOnUnauthorized: false })
  }
}
