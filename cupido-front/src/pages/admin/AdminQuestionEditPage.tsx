import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { LoadingState } from '@/components/feedback/LoadingState'
import { QuestionForm } from '@/components/admin/QuestionForm'
import { adminApi } from '@/features/admin/admin.api'
import type { QuestionPayload } from '@/features/admin/admin.types'
import type { QuestionResponse } from '@/features/questionnaire/questionnaire.types'
import { ApiError } from '@/lib/errors'

export function AdminQuestionEditPage() {
  const { questionId = '' } = useParams<{ questionId: string }>()
  const navigate = useNavigate()
  const [question, setQuestion] = useState<QuestionResponse>()
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  useEffect(() => {
    adminApi
      .listQuestions()
      .then((items) => {
        const found = items.find((item) => item.questionId === questionId)
        if (!found) setError('No encontramos esta pregunta.')
        else setQuestion(found)
      })
      .catch(() => setError('No pudimos cargar la pregunta.'))
      .finally(() => setLoading(false))
  }, [questionId])
  async function submit(payload: QuestionPayload) {
    setSaving(true)
    setError('')
    try {
      await adminApi.updateQuestion(questionId, {
        prompt: payload.prompt,
        type: payload.type,
        category: payload.category,
        options: payload.options,
      })
      navigate('/admin/questions')
    } catch (requestError) {
      setError(
        requestError instanceof ApiError
          ? requestError.message
          : 'No pudimos actualizar la pregunta.',
      )
    } finally {
      setSaving(false)
    }
  }
  if (loading) return <LoadingState label="Cargando pregunta..." />
  return (
    <div className="mx-auto grid max-w-3xl gap-5">
      <Link className="text-sm font-medium text-rose-dark hover:underline" to="/admin/questions">
        ← Volver a preguntas
      </Link>
      <h1 className="font-display text-4xl font-semibold">Editar pregunta</h1>
      {error && (
        <Alert title="No pudimos completar la acción" tone="error">
          {error}
        </Alert>
      )}
      {question && (
        <QuestionForm
          initial={question}
          key={question.questionId}
          loading={saving}
          onSubmit={submit}
        />
      )}
    </div>
  )
}
