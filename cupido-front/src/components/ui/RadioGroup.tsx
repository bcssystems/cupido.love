import type { InputHTMLAttributes } from 'react'

export interface RadioOption {
  label: string
  value: string
  description?: string
}

export interface RadioGroupProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> {
  label: string
  options: RadioOption[]
}

export function RadioGroup({ label, name, options, ...props }: RadioGroupProps) {
  return (
    <fieldset className="grid gap-2">
      <legend className="text-sm font-medium text-ink">{label}</legend>
      <div className="grid gap-2 sm:grid-cols-2">
        {options.map((option) => (
          <label
            className="flex cursor-pointer items-start gap-3 rounded-xl border border-ink/10 bg-white p-3 text-sm hover:border-rose"
            key={option.value}
          >
            <input
              {...props}
              className="mt-0.5 size-4 accent-rose-dark"
              name={name}
              type="radio"
              value={option.value}
            />
            <span>
              <span className="font-medium text-ink">{option.label}</span>
              {option.description && (
                <span className="mt-1 block text-muted">{option.description}</span>
              )}
            </span>
          </label>
        ))}
      </div>
    </fieldset>
  )
}
