import { ArrowRight } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/Button'
import { NotificationIcon } from './NotificationIcon'
import type { NotificationResponse } from '@/features/notifications/notification.types'

export function NotificationItem({
  notification,
  onRead,
}: {
  notification: NotificationResponse
  onRead: (id: string) => void
}) {
  const destination = notification.type === 'CAMPAIGN_CHANGED' ? '/app/campaign' : '/app/twins'
  return (
    <article
      className={`grid gap-3 rounded-2xl border p-4 sm:grid-cols-[auto_1fr_auto] sm:items-start ${notification.readAt ? 'border-ink/10 bg-white/60' : 'border-rose/50 bg-blush/40'}`}
    >
      <NotificationIcon type={notification.type} />
      <div className="min-w-0">
        <div className="flex items-start gap-2">
          <h2 className="font-semibold text-ink">{notification.title}</h2>
          {!notification.readAt && (
            <span
              aria-label="No leída"
              className="mt-1 size-2 shrink-0 rounded-full bg-rose-dark"
            />
          )}
        </div>
        <p className="mt-1 text-sm leading-6 text-muted">{notification.body}</p>
        <time
          className="mt-2 block text-xs text-muted"
          dateTime={notification.createdAt}
          title={formatFullDate(notification.createdAt)}
        >
          {formatRelativeDate(notification.createdAt)}
        </time>
      </div>
      <div className="flex items-center gap-2 sm:justify-end">
        <Link
          className="inline-flex min-h-10 items-center gap-1 rounded-xl px-3 text-sm font-semibold text-rose-dark hover:bg-blush"
          onClick={() => {
            if (!notification.readAt) onRead(notification.notificationId)
          }}
          to={destination}
        >
          Ver más <ArrowRight aria-hidden="true" size={15} />
        </Link>
        {!notification.readAt && (
          <Button onClick={() => onRead(notification.notificationId)} size="sm" variant="ghost">
            Marcar leída
          </Button>
        )}
      </div>
    </article>
  )
}

function formatRelativeDate(value: string) {
  const date = new Date(value)
  const diff = Date.now() - date.getTime()
  if (diff < 60_000) return 'Hace unos segundos'
  if (diff < 3_600_000) return `Hace ${Math.floor(diff / 60_000)} min`
  if (diff < 86_400_000) return `Hace ${Math.floor(diff / 3_600_000)} h`
  return new Intl.DateTimeFormat('es', { day: 'numeric', month: 'short' }).format(date)
}
function formatFullDate(value: string) {
  return new Intl.DateTimeFormat('es', { dateStyle: 'full', timeStyle: 'short' }).format(
    new Date(value),
  )
}
