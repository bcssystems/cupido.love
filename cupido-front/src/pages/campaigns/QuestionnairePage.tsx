import { useEffect, useState } from 'react'
import { CheckCircle2 } from 'lucide-react'
import { useParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { QuestionCard } from '@/components/questionnaire/QuestionCard'
import { QuestionnaireProgress } from '@/components/questionnaire/QuestionnaireProgress'
import { campaignApi } from '@/features/campaigns/campaign.api'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import { questionnaireApi } from '@/features/questionnaire/questionnaire.api'
import type { AnswerValues, QuestionResponse } from '@/features/questionnaire/questionnaire.types'
import { validateAnswers } from '@/features/questionnaire/questionnaire.validation'
import { ApiError } from '@/lib/errors'

export function QuestionnairePage({ invitationToken = false }: { invitationToken?: boolean }) {
  const { slug, token: routeToken } = useParams<{ slug: string; token: string }>()
  const token = invitationToken ? routeToken : undefined
  const [campaign, setCampaign] = useState<CampaignResponse | null>(null)
  const [questions, setQuestions] = useState<QuestionResponse[]>([])
  const [answers, setAnswers] = useState<AnswerValues>({})
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [current, setCurrent] = useState(0)
  const [loading, setLoading] = useState(true)
  const [loadingError, setLoadingError] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    let active = true
    const load = async () => {
      try {
        const invitation = token ? await campaignApi.getInvitationPreview(token) : null
        const loadedCampaign = invitation
          ? await campaignApi.getBySlug(invitation.campaignSlug)
          : await campaignApi.getActive()
        const loadedQuestions = await questionnaireApi.getQuestions(loadedCampaign.slug)
        if (active) {
          setCampaign(loadedCampaign)
          setQuestions(loadedQuestions)
        }
      } catch (error) {
        if (active)
          setLoadingError(
            error instanceof ApiError && error.status === 404
              ? 'La campaña o sus preguntas no están disponibles.'
              : 'No pudimos cargar el cuestionario.',
          )
      } finally {
        if (active) setLoading(false)
      }
    }
    void load()
    return () => {
      active = false
    }
  }, [slug, token])

  function updateAnswer(questionId: string, value: unknown) {
    setAnswers((currentAnswers) => ({ ...currentAnswers, [questionId]: value }))
    setErrors((currentErrors) => {
      const next = { ...currentErrors }
      delete next[questionId]
      return next
    })
  }
  function validateCurrent() {
    if (!questions[current]) return true
    const currentErrors = validateAnswers([questions[current]], answers)
    setErrors((previous) => ({ ...previous, ...currentErrors }))
    return Object.keys(currentErrors).length === 0
  }
  async function submit() {
    const validationErrors = validateAnswers(questions, answers)
    setErrors(validationErrors)
    if (Object.keys(validationErrors).length > 0) {
      const firstError = questions.findIndex((question) => validationErrors[question.questionId])
      setCurrent(Math.max(firstError, 0))
      return
    }
    if (!campaign) return
    setSubmitting(true)
    try {
      const payload = {
        answers: questions.map((question) => ({
          questionId: question.questionId,
          value: answers[question.questionId],
        })),
      }
      if (token) await questionnaireApi.submitInvitation(token, payload)
      else await questionnaireApi.submitSelf(campaign.campaignId, payload)
      setSubmitted(true)
    } catch (error) {
      setLoadingError(
        error instanceof ApiError ? error.message : 'No pudimos enviar tus respuestas.',
      )
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <LoadingState label="Preparando tus preguntas..." />
  if (loadingError && !campaign)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="Cuestionario no disponible" tone="error">
          {loadingError}
        </Alert>
      </div>
    )
  if (submitted) return <SuccessPage invitation={Boolean(invitationToken)} />
  if (!campaign || questions.length === 0)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="No hay preguntas disponibles">
          Este cuestionario todavía no tiene preguntas.
        </Alert>
      </div>
    )
  const question = questions[current]
  const answered = questions.filter((item) => !isEmpty(answers[item.questionId])).length
  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <div>
        <p className="text-sm font-medium text-rose-dark">{campaign.name}</p>
        <h1 className="mt-1 font-display text-4xl font-semibold text-ink">Tu cuestionario</h1>
      </div>
      <QuestionnaireProgress answered={answered} total={questions.length} />
      {loadingError && (
        <Alert title="No pudimos enviar el cuestionario" tone="error">
          {loadingError}
        </Alert>
      )}
      <QuestionCard
        error={errors[question.questionId]}
        onChange={(value) => updateAnswer(question.questionId, value)}
        question={question}
        value={answers[question.questionId]}
      />
      <div className="flex flex-col-reverse gap-3 sm:flex-row sm:justify-between">
        <Button
          disabled={current === 0 || submitting}
          onClick={() => setCurrent((value) => value - 1)}
          type="button"
          variant="ghost"
        >
          Anterior
        </Button>
        {current < questions.length - 1 ? (
          <Button
            onClick={() => {
              if (validateCurrent()) setCurrent((value) => value + 1)
            }}
            type="button"
          >
            Siguiente
          </Button>
        ) : (
          <Button loading={submitting} onClick={() => void submit()} type="button">
            Enviar respuestas
          </Button>
        )}
      </div>
    </div>
  )
}

function SuccessPage({ invitation }: { invitation: boolean }) {
  return (
    <Card className="mx-auto grid max-w-lg justify-items-center gap-4 p-8 text-center sm:p-12">
      <CheckCircle2 className="text-success" size={48} />
      <h1 className="font-display text-3xl font-semibold text-ink">¡Cuestionario enviado!</h1>
      <p className="leading-7 text-muted">
        Tus respuestas fueron recibidas.{' '}
        {invitation
          ? 'Gracias por ayudar a alguien especial.'
          : 'Cupido las tendrá en cuenta para encontrar conexiones con intención.'}
      </p>
    </Card>
  )
}
function isEmpty(value: unknown) {
  return (
    value === undefined ||
    value === null ||
    value === '' ||
    (Array.isArray(value) && value.length === 0)
  )
}
