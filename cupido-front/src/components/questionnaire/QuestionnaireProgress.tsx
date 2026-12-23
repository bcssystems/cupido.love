export function QuestionnaireProgress({ answered, total }: { answered: number; total: number }) {
  const percentage = total ? Math.round((answered / total) * 100) : 0
  return (
    <div className="grid gap-2">
      <div className="flex justify-between text-sm">
        <span className="font-semibold text-ink">Tu progreso</span>
        <span className="text-muted">
          {answered} de {total}
        </span>
      </div>
      <div
        aria-label={`${percentage}% completado`}
        className="h-2 rounded-full bg-blush"
        role="progressbar"
        aria-valuemax={100}
        aria-valuemin={0}
        aria-valuenow={percentage}
      >
        <div
          className="h-full rounded-full bg-rose-dark transition-all"
          style={{ width: `${percentage}%` }}
        />
      </div>
    </div>
  )
}
