import type { InputHTMLAttributes } from 'react'
import { FieldMessage } from './FieldMessage'

export interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string
  error?: string
  hint?: string
}

export function Input({ className = '', error, hint, id, label, ...props }: InputProps) {
  const messageId = `${id ?? 'input'}-message`
  return (
    <label className="grid gap-2 text-sm font-medium text-ink" htmlFor={id}>
      {label && <span>{label}</span>}
      <input
        {...props}
        aria-describedby={error || hint ? messageId : undefined}
        aria-invalid={Boolean(error)}
        className={`min-h-11 w-full rounded-xl border bg-white px-3.5 text-base font-normal text-ink outline-none transition placeholder:text-muted/70 focus:border-rose-dark focus:ring-4 focus:ring-blush ${error ? 'border-error' : 'border-ink/15'} ${className}`}
        id={id}
      />
      <FieldMessage id={messageId} tone={error ? 'error' : 'hint'}>
        {error || hint}
      </FieldMessage>
    </label>
  )
}
