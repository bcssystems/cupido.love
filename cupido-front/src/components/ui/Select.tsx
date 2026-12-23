import type { SelectHTMLAttributes } from 'react'
import { FieldMessage } from './FieldMessage'

export interface SelectOption {
  label: string
  value: string
}

export interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label?: string
  error?: string
  hint?: string
  options: SelectOption[]
}

export function Select({ className = '', error, hint, id, label, options, ...props }: SelectProps) {
  const messageId = `${id ?? 'select'}-message`
  return (
    <label className="grid gap-2 text-sm font-medium text-ink" htmlFor={id}>
      {label && <span>{label}</span>}
      <select
        {...props}
        aria-describedby={error || hint ? messageId : undefined}
        aria-invalid={Boolean(error)}
        className={`min-h-11 w-full rounded-xl border bg-white px-3.5 text-base font-normal text-ink outline-none transition focus:border-rose-dark focus:ring-4 focus:ring-blush ${error ? 'border-error' : 'border-ink/15'} ${className}`}
        id={id}
      >
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
      <FieldMessage id={messageId} tone={error ? 'error' : 'hint'}>
        {error || hint}
      </FieldMessage>
    </label>
  )
}
