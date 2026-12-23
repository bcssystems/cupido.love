import { Bell, Heart, Home, Link2, ShieldCheck, UserRound, UsersRound } from 'lucide-react'
import { NavLink } from 'react-router-dom'
import { useAuth } from '@/features/auth/useAuth'

const items = [
  { label: 'Inicio', to: '/app', icon: Home },
  { label: 'Mi perfil', to: '/app/profile', icon: UserRound },
  { label: 'Mis twins', to: '/app/twins', icon: Heart },
  { label: 'Invitaciones', to: '/app/invitations', icon: Link2 },
  { label: 'Notificaciones', to: '/app/notifications', icon: Bell },
  { label: 'Parejas', to: '/app/partner-pairs', icon: UsersRound },
]

export function DesktopSidebar() {
  const { user } = useAuth()
  const navigation =
    user?.role === 'ADMIN'
      ? [...items, { label: 'Administración', to: '/admin', icon: ShieldCheck }]
      : items
  return (
    <aside className="sticky top-6 hidden h-fit w-64 shrink-0 self-start rounded-3xl border border-white/80 bg-white/70 p-3 shadow-soft lg:block">
      <nav aria-label="Navegación de usuario" className="grid gap-1">
        {navigation.map(({ icon: Icon, label, to }) => (
          <NavLink
            className={({ isActive }) =>
              `flex min-h-11 items-center gap-3 rounded-xl px-3 text-sm font-medium ${isActive ? 'bg-blush text-rose-dark' : 'text-muted hover:bg-blush/60'}`
            }
            end={to === '/app'}
            key={to}
            to={to}
          >
            <Icon aria-hidden="true" size={18} />
            {label}
          </NavLink>
        ))}
      </nav>
    </aside>
  )
}
