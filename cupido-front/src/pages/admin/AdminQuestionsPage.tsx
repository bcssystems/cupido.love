import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Card } from '@/components/ui/Card'
import { RetryAlert } from '@/components/feedback/RetryAlert'
import { adminApi } from '@/features/admin/admin.api'
import type { QuestionResponse } from '@/features/questionnaire/questionnaire.types'

export function AdminQuestionsPage() {
  const [questions, setQuestions] = useState<QuestionResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const load = useCallback(() => {
    setLoading(true)
    setError('')
    adminApi
      .listQuestions()
      .then(setQuestions)
      .catch(() => setError('No pudimos cargar las preguntas.'))
      .finally(() => setLoading(false))
  }, [])
  useEffect(() => {
    queueMicrotask(() => void load())
  }, [load])
  if (loading) return <LoadingState label="Cargando preguntas..." />
  return (
    <div className="grid gap-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="font-display text-4xl font-semibold">Preguntas</h1>
          <p className="mt-3 text-muted">Biblioteca de preguntas activas y editables.</p>
        </div>
        <Link
          className="rounded-xl bg-rose-dark px-4 py-3 text-sm font-semibold text-white"
          to="/admin/questions/new"
        >
          Nueva pregunta
        </Link>
      </div>
      {error && <RetryAlert message={error} onRetry={() => void load()} />}
      {questions.length === 0 ? (
        <Alert title="No hay preguntas">Crea la primera pregunta para usarla en una campaña.</Alert>
      ) : (
        <div className="grid gap-3">
          {questions.map((question) => (
            <Card
              className="grid gap-3 p-5 sm:grid-cols-[1fr_auto] sm:items-center"
              key={question.questionId}
            >
              <div>
                <div className="flex flex-wrap gap-2 text-xs font-semibold text-rose-dark">
                  <span>{question.code}</span>
                  <span>{question.type}</span>
                  <span>{question.category}</span>
                </div>
                <p className="mt-2 text-sm leading-6 text-ink">{question.prompt}</p>
              </div>
              <Link
                className="rounded-xl bg-blush px-4 py-3 text-center text-sm font-semibold text-rose-dark"
                to={`/admin/questions/${question.questionId}/edit`}
              >
                Editar
              </Link>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}
