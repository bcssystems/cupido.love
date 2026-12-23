import { Bell, Heart, Home, UserRound } from 'lucide-react'
import { NavLink } from 'react-router-dom'

const items = [
  { label: 'Inicio', to: '/app', icon: Home },
  { label: 'Twins', to: '/app/twins', icon: Heart },
  { label: 'Avisos', to: '/app/notifications', icon: Bell },
  { label: 'Perfil', to: '/app/profile', icon: UserRound },
]

export function MobileBottomNav() {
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
            key={to}
            to={to}
          >
            <Icon aria-hidden="true" size={18} />
            {label}
          </NavLink>
        ))}
      </div>
    </nav>
  )
}
