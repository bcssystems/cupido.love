import { RotateCcw } from 'lucide-react'
import { Alert } from '@/components/feedback/Alert'
import { EmptyState } from '@/components/feedback/EmptyState'
import { LoadingState } from '@/components/feedback/LoadingState'
import { Button } from '@/components/ui/Button'
import { NotificationItem } from '@/components/notifications/NotificationItem'
import { useNotifications } from '@/features/notifications/useNotifications'

export function NotificationsPage() {
  const { error, loading, markRead, notifications, refresh, unreadCount } = useNotifications()
  if (loading && notifications.length === 0)
    return <LoadingState label="Cargando tus notificaciones..." />
  return (
    <div className="mx-auto grid max-w-4xl gap-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <p className="text-sm font-medium text-rose-dark">Mantente al tanto</p>
          <h1 className="mt-1 font-display text-4xl font-semibold text-ink">Notificaciones</h1>
          <p className="mt-3 text-muted">
            Aquí encontrarás avisos sobre tus twins, valoraciones y campañas.
          </p>
        </div>
        <Button onClick={() => void refresh()} variant="ghost">
          <RotateCcw size={17} />
          Actualizar
        </Button>
      </div>
      {error && (
        <Alert title="No pudimos cargar tus notificaciones" tone="error">
          {error}
        </Alert>
      )}
      {notifications.length === 0 ? (
        <EmptyState
          description="Aquí aparecerán los avisos importantes de Cupido."
          title="No tienes notificaciones todavía"
        />
      ) : (
        <div className="grid gap-3">
          <p className="text-sm font-semibold text-ink">
            {unreadCount ? `${unreadCount} sin leer` : 'Todas leídas'}
          </p>
          {notifications.map((notification) => (
            <NotificationItem
              key={notification.notificationId}
              notification={notification}
              onRead={(id) => void markRead(id)}
            />
          ))}
        </div>
      )}
    </div>
  )
}
