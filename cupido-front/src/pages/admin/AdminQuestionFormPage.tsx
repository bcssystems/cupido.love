import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Alert } from '@/components/feedback/Alert'
import { QuestionForm } from '@/components/admin/QuestionForm'
import { Input } from '@/components/ui/Input'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { adminApi } from '@/features/admin/admin.api'
import type { QuestionPayload } from '@/features/admin/admin.types'
import { ApiError } from '@/lib/errors'

export function AdminQuestionFormPage() {
  const { campaignId } = useParams<{ campaignId?: string }>()
  const navigate = useNavigate()
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [questionId, setQuestionId] = useState('')
  const [order, setOrder] = useState('1')
  const [required, setRequired] = useState(true)
  async function submit(payload: QuestionPayload) {
    setSaving(true)
    setError('')
    setSuccess('')
    try {
      const question = await adminApi.createQuestion(payload)
      setQuestionId(question.questionId)
      if (campaignId) {
        await adminApi.assignQuestion(campaignId, question.questionId, {
          displayOrder: Number(order),
          required,
        })
        setSuccess('Pregunta creada y asignada a la campaña.')
      } else setSuccess(`Pregunta creada. ID: ${question.questionId}`)
    } catch (requestError) {
      setError(
        requestError instanceof ApiError && requestError.status === 409
          ? 'La pregunta o asignación ya existe.'
          : requestError instanceof ApiError
            ? requestError.message
            : 'No pudimos crear la pregunta.',
      )
    } finally {
      setSaving(false)
    }
  }
  return (
    <div className="mx-auto grid max-w-3xl gap-5">
      <Link
        className="text-sm font-medium text-rose-dark hover:underline"
        to={campaignId ? `/admin/campaigns/${campaignId}` : '/admin'}
      >
        ← Volver
      </Link>
      <div>
        <h1 className="font-display text-4xl font-semibold">Nueva pregunta</h1>
        <p className="mt-3 text-muted">
          Crea una pregunta reutilizable con opciones claras y estables.
        </p>
      </div>
      {error && (
        <Alert title="No pudimos completar la acción" tone="error">
          {error}
        </Alert>
      )}
      {success && (
        <Alert title="Listo" tone="success">
          {success}
        </Alert>
      )}
      {campaignId && (
        <Card className="grid gap-4 p-5">
          <h2 className="font-semibold">Asignación a campaña</h2>
          <div className="grid gap-4 sm:grid-cols-2">
            <Input
              id="display-order"
              label="Orden de presentación"
              min="1"
              onChange={(event) => setOrder(event.target.value)}
              type="number"
              value={order}
            />
            <label className="flex min-h-11 items-center gap-3 self-end rounded-xl bg-cream px-3 text-sm font-medium">
              <input
                checked={required}
                onChange={(event) => setRequired(event.target.checked)}
                type="checkbox"
              />{' '}
              Obligatoria
            </label>
          </div>
        </Card>
      )}
      <QuestionForm loading={saving} onSubmit={submit} />
      {questionId && !campaignId && (
        <Button onClick={() => navigate('/admin')} variant="secondary">
          Volver al panel
        </Button>
      )}
    </div>
  )
}
