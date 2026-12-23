import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { CampaignForm } from '@/components/admin/CampaignForm'
import { LoadingState } from '@/components/feedback/LoadingState'
import { campaignApi } from '@/features/campaigns/campaign.api'
import { adminApi } from '@/features/admin/admin.api'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import type { CampaignPayload } from '@/features/admin/admin.types'
import { ApiError } from '@/lib/errors'

export function AdminCampaignFormPage() {
  const { campaignId } = useParams<{ campaignId: string }>()
  const navigate = useNavigate()
  const [campaign, setCampaign] = useState<CampaignResponse>()
  const [loading, setLoading] = useState(Boolean(campaignId))
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  useEffect(() => {
    if (!campaignId) return
    campaignApi
      .getActive()
      .then((result) => {
        if (result.campaignId !== campaignId)
          setError('Solo se puede editar la campaña activa con los contratos actuales.')
        else setCampaign(result)
      })
      .catch(() => setError('No encontramos esta campaña administrativa.'))
      .finally(() => setLoading(false))
  }, [campaignId])
  async function submit(values: CampaignPayload) {
    setSaving(true)
    setError('')
    try {
      const result = campaign
        ? await adminApi.updateCampaign(campaign.campaignId, {
            name: values.name,
            startsAt: values.startsAt,
            registrationEndsAt: values.registrationEndsAt,
            matchingClosesAt: values.matchingClosesAt,
            twinsReleaseAt: values.twinsReleaseAt,
            timezone: values.timezone,
          })
        : await adminApi.createCampaign(values)
      navigate(`/admin/campaigns/${result.campaignId}`)
    } catch (requestError) {
      setError(
        requestError instanceof ApiError ? requestError.message : 'No pudimos guardar la campaña.',
      )
    } finally {
      setSaving(false)
    }
  }
  if (loading) return <LoadingState label="Cargando campaña..." />
  return (
    <div className="mx-auto grid max-w-3xl gap-5">
      <Link className="text-sm font-medium text-rose-dark hover:underline" to="/admin">
        ← Volver al resumen
      </Link>
      <div>
        <h1 className="font-display text-4xl font-semibold">
          {campaign ? 'Editar campaña' : 'Nueva campaña'}
        </h1>
        <p className="mt-3 text-muted">
          Configura las fechas en orden: inicio, registro, matching y liberación.
        </p>
      </div>
      {error && (
        <Alert title="No pudimos completar la acción" tone="error">
          {error}
        </Alert>
      )}
      <CampaignForm
        campaign={campaign}
        key={campaign?.campaignId || 'new'}
        loading={saving}
        onSubmit={submit}
      />
    </div>
  )
}
