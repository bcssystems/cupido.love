import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Button } from '@/components/ui/Button'
import { ProfileForm } from '@/features/profile/ProfileForm'
import { profileApi } from '@/features/profile/profile.api'
import type { ProfileResponse } from '@/features/profile/profile.types'
import { ApiError } from '@/lib/errors'

export function ProfilePage({ onboarding = false }: { onboarding?: boolean }) {
  const [profile, setProfile] = useState<ProfileResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    profileApi
      .getProfile()
      .then((result) => {
        if (active) setProfile(result)
      })
      .catch((requestError) => {
        if (!active) return
        if (!(requestError instanceof ApiError && requestError.status === 404))
          setError('No pudimos cargar tu perfil.')
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  if (loading) return <LoadingState label="Cargando tu perfil..." />
  if (error)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="No pudimos cargar tu perfil" tone="error">
          {error}
        </Alert>
        <Button className="mt-4" onClick={() => window.location.reload()}>
          Intentar nuevamente
        </Button>
      </div>
    )

  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <div>
        <p className="text-sm font-medium text-rose-dark">
          {onboarding ? 'Primeros pasos' : 'Tu información'}
        </p>
        <h1 className="mt-1 font-display text-4xl font-semibold text-ink">
          {onboarding ? 'Completa tu perfil' : 'Mi perfil'}
        </h1>
        <p className="mt-3 max-w-2xl text-muted">
          {onboarding
            ? 'Completa estos pasos para preparar una experiencia de matching segura y pensada para ti.'
            : 'Revisa y actualiza la información que compartes con Cupido.'}
        </p>
      </div>
      <ProfileForm initialProfile={profile} onSaved={setProfile} onboarding={onboarding} />
      {!onboarding && (
        <Link className="text-center text-sm text-rose-dark hover:underline" to="/app">
          Volver a mi espacio
        </Link>
      )}
    </div>
  )
}
