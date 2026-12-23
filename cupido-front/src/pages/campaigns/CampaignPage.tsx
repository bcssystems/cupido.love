import { CalendarDays, ChevronRight } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Badge } from '@/components/ui/Badge'
import { Card } from '@/components/ui/Card'
import { campaignApi } from '@/features/campaigns/campaign.api'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import { ApiError } from '@/lib/errors'

export function CampaignPage() {
  const [campaign, setCampaign] = useState<CampaignResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => {
    campaignApi
      .getActive()
      .then(setCampaign)
      .catch((requestError) => {
        if (requestError instanceof ApiError && requestError.status === 404)
          setError('No hay una campaña activa en este momento.')
        else setError('No pudimos cargar la campaña.')
      })
      .finally(() => setLoading(false))
  }, [])
  if (loading) return <LoadingState label="Buscando la campaña activa..." />
  if (error || !campaign)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="Campaña no disponible" tone="info">
          {error || 'No hay una campaña activa.'}
        </Alert>
      </div>
    )
  const canAnswer = campaign.status === 'OPEN'
  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <div>
        <p className="text-sm font-medium text-rose-dark">Campaña activa</p>
        <h1 className="mt-1 font-display text-4xl font-semibold text-ink">{campaign.name}</h1>
        <p className="mt-3 text-muted">
          Responde con calma. Tus respuestas ayudan a encontrar conexiones con intención.
        </p>
      </div>
      <Card className="grid gap-5 p-6 sm:p-8">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <Badge tone={canAnswer ? 'sage' : 'lavender'}>{statusLabel(campaign.status)}</Badge>
          <span className="text-sm text-muted">Zona horaria: {campaign.timezone}</span>
        </div>
        <div className="grid gap-3 text-sm text-muted sm:grid-cols-2">
          <InfoItem label="Inicio" value={formatDate(campaign.startsAt, campaign.timezone)} />
          <InfoItem
            label="Cierre de respuestas"
            value={formatDate(campaign.registrationEndsAt, campaign.timezone)}
          />
        </div>
        {canAnswer ? (
          <Link
            className="inline-flex min-h-11 items-center justify-center gap-2 rounded-xl bg-rose-dark px-4 text-sm font-semibold text-white transition-colors hover:bg-rose-dark/90 focus-visible:outline-rose-dark"
            to={`/app/campaign/${campaign.slug}/form`}
          >
            Responder cuestionario <ChevronRight aria-hidden="true" size={18} />
          </Link>
        ) : (
          <Alert title="El cuestionario aún no está disponible">
            Podrás responder cuando la campaña se encuentre abierta.
          </Alert>
        )}
      </Card>
    </div>
  )
}

function InfoItem({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-start gap-3 rounded-2xl bg-cream p-3">
      <CalendarDays className="mt-0.5 shrink-0 text-rose-dark" size={18} />
      <span>
        <strong className="block font-medium text-ink">{label}</strong>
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
function statusLabel(status: CampaignResponse['status']) {
  return {
    DRAFT: 'Borrador',
    OPEN: 'Abierta',
    CLOSED: 'Cerrada',
    MATCHING: 'En matching',
    RELEASED: 'Resultados liberados',
    ARCHIVED: 'Archivada',
  }[status]
}
