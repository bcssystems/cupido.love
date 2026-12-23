import { LoaderCircle } from 'lucide-react'

export function LoadingState({ label = 'Cargando...' }: { label?: string }) {
  return (
    <div
      aria-label={label}
      aria-live="polite"
      className="flex min-h-32 items-center justify-center gap-3 text-sm text-muted"
      role="status"
    >
      <LoaderCircle aria-hidden="true" className="animate-spin text-rose-dark" size={20} />
      {label}
    </div>
  )
}

export function Skeleton({ className = '' }: { className?: string }) {
  return <div aria-hidden="true" className={`animate-pulse rounded-xl bg-ink/10 ${className}`} />
}
