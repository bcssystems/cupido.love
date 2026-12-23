import { Heart } from 'lucide-react'
import type { ReactNode } from 'react'

export interface EmptyStateProps {
  title: string
  description?: string
  action?: ReactNode
}

export function EmptyState({ action, description, title }: EmptyStateProps) {
  return (
    <div className="flex min-h-48 flex-col items-center justify-center rounded-3xl border border-dashed border-rose/60 bg-blush/30 p-6 text-center">
      <span className="mb-3 grid size-12 place-items-center rounded-2xl bg-blush text-rose-dark">
        <Heart aria-hidden="true" className="fill-current" size={22} />
      </span>
      <h2 className="font-display text-xl font-semibold text-ink">{title}</h2>
      {description && <p className="mt-2 max-w-sm text-sm leading-6 text-muted">{description}</p>}
      {action && <div className="mt-4">{action}</div>}
    </div>
  )
}
