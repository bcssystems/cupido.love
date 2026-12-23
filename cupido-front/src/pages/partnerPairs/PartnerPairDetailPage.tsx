import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { QuestionCard } from '@/components/questionnaire/QuestionCard'
import { QuestionnaireProgress } from '@/components/questionnaire/QuestionnaireProgress'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { useAuth } from '@/features/auth/useAuth'
import { partnerPairApi } from '@/features/partnerPairs/partnerPair.api'
import type {
  PartnerPairResponse,
  PartnerQuestion,
  PartnerScoreResponse,
} from '@/features/partnerPairs/partnerPair.types'
import type { AnswerValues } from '@/features/questionnaire/questionnaire.types'
import { validateAnswers } from '@/features/questionnaire/questionnaire.validation'
import { ApiError } from '@/lib/errors'
import { PartnerScoreCard } from '@/components/partnerPairs/PartnerScoreCard'

export function PartnerPairDetailPage() {
  const { pairId = '' } = useParams<{ pairId: string }>()
  const { user } = useAuth()
  const [pair, setPair] = useState<PartnerPairResponse | null>(null)
  const [questions, setQuestions] = useState<PartnerQuestion[]>([])
  const [score, setScore] = useState<PartnerScoreResponse | null>(null)
  const [subjectId, setSubjectId] = useState('')
  const [answers, setAnswers] = useState<Record<string, AnswerValues>>({})
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    Promise.all([
      partnerPairApi.list(),
      partnerPairApi.questions(pairId),
      partnerPairApi.score(pairId).catch(() => null),
    ])
      .then(([pairs, loadedQuestions, loadedScore]) => {
        const current = pairs.find((item) => item.pairId === pairId)
        if (active) {
          setPair(current || null)
          setQuestions(loadedQuestions)
          setScore(loadedScore)
          setSubjectId(user?.id || current?.ownerUserId || '')
        }
      })
      .catch((requestError) => {
        if (active)
          setError(
            requestError instanceof ApiError
              ? requestError.message
              : 'No pudimos cargar esta dinámica.',
          )
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [pairId, user?.id])
  const otherId = pair && user?.id === pair.ownerUserId ? pair.partnerUserId : pair?.ownerUserId
  const currentAnswers = answers[subjectId] || {}
  const answered = questions.filter(
    (question) => !isEmpty(currentAnswers[question.questionId]),
  ).length
  function updateAnswer(questionId: string, value: unknown) {
    setAnswers((current) => ({
      ...current,
      [subjectId]: { ...(current[subjectId] || {}), [questionId]: value },
    }))
    setErrors((current) => {
      const next = { ...current }
      delete next[questionId]
      return next
    })
  }
  async function saveAnswers() {
    const missing = questions.reduce<Record<string, string>>((result, question) => {
      if (isEmpty(currentAnswers[question.questionId]))
        result[question.questionId] = 'Responde esta pregunta para continuar.'
      return result
    }, {})
    const typedErrors = { ...missing, ...validateAnswers(questions, currentAnswers) }
    setErrors(typedErrors)
    if (Object.keys(typedErrors).length || !subjectId || !pairId) return
    setSaving(true)
    try {
      await partnerPairApi.submitAnswers(pairId, {
        subjectUserId: subjectId,
        answers: questions.map((question) => ({
          questionId: question.questionId,
          value: currentAnswers[question.questionId],
        })),
      })
      setScore(await partnerPairApi.score(pairId))
    } catch (requestError) {
      setError(
        requestError instanceof ApiError
          ? requestError.message
          : 'No pudimos guardar las respuestas.',
      )
    } finally {
      setSaving(false)
    }
  }
  if (loading) return <LoadingState label="Preparando la dinámica..." />
  if (error || !pair)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="Dinámica no disponible" tone="error">
          {error || 'No encontramos esta pareja.'}
        </Alert>
      </div>
    )
  if (pair.status !== 'ACTIVE' || !otherId)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="Esperando a tu pareja">
          Cuando la otra persona se una, podrán comenzar la dinámica.
        </Alert>
        <Link
          className="mt-4 inline-block text-sm text-rose-dark hover:underline"
          to="/app/partner-pairs"
        >
          Volver a parejas
        </Link>
      </div>
    )
  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <div>
        <Link
          className="text-sm font-medium text-rose-dark hover:underline"
          to="/app/partner-pairs"
        >
          ← Volver a parejas
        </Link>
        <h1 className="mt-3 font-display text-4xl font-semibold text-ink">
          ¿Qué tanto se conocen?
        </h1>
        <p className="mt-3 text-muted">
          Responde las preguntas sobre ti y luego intenta adivinar las respuestas de tu pareja.
        </p>
      </div>
      <Card className="grid gap-3 p-4 sm:grid-cols-2">
        <button
          className={`rounded-xl p-3 text-left text-sm font-semibold ${subjectId === user?.id ? 'bg-blush text-rose-dark' : 'bg-cream text-muted'}`}
          onClick={() => setSubjectId(user?.id || '')}
          type="button"
        >
          Responder sobre mí
        </button>
        <button
          className={`rounded-xl p-3 text-left text-sm font-semibold ${subjectId === otherId ? 'bg-blush text-rose-dark' : 'bg-cream text-muted'}`}
          onClick={() => setSubjectId(otherId)}
          type="button"
        >
          Responder sobre mi pareja
        </button>
      </Card>
      {error && (
        <Alert title="No pudimos guardar" tone="error">
          {error}
        </Alert>
      )}
      <QuestionnaireProgress answered={answered} total={questions.length} />
      {questions.length === 0 ? (
        <Alert title="No hay preguntas disponibles">
          Esta dinámica todavía no tiene preguntas.
        </Alert>
      ) : (
        <div className="grid gap-4">
          {questions.map((question) => (
            <QuestionCard
              error={errors[question.questionId]}
              key={question.questionId}
              onChange={(value) => updateAnswer(question.questionId, value)}
              question={question}
              value={currentAnswers[question.questionId]}
            />
          ))}
          <Button loading={saving} onClick={() => void saveAnswers()}>
            Guardar respuestas
          </Button>
        </div>
      )}
      {score && <PartnerScoreCard score={score} />}
    </div>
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
