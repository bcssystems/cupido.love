import { CalendarDays, ChevronRight, PlusCircle } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { CampaignStatusBadge } from '@/components/admin/CampaignStatusBadge'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { campaignApi } from '@/features/campaigns/campaign.api'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import { ApiError } from '@/lib/errors'

export function AdminDashboardPage() {
  const [campaign, setCampaign] = useState<CampaignResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => {
    campaignApi
      .getActive()
      .then(setCampaign)
      .catch((requestError) => {
        if (!(requestError instanceof ApiError && requestError.status === 404))
          setError('No pudimos cargar la campaña activa.')
      })
      .finally(() => setLoading(false))
  }, [])
  if (loading) return <LoadingState label="Cargando el panel..." />
  return (
    <div className="grid gap-6">
      <div>
        <p className="text-sm font-medium text-rose-dark">Administración</p>
        <h1 className="mt-1 font-display text-4xl font-semibold text-ink">Resumen</h1>
        <p className="mt-3 text-muted">Gestiona campañas y preguntas desde un espacio protegido.</p>
      </div>
      {error && (
        <Alert title="No pudimos cargar el resumen" tone="error">
          {error}
        </Alert>
      )}
      <div className="grid gap-4 sm:grid-cols-2">
        <Card className="grid gap-4 p-6">
          <PlusCircle className="text-rose-dark" size={25} />
          <div>
            <h2 className="font-display text-2xl font-semibold">Crear campaña</h2>
            <p className="mt-2 text-sm leading-6 text-muted">
              Define fechas, zona horaria y el ciclo de tu próxima experiencia.
            </p>
          </div>
          <Link to="/admin/campaigns/new">
            <Button>
              Crear campaña <ChevronRight size={17} />
            </Button>
          </Link>
        </Card>
        <Card className="grid gap-4 p-6">
          <PlusCircle className="text-rose-dark" size={25} />
          <div>
            <h2 className="font-display text-2xl font-semibold">Crear pregunta</h2>
            <p className="mt-2 text-sm leading-6 text-muted">
              Crea preguntas reutilizables y asígnalas a una campaña.
            </p>
          </div>
          <Link to="/admin/questions/new">
            <Button variant="secondary">
              Nueva pregunta <ChevronRight size={17} />
            </Button>
          </Link>
        </Card>
      </div>
      {campaign ? (
        <Card className="grid gap-5 p-6">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="text-sm text-muted">Campaña activa</p>
              <h2 className="mt-1 font-display text-2xl font-semibold">{campaign.name}</h2>
            </div>
            <CampaignStatusBadge status={campaign.status} />
          </div>
          <div className="grid gap-3 text-sm text-muted sm:grid-cols-2">
            <Info label="Inicio" value={formatDate(campaign.startsAt, campaign.timezone)} />
            <Info
              label="Cierre de registro"
              value={formatDate(campaign.registrationEndsAt, campaign.timezone)}
            />
          </div>
          <Link
            className="text-sm font-semibold text-rose-dark hover:underline"
            to={`/admin/campaigns/${campaign.campaignId}`}
          >
            Administrar campaña <ChevronRight className="inline" size={16} />
          </Link>
        </Card>
      ) : (
        <Alert title="No hay campaña activa">
          Puedes crear una campaña para comenzar a configurar el próximo ciclo.
        </Alert>
      )}
    </div>
  )
}
function Info({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-center gap-2 rounded-2xl bg-cream p-3">
      <CalendarDays size={17} />{' '}
      <span>
        <strong className="mr-1 text-ink">{label}:</strong>
        {value}
      </span>
    </div>
  )
}
function formatDate(value: string, timezone: string) {
  return new Intl.DateTimeFormat('es', {
    dateStyle: 'medium',
    timeStyle: 'short',
    timeZone: timezone,
  }).format(new Date(value))
}
