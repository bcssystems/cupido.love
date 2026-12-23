import { createContext } from 'react'
import type { UserResponse } from '@/types/api'

export type AuthStatus = 'loading' | 'authenticated' | 'anonymous'
export interface AuthContextValue {
  status: AuthStatus
  user: UserResponse | null
  reloadSession: () => Promise<void>
  logout: () => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)
