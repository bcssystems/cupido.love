import { Bell, Heart, Home, UserRound } from 'lucide-react'
import { NavLink } from 'react-router-dom'
import { useNotifications } from '@/features/notifications/useNotifications'

const items = [
  { label: 'Inicio', to: '/app', icon: Home },
  { label: 'Twins', to: '/app/twins', icon: Heart },
  { label: 'Avisos', to: '/app/notifications', icon: Bell },
  { label: 'Perfil', to: '/app/profile', icon: UserRound },
]

export function MobileBottomNav() {
  const { unreadCount } = useNotifications()
  return (
    <nav
      aria-label="Navegación principal"
      className="fixed inset-x-0 bottom-0 z-30 border-t border-blush bg-cream/95 px-2 pb-[max(0.5rem,env(safe-area-inset-bottom))] pt-2 shadow-soft backdrop-blur lg:hidden"
    >
      <div className="mx-auto grid max-w-md grid-cols-4 gap-1">
        {items.map(({ icon: Icon, label, to }) => (
          <NavLink
            className={({ isActive }) =>
              `flex min-h-11 flex-col items-center justify-center gap-1 rounded-xl text-xs font-medium ${isActive ? 'bg-blush text-rose-dark' : 'text-muted'}`
            }
            end={to === '/app'}
            key={to}
            to={to}
          >
            <span className="relative">
              <Icon aria-hidden="true" size={18} />
              {to === '/app/notifications' && unreadCount > 0 && (
                <span
                  aria-label={`${unreadCount} sin leer`}
                  className="absolute -right-2 -top-2 grid min-w-3.5 place-items-center rounded-full bg-rose-dark px-1 text-[9px] font-bold text-white"
                >
                  {unreadCount > 99 ? '99+' : unreadCount}
                </span>
              )}
            </span>
            {label}
          </NavLink>
        ))}
      </div>
    </nav>
  )
}
