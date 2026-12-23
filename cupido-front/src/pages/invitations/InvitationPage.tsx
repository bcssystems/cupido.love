import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { campaignApi } from '@/features/campaigns/campaign.api'
import type { InvitationPreviewResponse } from '@/features/campaigns/campaign.types'
import { ApiError } from '@/lib/errors'

export function InvitationPage() {
  const { token = '' } = useParams<{ token: string }>()
  const [preview, setPreview] = useState<InvitationPreviewResponse | null>(null)
  const [error, setError] = useState('')
  useEffect(() => {
    campaignApi
      .getInvitationPreview(token)
      .then(setPreview)
      .catch((requestError) =>
        setError(
          requestError instanceof ApiError
            ? requestError.message
            : 'Esta invitación no está disponible.',
        ),
      )
  }, [token])
  if (error)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="Invitación no disponible" tone="error">
          {error}
        </Alert>
      </div>
    )
  if (!preview) return <LoadingState label="Revisando la invitación..." />
  const canAnswer = preview.remainingResponses > 0 && new Date(preview.expiresAt) > new Date()
  return (
    <div className="mx-auto max-w-lg">
      <Card className="grid gap-5 p-6 text-center sm:p-8">
        <p className="text-sm font-medium text-rose-dark">Te invitaron a Cupido</p>
        <h1 className="font-display text-4xl font-semibold text-ink">
          Ayuda a {preview.ownerDisplayName || 'alguien especial'}
        </h1>
        <p className="leading-7 text-muted">
          Responde unas preguntas sobre esa persona para ayudarle a descubrir su twin en{' '}
          {preview.campaignName}.
        </p>
        {canAnswer ? (
          <Button>
            <Link className="block" to={`/invite/${token}/form`}>
              Comenzar cuestionario
            </Link>
          </Button>
        ) : (
          <Alert title="Esta invitación ya no está disponible">
            Puede haber expirado o alcanzado el número máximo de respuestas.
          </Alert>
        )}
      </Card>
    </div>
  )
}
