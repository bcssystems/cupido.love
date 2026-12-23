import { Globe2, ShieldCheck } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { authApi } from '@/features/auth/auth.api'

export function LoginPage() {
  return (
    <div className="mx-auto grid max-w-md gap-6">
      <div className="text-center">
        <p className="text-sm font-semibold uppercase tracking-[0.18em] text-rose-dark">
          Bienvenido de vuelta
        </p>
        <h1 className="mt-2 font-display text-4xl font-semibold text-ink">Entra a tu espacio</h1>
        <p className="mt-3 text-muted">Tus conexiones y tu privacidad, en un mismo lugar.</p>
      </div>
      <Card className="p-6 sm:p-8">
        <Button
          className="w-full"
          onClick={() => window.location.assign(authApi.oauthGoogleUrl())}
          size="lg"
        >
          <Globe2 aria-hidden="true" size={19} />
          Continuar con Google
        </Button>
        <div className="my-6 flex items-center gap-3 text-xs text-muted">
          <span className="h-px flex-1 bg-ink/10" />
          Inicio seguro
          <span className="h-px flex-1 bg-ink/10" />
        </div>
        <div className="rounded-2xl bg-sage/60 p-4 text-sm leading-6 text-ink">
          <ShieldCheck aria-hidden="true" className="mb-2 text-success" size={20} />
          <p>Tu sesión se protege con cookies seguras. Cupido no guarda tokens en tu navegador.</p>
        </div>
      </Card>
      <p className="text-center text-sm text-muted">
        ¿Es tu primera vez?{' '}
        <Link className="font-semibold text-rose-dark hover:underline" to="/signup">
          Crea tu cuenta
        </Link>
      </p>
    </div>
  )
}
