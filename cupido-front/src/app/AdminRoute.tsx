import type { PropsWithChildren } from 'react'
import { Navigate, Outlet } from 'react-router-dom'
import { LoadingState } from '@/components/feedback/LoadingState'
import { useAuth } from '@/features/auth/useAuth'
import { isAdmin } from '@/features/admin/admin.permissions'

export function AdminRoute({ children }: PropsWithChildren) {
  const { status, user } = useAuth()
  if (status === 'loading') return <LoadingState label="Verificando permisos..." />
  if (status !== 'authenticated') return <Navigate replace to="/login" />
  if (!isAdmin(user)) {
    return (
      <div className="mx-auto max-w-lg rounded-3xl bg-blush p-8 text-center text-error">
        <h1 className="font-display text-3xl font-semibold">Acceso restringido</h1>
        <p className="mt-3 text-sm leading-6">
          No tienes permisos para acceder al panel administrativo.
        </p>
      </div>
    )
  }
  return children ? <>{children}</> : <Outlet />
}
