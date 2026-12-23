import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { CampaignStatusBadge } from '@/components/admin/CampaignStatusBadge'
import { Card } from '@/components/ui/Card'
import { RetryAlert } from '@/components/feedback/RetryAlert'
import { adminApi } from '@/features/admin/admin.api'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'

export function AdminCampaignsPage() {
  const [campaigns, setCampaigns] = useState<CampaignResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const load = useCallback(() => {
    setLoading(true)
    setError('')
    adminApi
      .listCampaigns()
      .then(setCampaigns)
      .catch(() => setError('No pudimos cargar las campañas.'))
      .finally(() => setLoading(false))
  }, [])
  useEffect(() => {
    queueMicrotask(() => void load())
  }, [load])
  if (loading) return <LoadingState label="Cargando campañas..." />
  return (
    <div className="grid gap-6">
      <div>
        <h1 className="font-display text-4xl font-semibold">Campañas</h1>
        <p className="mt-3 text-muted">Consulta y administra todos los ciclos de Cupido.</p>
      </div>
      {error && <RetryAlert message={error} onRetry={() => void load()} />}
      {campaigns.length === 0 ? (
        <Alert title="No hay campañas">Crea la primera campaña desde el panel.</Alert>
      ) : (
        <div className="grid gap-3">
          {campaigns.map((campaign) => (
            <Card
              className="grid gap-4 p-5 sm:grid-cols-[1fr_auto] sm:items-center"
              key={campaign.campaignId}
            >
              <div>
                <div className="flex flex-wrap items-center gap-3">
                  <h2 className="font-semibold">{campaign.name}</h2>
                  <CampaignStatusBadge status={campaign.status} />
                </div>
                <p className="mt-2 text-sm text-muted">
                  /{campaign.slug} · Inicio: {formatDate(campaign.startsAt, campaign.timezone)}
                </p>
              </div>
              <Link
                className="rounded-xl bg-blush px-4 py-3 text-center text-sm font-semibold text-rose-dark"
                to={`/admin/campaigns/${campaign.campaignId}`}
              >
                Administrar
              </Link>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}
function formatDate(value: string, timezone: string) {
  return new Intl.DateTimeFormat('es', { dateStyle: 'medium', timeZone: timezone }).format(
    new Date(value),
  )
}
