import { Link } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { Button } from '@/components/ui/Button'

export function SessionExpiredPage() {
  return (
    <div className="mx-auto grid max-w-md gap-5">
      <Alert title="Tu sesión terminó">
        Por seguridad, vuelve a iniciar sesión para continuar.
      </Alert>
      <Button onClick={() => window.location.assign('/login')}>Iniciar sesión</Button>
      <Link className="text-center text-sm text-rose-dark hover:underline" to="/">
        Volver al inicio
      </Link>
    </div>
  )
}
