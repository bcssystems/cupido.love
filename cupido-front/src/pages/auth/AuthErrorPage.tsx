import { Link, useSearchParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { Button } from '@/components/ui/Button'

export function AuthErrorPage() {
  const [params] = useSearchParams()
  const reason = params.get('reason')
  return (
    <div className="mx-auto grid max-w-md gap-5">
      <Alert title="No pudimos iniciar tu sesión" tone="error">
        {reason === 'login_rejected'
          ? 'La cuenta no pudo ser aceptada. Inténtalo con otra cuenta.'
          : 'Vuelve a intentarlo o utiliza otro método de acceso.'}
      </Alert>
      <Button onClick={() => window.location.assign('/login')}>Volver al inicio de sesión</Button>
      <Link className="text-center text-sm text-rose-dark hover:underline" to="/">
        Volver al inicio
      </Link>
    </div>
  )
}
