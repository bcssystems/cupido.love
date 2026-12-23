import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { LoadingState } from '@/components/feedback/LoadingState'
import { useAuth } from '@/features/auth/useAuth'

export function ProtectedRoute() {
  const { status } = useAuth()
  const location = useLocation()
  if (status === 'loading') return <LoadingState label="Comprobando tu sesión..." />
  if (status === 'anonymous') return <Navigate replace state={{ from: location }} to="/login" />
  return <Outlet />
}
