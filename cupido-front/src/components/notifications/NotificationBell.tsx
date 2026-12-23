import { Bell } from 'lucide-react'
import { Link } from 'react-router-dom'
import { useNotifications } from '@/features/notifications/useNotifications'

export function NotificationBell() {
  const { unreadCount } = useNotifications()
  return (
    <Link
      aria-label={`Notificaciones${unreadCount ? `, ${unreadCount} sin leer` : ''}`}
      className="relative grid size-11 place-items-center rounded-xl text-muted hover:bg-blush hover:text-rose-dark"
      to="/app/notifications"
    >
      <Bell aria-hidden="true" size={20} />
      {unreadCount > 0 && (
        <span
          aria-live="polite"
          className="absolute right-1 top-1 grid min-w-4 translate-x-1/4 -translate-y-1/4 place-items-center rounded-full bg-rose-dark px-1 text-[10px] font-bold text-white"
        >
          {unreadCount > 99 ? '99+' : unreadCount}
        </span>
      )}
    </Link>
  )
}
