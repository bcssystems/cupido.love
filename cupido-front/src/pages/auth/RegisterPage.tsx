import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Input } from '@/components/ui/Input'
import { authApi } from '@/features/auth/auth.api'
import { useAuth } from '@/features/auth/useAuth'
import { ApiError } from '@/lib/errors'

export function RegisterPage() {
  const navigate = useNavigate()
  const { reloadSession } = useAuth()
  const [displayName, setDisplayName] = useState('')
  const [timezone] = useState(() => Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      await authApi.register({ displayName: displayName.trim() || undefined, timezone })
      await reloadSession()
      navigate('/app', { replace: true })
    } catch (requestError) {
      setError(
        requestError instanceof ApiError ? requestError.message : 'No pudimos crear tu cuenta.',
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="mx-auto grid max-w-md gap-6">
      <div className="text-center">
        <p className="text-sm font-semibold uppercase tracking-[0.18em] text-rose-dark">
          Un comienzo bonito
        </p>
        <h1 className="mt-2 font-display text-4xl font-semibold text-ink">Crea tu cuenta</h1>
        <p className="mt-3 text-muted">Solo pedimos lo necesario para empezar.</p>
      </div>
      <Card className="p-6 sm:p-8">
        <form className="grid gap-5" onSubmit={handleSubmit}>
          {error && (
            <Alert title="No pudimos continuar" tone="error">
              {error}
            </Alert>
          )}
          <Input
            autoComplete="nickname"
            id="displayName"
            label="¿Cómo quieres que te llamemos?"
            maxLength={100}
            onChange={(event) => setDisplayName(event.target.value)}
            placeholder="Tu nombre o apodo"
            value={displayName}
          />
          <Input
            disabled
            id="timezone"
            hint="Usaremos tu zona horaria para mostrarte los momentos correctos."
            label="Zona horaria"
            value={timezone}
            readOnly
          />
          <Button loading={loading} size="lg" type="submit">
            Crear cuenta
          </Button>
        </form>
      </Card>
      <p className="text-center text-sm text-muted">
        ¿Ya tienes cuenta?{' '}
        <Link className="font-semibold text-rose-dark hover:underline" to="/login">
          Inicia sesión
        </Link>
      </p>
    </div>
  )
}
