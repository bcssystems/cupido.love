import { useState } from 'react'
import { Star } from 'lucide-react'
import { useToast } from '@/components/feedback/useToast'
import { twinApi } from '@/features/twins/twin.api'
import { ApiError } from '@/lib/errors'

export function TwinRating({ matchId }: { matchId: string }) {
  const [rating, setRating] = useState<number | null>(null)
  const [loading, setLoading] = useState(false)
  const { showToast } = useToast()
  async function rate(value: number) {
    setRating(value)
    setLoading(true)
    try {
      await twinApi.rate(matchId, { rating: value })
      showToast('Gracias por compartir tu opinión.', 'success')
    } catch (error) {
      setRating(null)
      showToast(
        error instanceof ApiError ? error.message : 'No pudimos guardar tu valoración.',
        'error',
      )
    } finally {
      setLoading(false)
    }
  }
  return (
    <div className="grid gap-2">
      <p className="text-sm font-medium text-ink">¿Cómo fue esta coincidencia para ti?</p>
      <div aria-label="Valorar twin del 1 al 5" className="flex gap-1" role="radiogroup">
        {[1, 2, 3, 4, 5].map((value) => (
          <button
            aria-checked={rating === value}
            aria-label={`${value} de 5 estrellas`}
            className="rounded-lg p-2 text-rose-dark hover:bg-blush disabled:opacity-50"
            disabled={loading}
            key={value}
            onClick={() => void rate(value)}
            role="radio"
            type="button"
          >
            <Star
              aria-hidden="true"
              className={rating !== null && value <= rating ? 'fill-rose-dark' : ''}
              size={22}
            />
          </button>
        ))}
      </div>
    </div>
  )
}
