import { useId } from 'react'
import type { QuestionResponse } from '@/features/questionnaire/questionnaire.types'

interface QuestionCardProps {
  question: QuestionResponse
  value: unknown
  error?: string
  onChange: (value: unknown) => void
}

export function QuestionCard({ error, onChange, question, value }: QuestionCardProps) {
  const inputId = useId()
  return (
    <fieldset className="grid gap-4 rounded-3xl border border-white/80 bg-white/80 p-5 shadow-soft sm:p-6">
      <legend className="sr-only">{question.prompt}</legend>
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.15em] text-rose-dark">
          {question.category}
        </p>
        <h2 className="mt-2 text-lg font-semibold leading-7 text-ink">
          {question.prompt}
          {question.required && (
            <span aria-label="obligatoria" className="ml-1 text-error">
              *
            </span>
          )}
        </h2>
      </div>
      <AnswerControl inputId={inputId} onChange={onChange} question={question} value={value} />
      {error && (
        <p className="text-sm text-error" role="alert">
          {error}
        </p>
      )}
    </fieldset>
  )
}

function AnswerControl({
  inputId,
  onChange,
  question,
  value,
}: Omit<QuestionCardProps, 'error'> & { inputId: string }) {
  if (question.type === 'SINGLE_CHOICE')
    return (
      <div className="grid gap-2">
        {question.options.map((option) => (
          <label
            className="flex min-h-12 cursor-pointer items-center gap-3 rounded-xl border border-ink/10 bg-cream p-3 text-sm hover:border-rose"
            key={option.key}
          >
            <input
              checked={value === option.key}
              className="size-4 accent-rose-dark"
              name={inputId}
              onChange={() => onChange(option.key)}
              type="radio"
            />
            {option.label}
          </label>
        ))}
      </div>
    )
  if (question.type === 'MULTIPLE_CHOICE') {
    const selected = Array.isArray(value) ? (value as string[]) : []
    return (
      <div className="grid gap-2">
        {question.options.map((option) => (
          <label
            className="flex min-h-12 cursor-pointer items-center gap-3 rounded-xl border border-ink/10 bg-cream p-3 text-sm hover:border-rose"
            key={option.key}
          >
            <input
              checked={selected.includes(option.key)}
              className="size-4 accent-rose-dark"
              onChange={() =>
                onChange(
                  selected.includes(option.key)
                    ? selected.filter((item) => item !== option.key)
                    : [...selected, option.key],
                )
              }
              type="checkbox"
            />
            {option.label}
          </label>
        ))}
      </div>
    )
  }
  if (question.type === 'SCALE')
    return (
      <div className="grid grid-cols-5 gap-2" role="radiogroup" aria-label={question.prompt}>
        {[1, 2, 3, 4, 5].map((number) => (
          <button
            aria-checked={value === number}
            className={`min-h-12 rounded-xl border text-sm font-semibold ${value === number ? 'border-rose-dark bg-blush text-rose-dark' : 'border-ink/10 bg-cream text-muted'}`}
            key={number}
            onClick={() => onChange(number)}
            role="radio"
            type="button"
          >
            {number}
          </button>
        ))}
      </div>
    )
  if (question.type === 'PLACE') {
    const placeId =
      typeof value === 'object' &&
      value !== null &&
      'placeId' in value &&
      typeof value.placeId === 'string'
        ? value.placeId
        : ''
    return (
      <input
        aria-label={question.prompt}
        className="min-h-11 w-full rounded-xl border border-ink/15 bg-cream px-3.5 outline-none focus:border-rose-dark focus:ring-4 focus:ring-blush"
        onChange={(event) => onChange({ placeId: event.target.value })}
        placeholder="Escribe el placeId proporcionado por Google Places"
        value={placeId}
      />
    )
  }
  return (
    <div>
      <textarea
        aria-label={question.prompt}
        className="min-h-32 w-full resize-y rounded-xl border border-ink/15 bg-cream px-3.5 py-3 outline-none focus:border-rose-dark focus:ring-4 focus:ring-blush"
        maxLength={500}
        onChange={(event) => onChange(event.target.value)}
        placeholder="Escribe tu respuesta"
        value={typeof value === 'string' ? value : ''}
      />
      <p className="mt-1 text-right text-xs text-muted">
        {typeof value === 'string' ? value.length : 0}/500
      </p>
    </div>
  )
}
