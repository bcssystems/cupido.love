import type { TextareaHTMLAttributes } from 'react'
import { FieldMessage } from './FieldMessage'

export interface TextareaProps extends TextareaHTMLAttributes<HTMLTextAreaElement> {
  label?: string
  error?: string
  hint?: string
}

export function Textarea({ className = '', error, hint, id, label, ...props }: TextareaProps) {
  const messageId = `${id ?? 'textarea'}-message`
  return (
    <label className="grid gap-2 text-sm font-medium text-ink" htmlFor={id}>
      {label && <span>{label}</span>}
      <textarea
        {...props}
        aria-describedby={error || hint ? messageId : undefined}
        aria-invalid={Boolean(error)}
        className={`min-h-28 w-full resize-y rounded-xl border bg-white px-3.5 py-3 text-base font-normal text-ink outline-none transition placeholder:text-muted/70 focus:border-rose-dark focus:ring-4 focus:ring-blush ${error ? 'border-error' : 'border-ink/15'} ${className}`}
        id={id}
      />
      <FieldMessage id={messageId} tone={error ? 'error' : 'hint'}>
        {error || hint}
      </FieldMessage>
    </label>
  )
}
