import { useState } from 'react'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Input } from '@/components/ui/Input'
import { Select } from '@/components/ui/Select'
import { Textarea } from '@/components/ui/Textarea'
import type { QuestionResponse, QuestionType } from '@/features/questionnaire/questionnaire.types'
import type {
  QuestionCategory,
  QuestionPayload,
  QuestionOptionPayload,
} from '@/features/admin/admin.types'

const types: { label: string; value: QuestionType }[] = [
  { label: 'Opción única', value: 'SINGLE_CHOICE' },
  { label: 'Opción múltiple', value: 'MULTIPLE_CHOICE' },
  { label: 'Escala', value: 'SCALE' },
  { label: 'Texto corto', value: 'SHORT_TEXT' },
  { label: 'Lugar', value: 'PLACE' },
]
const categories: { label: string; value: QuestionCategory }[] = [
  { label: 'Valores', value: 'VALUES' },
  { label: 'Preferencias de pareja', value: 'DATING_PREFERENCES' },
  { label: 'Expectativas románticas', value: 'ROMANTIC_EXPECTATIONS' },
  { label: 'Intereses', value: 'INTERESTS' },
  { label: 'Estilo de vida', value: 'LIFESTYLE' },
  { label: 'Personalidad', value: 'PERSONALITY' },
]
export function QuestionForm({
  initial,
  loading,
  onSubmit,
}: {
  initial?: QuestionResponse
  loading?: boolean
  onSubmit: (payload: QuestionPayload) => Promise<void>
}) {
  const [code, setCode] = useState(initial?.code || '')
  const [prompt, setPrompt] = useState(initial?.prompt || '')
  const [type, setType] = useState<QuestionType>(initial?.type || 'SINGLE_CHOICE')
  const [category, setCategory] = useState<QuestionCategory>(
    (initial?.category as QuestionCategory) || 'PERSONALITY',
  )
  const [options, setOptions] = useState<QuestionOptionPayload[]>(
    initial?.options.map((option, index) => ({
      key: option.key,
      label: option.label,
      sortOrder: index + 1,
    })) || [
      { key: '', label: '', sortOrder: 1 },
      { key: '', label: '', sortOrder: 2 },
    ],
  )
  const [errors, setErrors] = useState<Record<string, string>>({})
  const choice = type === 'SINGLE_CHOICE' || type === 'MULTIPLE_CHOICE'
  function updateOption(index: number, field: 'key' | 'label', value: string) {
    setOptions((current) =>
      current.map((option, itemIndex) =>
        itemIndex === index ? { ...option, [field]: value } : option,
      ),
    )
  }
  function submit(event: React.FormEvent) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!code.trim() || !/^[a-z0-9_]+$/.test(code))
      next.code = 'Usa letras minúsculas, números o guion bajo (_).'
    if (!prompt.trim()) next.prompt = 'El texto de la pregunta es obligatorio.'
    if (
      choice &&
      (options.length < 2 || options.some((option) => !option.key.trim() || !option.label.trim()))
    )
      next.options = 'Completa al menos dos opciones.'
    if (choice && new Set(options.map((option) => option.key.trim())).size !== options.length)
      next.options = 'Las keys de las opciones deben ser únicas.'
    setErrors(next)
    if (Object.keys(next).length) return
    void onSubmit({
      code: code.trim(),
      prompt: prompt.trim(),
      type,
      category,
      options: choice
        ? options.map((option, index) => ({
            key: option.key.trim(),
            label: option.label.trim(),
            sortOrder: index + 1,
          }))
        : [],
    })
  }
  return (
    <Card className="p-6 sm:p-8">
      <form className="grid gap-5" onSubmit={submit}>
        <Input
          disabled={Boolean(initial)}
          error={errors.code}
          hint={
            initial
              ? 'El código no puede modificarse.'
              : 'Solo letras minúsculas, números y guion bajo (_).'
          }
          id="question-code"
          label="Código"
          maxLength={100}
          onChange={(event) => setCode(event.target.value)}
          value={code}
        />
        <Textarea
          error={errors.prompt}
          id="question-prompt"
          label="Pregunta"
          maxLength={500}
          onChange={(event) => setPrompt(event.target.value)}
          value={prompt}
        />
        <div className="grid gap-5 sm:grid-cols-2">
          <Select
            id="question-type"
            label="Tipo"
            onChange={(event) => setType(event.target.value as QuestionType)}
            options={types}
            value={type}
          />
          <Select
            id="question-category"
            label="Categoría"
            onChange={(event) => setCategory(event.target.value as QuestionCategory)}
            options={categories}
            value={category}
          />
        </div>
        {choice && (
          <div className="grid gap-3 rounded-2xl bg-cream p-4">
            <div className="flex items-center justify-between">
              <h2 className="font-semibold text-ink">Opciones</h2>
              <button
                className="text-sm font-semibold text-rose-dark hover:underline"
                onClick={() =>
                  setOptions((current) => [
                    ...current,
                    { key: '', label: '', sortOrder: current.length + 1 },
                  ])
                }
                type="button"
              >
                + Añadir opción
              </button>
            </div>
            {errors.options && <p className="text-sm text-error">{errors.options}</p>}
            {options.map((option, index) => (
              <div className="grid gap-3 sm:grid-cols-[1fr_1fr_auto]" key={index}>
                <Input
                  aria-label={`Key de opción ${index + 1}`}
                  id={`option-key-${index}`}
                  label={index === 0 ? 'Key' : undefined}
                  onChange={(event) => updateOption(index, 'key', event.target.value)}
                  value={option.key}
                />
                <Input
                  aria-label={`Texto de opción ${index + 1}`}
                  id={`option-label-${index}`}
                  label={index === 0 ? 'Texto' : undefined}
                  onChange={(event) => updateOption(index, 'label', event.target.value)}
                  value={option.label}
                />
                {options.length > 2 && (
                  <button
                    className="self-end pb-3 text-sm text-error hover:underline"
                    onClick={() =>
                      setOptions((current) => current.filter((_, itemIndex) => itemIndex !== index))
                    }
                    type="button"
                  >
                    Quitar
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
        {!choice && (
          <p className="rounded-2xl bg-lavender p-4 text-sm leading-6 text-muted">
            Este tipo de pregunta no necesita opciones. El usuario responderá directamente.
          </p>
        )}
        <Button loading={loading} type="submit">
          {initial ? 'Guardar cambios' : 'Crear pregunta'}
        </Button>
      </form>
    </Card>
  )
}
