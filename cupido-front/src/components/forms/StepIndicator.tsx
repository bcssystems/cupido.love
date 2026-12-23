interface StepIndicatorProps {
  current: number
  total: number
  labels: string[]
}

export function StepIndicator({ current, labels, total }: StepIndicatorProps) {
  return (
    <div aria-label={`Paso ${current} de ${total}`} className="grid gap-3">
      <div className="flex items-center justify-between text-sm">
        <span className="font-semibold text-rose-dark">
          Paso {current} de {total}
        </span>
        <span className="text-muted">{labels[current - 1]}</span>
      </div>
      <div aria-hidden="true" className="h-2 overflow-hidden rounded-full bg-blush">
        <div
          className="h-full rounded-full bg-rose-dark transition-all"
          style={{ width: `${(current / total) * 100}%` }}
        />
      </div>
    </div>
  )
}
