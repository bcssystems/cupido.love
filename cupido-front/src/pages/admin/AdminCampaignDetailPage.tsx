import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { CampaignStatusBadge } from '@/components/admin/CampaignStatusBadge'
import { CampaignTransitionDialog } from '@/components/admin/CampaignTransitionDialog'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { adminApi } from '@/features/admin/admin.api'
import type { CampaignQuestionResponse } from '@/features/admin/admin.types'
import type { CampaignResponse, CampaignStatus } from '@/features/campaigns/campaign.types'
import type { QuestionResponse } from '@/features/questionnaire/questionnaire.types'
import { ApiError } from '@/lib/errors'

const nextStatuses: Partial<Record<CampaignStatus, CampaignStatus[]>> = {
  DRAFT: ['OPEN'],
  OPEN: ['DRAFT', 'CLOSED'],
  CLOSED: ['MATCHING'],
  MATCHING: ['RELEASED'],
  RELEASED: ['ARCHIVED'],
}
export function AdminCampaignDetailPage() {
  const { campaignId = '' } = useParams<{ campaignId: string }>()
  const [campaign, setCampaign] = useState<CampaignResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [questions, setQuestions] = useState<CampaignQuestionResponse[]>([])
  const [availableQuestions, setAvailableQuestions] = useState<QuestionResponse[]>([])
  const [selectedQuestion, setSelectedQuestion] = useState('')
  const [assigning, setAssigning] = useState(false)
  const [error, setError] = useState('')
  const [transition, setTransition] = useState<CampaignStatus | null>(null)
  const load = useCallback(
    () =>
      adminApi
        .getCampaign(campaignId)
        .then((result) => {
          setCampaign(result)
          return Promise.all([adminApi.listCampaignQuestions(campaignId), adminApi.listQuestions()])
        })
        .then(([assigned, all]) => {
          setQuestions(assigned)
          setAvailableQuestions(
            all.filter(
              (question) => !assigned.some((item) => item.questionId === question.questionId),
            ),
          )
        })
        .catch((requestError) =>
          setError(
            requestError instanceof ApiError && requestError.status === 403
              ? requestError.message
              : 'No encontramos esta campaña administrativa.',
          ),
        )
        .finally(() => setLoading(false)),
    [campaignId],
  )
  useEffect(() => {
    void load()
  }, [load])
  async function confirmTransition() {
    if (!transition) return
    try {
      setCampaign(await adminApi.transitionCampaign(campaignId, transition))
      setTransition(null)
    } catch (requestError) {
      setError(
        requestError instanceof ApiError && requestError.status === 409
          ? 'La transición no es válida para el estado actual.'
          : 'No pudimos cambiar el estado de la campaña.',
      )
      setTransition(null)
    }
  }
  async function assignExistingQuestion() {
    if (!selectedQuestion) return
    setAssigning(true)
    try {
      await adminApi.assignQuestion(campaignId, selectedQuestion, {
        displayOrder: questions.length + 1,
        required: true,
      })
      setSelectedQuestion('')
      await load()
    } catch {
      setError('No pudimos asignar la pregunta a esta campaña.')
    } finally {
      setAssigning(false)
    }
  }
  if (loading) return <LoadingState label="Cargando campaña..." />
  if (error || !campaign)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="Campaña no disponible" tone="error">
          {error || 'No encontramos esta campaña.'}
        </Alert>
        <Link className="mt-4 inline-block text-sm text-rose-dark hover:underline" to="/admin">
          Volver al resumen
        </Link>
      </div>
    )
  const available = nextStatuses[campaign.status] || []
  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <Link className="text-sm font-medium text-rose-dark hover:underline" to="/admin">
        ← Volver al resumen
      </Link>
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <p className="text-sm text-muted">Campaña</p>
          <h1 className="mt-1 font-display text-4xl font-semibold">{campaign.name}</h1>
          <p className="mt-2 text-sm text-muted">/{campaign.slug}</p>
        </div>
        <CampaignStatusBadge status={campaign.status} />
      </div>
      {error && (
        <Alert title="No pudimos completar la acción" tone="error">
          {error}
        </Alert>
      )}
      <Card className="grid gap-5 p-6">
        <h2 className="font-display text-2xl font-semibold">Estado de la campaña</h2>
        <p className="text-sm leading-6 text-muted">
          Las transiciones son deliberadas y siempre se validan nuevamente en el backend.
        </p>
        <div className="flex flex-wrap items-center gap-3">
          {available.map((status) => (
            <Button key={status} onClick={() => setTransition(status)}>
              Cambiar a {label(status)}
            </Button>
          ))}
          {available.length === 0 && (
            <p className="text-sm text-muted">No hay transiciones disponibles desde este estado.</p>
          )}
          <Link
            className="inline-flex min-h-11 items-center justify-center rounded-xl border border-ink/15 px-4 text-sm font-semibold text-ink transition hover:border-rose-dark hover:text-rose-dark"
            to={`/admin/campaigns/${campaign.campaignId}/edit`}
          >
            Editar datos de la campaña
          </Link>
        </div>
      </Card>
      <Card className="grid gap-4 p-6">
        <h2 className="font-display text-2xl font-semibold">Preguntas</h2>
        <p className="text-sm leading-6 text-muted">
          Crea una pregunta y asígnala inmediatamente a esta campaña.
        </p>
        <Link to={`/admin/campaigns/${campaign.campaignId}/questions/new`}>
          <Button variant="secondary">Crear y asignar pregunta</Button>
        </Link>
        <div className="grid gap-3 rounded-2xl bg-lavender/60 p-4">
          <p className="font-semibold">Asignar una pregunta existente</p>
          <div className="flex flex-col gap-3 sm:flex-row">
            <select
              className="min-h-11 flex-1 rounded-xl border border-ink/15 bg-white px-3 text-sm"
              onChange={(event) => setSelectedQuestion(event.target.value)}
              value={selectedQuestion}
            >
              <option value="">Selecciona una pregunta</option>
              {availableQuestions.map((question) => (
                <option key={question.questionId} value={question.questionId}>
                  {question.code} · {question.prompt}
                </option>
              ))}
            </select>
            <Button
              disabled={!selectedQuestion}
              loading={assigning}
              onClick={() => void assignExistingQuestion()}
            >
              Asignar
            </Button>
          </div>
        </div>
        {questions.length ? (
          <div className="grid gap-2">
            {questions.map((question) => (
              <div className="rounded-2xl bg-cream p-4" key={question.questionId}>
                <div className="flex flex-wrap justify-between gap-2 text-xs font-semibold text-rose-dark">
                  <span>
                    #{question.displayOrder} · {question.code}
                  </span>
                  <span>{question.required ? 'Obligatoria' : 'Opcional'}</span>
                </div>
                <p className="mt-2 text-sm">{question.prompt}</p>
              </div>
            ))}
          </div>
        ) : (
          <p className="rounded-2xl bg-lavender p-4 text-sm leading-6 text-muted">
            Esta campaña todavía no tiene preguntas asignadas.
          </p>
        )}
      </Card>
      <CampaignTransitionDialog
        onClose={() => setTransition(null)}
        onConfirm={confirmTransition}
        open={Boolean(transition)}
        status={transition || 'DRAFT'}
      />
    </div>
  )
}
function label(status: CampaignStatus) {
  return {
    DRAFT: 'borrador',
    OPEN: 'abrir',
    CLOSED: 'cerrar',
    MATCHING: 'iniciar matching',
    RELEASED: 'liberar resultados',
    ARCHIVED: 'archivar',
  }[status]
}
