import { CalendarDays, Heart, Star } from 'lucide-react'
import type { NotificationType } from '@/features/notifications/notification.types'

export function NotificationIcon({ type }: { type: NotificationType }) {
  const Icon = type === 'TWIN_RELEASED' ? Heart : type === 'MATCH_RATED' ? Star : CalendarDays
  return (
    <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-blush text-rose-dark">
      <Icon
        aria-hidden="true"
        className={type === 'TWIN_RELEASED' ? 'fill-current' : ''}
        size={19}
      />
    </span>
  )
}
