import { useEffect, useState } from 'react'
import { LogOut } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { useAuth } from '@/features/auth/useAuth'
import { profileApi } from '@/features/profile/profile.api'
import type { ProfileResponse } from '@/features/profile/profile.types'
import { ApiError } from '@/lib/errors'

export function DashboardPage() {
  const { logout, user } = useAuth()
  const navigate = useNavigate()
  const [profile, setProfile] = useState<ProfileResponse | null>(null)
  const [profileError, setProfileError] = useState(false)

  useEffect(() => {
    profileApi
      .getProfile()
      .then(setProfile)
      .catch((error) => {
        if (error instanceof ApiError && error.status === 404)
          navigate('/app/onboarding', { replace: true })
        else setProfileError(true)
      })
  }, [navigate])

  async function handleLogout() {
    await logout()
    navigate('/login', { replace: true })
  }
  if (!profile && !profileError) return <LoadingState label="Preparando tu espacio..." />
  if (profileError)
    return (
      <div className="grid gap-4">
        <p>No pudimos cargar tu perfil.</p>
        <Button onClick={() => window.location.reload()}>Intentar nuevamente</Button>
      </div>
    )
  if (!profile?.profileCompleted) {
    navigate('/app/onboarding', { replace: true })
    return null
  }
  return (
    <div className="grid gap-6">
      <div>
        <p className="text-sm font-medium text-rose-dark">Tu espacio Cupido</p>
        <h1 className="mt-1 font-display text-4xl font-semibold text-ink">
          Hola, {user?.displayName || 'qué gusto verte'}
        </h1>
        <p className="mt-3 text-muted">
          Aquí comenzará tu experiencia de conexiones con intención.
        </p>
      </div>
      <Card className="p-6">
        <p className="text-sm text-muted">Sesión activa como</p>
        <p className="mt-1 font-semibold text-ink">{user?.email}</p>
        <Button className="mt-5" onClick={() => void handleLogout()} variant="ghost">
          <LogOut aria-hidden="true" size={17} />
          Cerrar sesión
        </Button>
      </Card>
    </div>
  )
}
