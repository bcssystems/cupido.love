import { useEffect, useState } from 'react'
import { Alert } from '@/components/feedback/Alert'
import { EmptyState } from '@/components/feedback/EmptyState'
import { LoadingState } from '@/components/feedback/LoadingState'
import { TwinCard } from '@/components/twins/TwinCard'
import { TwinPrivacyNotice } from '@/components/twins/TwinPrivacyNotice'
import { campaignApi } from '@/features/campaigns/campaign.api'
import { twinApi } from '@/features/twins/twin.api'
import type { TwinResponse } from '@/features/twins/twin.types'
import { ApiError } from '@/lib/errors'

export function TwinsPage() {
  const [twins, setTwins] = useState<TwinResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  async function load() {
    setLoading(true)
    setError('')
    try {
      const campaign = await campaignApi.getActive()
      setTwins(await twinApi.list(campaign.campaignId))
    } catch (requestError) {
      setError(
        requestError instanceof ApiError && requestError.status === 404
          ? 'Todavía no tienes un twin liberado.'
          : 'No pudimos cargar tus twins.',
      )
    } finally {
      setLoading(false)
    }
  }
  useEffect(() => {
    queueMicrotask(() => void load())
  }, [])
  if (loading) return <LoadingState label="Buscando tus twins..." />
  return (
    <div className="mx-auto grid max-w-5xl gap-6">
      <div>
        <p className="text-sm font-medium text-rose-dark">Conexiones liberadas</p>
        <h1 className="mt-1 font-display text-4xl font-semibold text-ink">Mis twins</h1>
        <p className="mt-3 text-muted">
          Conoce tus coincidencias y decide cómo interactuar con la información compartida.
        </p>
      </div>
      <TwinPrivacyNotice />
      {error ? (
        <div>
          <Alert title="No hay twins disponibles" tone="info">
            {error}
          </Alert>
        </div>
      ) : twins.length === 0 ? (
        <EmptyState
          description="Cuando se liberen tus resultados, aparecerán aquí."
          title="Todavía no tienes un twin liberado"
        />
      ) : (
        <div className="grid gap-5 md:grid-cols-2">
          {twins.map((twin) => (
            <TwinCard
              key={twin.matchId}
              onBlocked={(matchId) =>
                setTwins((current) => current.filter((item) => item.matchId !== matchId))
              }
              twin={twin}
            />
          ))}
        </div>
      )}
    </div>
  )
}
