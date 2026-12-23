import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { CheckCircle2, HeartHandshake, ShieldCheck } from 'lucide-react'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Button } from '@/components/ui/Button'
import { ProfileForm } from '@/features/profile/ProfileForm'
import { profileApi } from '@/features/profile/profile.api'
import {
  genderLabels,
  orientationLabels,
  type ProfileResponse,
} from '@/features/profile/profile.types'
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
        <div className="flex flex-wrap items-center gap-3">
          <p className="text-sm font-semibold uppercase tracking-[0.16em] text-rose-dark">
            {onboarding ? 'Primeros pasos' : 'Tu información'}
          </p>
          {!onboarding && profile && (
            <span className="inline-flex items-center gap-1 rounded-full bg-mint px-3 py-1 text-xs font-semibold text-ink">
              <CheckCircle2 size={14} /> Perfil completo
            </span>
          )}
        </div>
        <h1 className="mt-2 font-display text-4xl font-semibold text-ink">
          {onboarding ? 'Completa tu perfil' : 'Mi perfil'}
        </h1>
        <p className="mt-3 max-w-2xl text-muted">
          {onboarding
            ? 'Completa estos pasos para preparar una experiencia de matching segura y pensada para ti. Los campos marcados son necesarios.'
            : 'Revisa y actualiza la información que compartes con Cupido. Tú decides qué datos mostrar.'}
        </p>
      </div>
      <div className="grid gap-3 sm:grid-cols-2">
        <div className="flex gap-3 rounded-2xl border border-ink/10 bg-white p-4 shadow-sm">
          <HeartHandshake className="mt-0.5 shrink-0 text-rose-dark" size={20} />
          <div>
            <p className="font-semibold text-ink">Matching con intención</p>
            <p className="mt-1 text-sm leading-5 text-muted">
              Tus preferencias ayudan a encontrar conexiones compatibles.
            </p>
          </div>
        </div>
        <div className="flex gap-3 rounded-2xl border border-ink/10 bg-white p-4 shadow-sm">
          <ShieldCheck className="mt-0.5 shrink-0 text-rose-dark" size={20} />
          <div>
            <p className="font-semibold text-ink">Privacidad primero</p>
            <p className="mt-1 text-sm leading-5 text-muted">
              Puedes cambiar tus permisos y visibilidad cuando quieras.
            </p>
          </div>
        </div>
      </div>
      {profile && !onboarding ? (
        <ProfileSummary profile={profile} />
      ) : (
        <ProfileForm initialProfile={profile} onSaved={setProfile} onboarding={onboarding} />
      )}
      {!onboarding && (
        <Link className="text-center text-sm text-rose-dark hover:underline" to="/app">
          Volver a mi espacio
        </Link>
      )}
    </div>
  )
}

function ProfileSummary({ profile }: { profile: ProfileResponse }) {
  const fields = [
    ['Fecha de nacimiento', new Date(`${profile.birthDate}T00:00:00`).toLocaleDateString('es-MX')],
    ['Ciudad', `${profile.city}, ${profile.country}`],
    ['Identidad', genderLabels[profile.genderIdentity]],
    ['Orientación', orientationLabels[profile.sexualOrientation]],
    ['Busca conocer', profile.preferredGenders.map((gender) => genderLabels[gender]).join(', ')],
    [
      'Instagram',
      profile.instagramVisible && profile.instagramUsername
        ? `@${profile.instagramUsername}`
        : 'No visible',
    ],
  ]
  return (
    <div className="grid gap-4">
      <div className="rounded-2xl border border-success/20 bg-sage/40 p-4 text-sm text-ink">
        <p className="font-semibold">Tu perfil está configurado</p>
        <p className="mt-1 text-muted">
          Esta vista es solo informativa. Tus datos están protegidos y no se pueden modificar desde
          aquí.
        </p>
      </div>
      <div className="grid gap-3 sm:grid-cols-2">
        {fields.map(([label, value]) => (
          <div className="rounded-2xl border border-ink/10 bg-white p-4" key={label}>
            <p className="text-xs font-semibold uppercase tracking-wide text-muted">{label}</p>
            <p className="mt-1 font-medium text-ink">{value}</p>
          </div>
        ))}
      </div>
      <div className="grid gap-3 sm:grid-cols-2">
        <div className="rounded-2xl bg-lavender/60 p-4 text-sm">
          <strong>Matching:</strong> {profile.matchingEnabled ? 'Activado' : 'Desactivado'}
        </div>
        <div className="rounded-2xl bg-lavender/60 p-4 text-sm">
          <strong>Solo mi ciudad:</strong> {profile.sameCityOnly ? 'Sí' : 'No'}
        </div>
      </div>
    </div>
  )
}
