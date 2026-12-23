import type { InputHTMLAttributes } from 'react'

export interface CheckboxProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string
  description?: string
}

export function Checkbox({ description, id, label, ...props }: CheckboxProps) {
  return (
    <label
      className="flex min-h-11 cursor-pointer items-start gap-3 rounded-xl p-1 text-sm text-ink"
      htmlFor={id}
    >
      <input
        {...props}
        className="mt-0.5 size-5 shrink-0 accent-rose-dark focus-visible:outline-rose-dark"
        id={id}
        type="checkbox"
      />
      <span>
        <span className="font-medium">{label}</span>
        {description && <span className="mt-1 block text-muted">{description}</span>}
      </span>
    </label>
  )
}
