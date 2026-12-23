import { ClipboardList, FolderKanban, LayoutDashboard, PlusCircle } from 'lucide-react'
import type { PropsWithChildren } from 'react'
import { NavLink } from 'react-router-dom'
import logo from '@/assets/images/logocupido.png'
import { MadeWithFooter } from '@/components/layout/MadeWithFooter'

const links = [
  { to: '/admin', label: 'Resumen', icon: LayoutDashboard, end: true },
  { to: '/admin/campaigns', label: 'Campañas', icon: FolderKanban },
  { to: '/admin/questions', label: 'Preguntas', icon: ClipboardList },
  { to: '/admin/campaigns/new', label: 'Nueva campaña', icon: PlusCircle },
  { to: '/admin/questions/new', label: 'Nueva pregunta', icon: PlusCircle },
]

export function AdminLayout({ children }: PropsWithChildren) {
  return (
    <div className="flex min-h-screen flex-col bg-cream text-ink">
      <header className="border-b border-blush/80 bg-cream/90">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 sm:px-8">
          <div className="flex items-center gap-3">
            <img alt="Cupido" className="h-11 w-auto object-contain" src={logo} />
            <div>
              <p className="font-display text-2xl font-semibold">Cupido</p>
              <p className="text-xs text-muted">Panel administrativo</p>
            </div>
          </div>
          <NavLink className="text-sm font-medium text-rose-dark hover:underline" to="/app">
            Volver a mi espacio
          </NavLink>
        </div>
      </header>
      <div className="mx-auto flex w-full max-w-7xl flex-1 gap-6 px-5 py-6 sm:px-8 lg:py-8">
        <aside className="sticky top-6 hidden h-fit w-64 shrink-0 self-start rounded-3xl border border-white/80 bg-white/70 p-3 shadow-soft md:block">
          <nav aria-label="Navegación administrativa" className="grid gap-1">
            {links.map(({ end, icon: Icon, label, to }) => (
              <NavLink
                end={end}
                className={({ isActive }) =>
                  `flex min-h-11 items-center gap-3 rounded-xl px-3 text-sm font-medium ${isActive ? 'bg-blush text-rose-dark' : 'text-muted hover:bg-blush/60'}`
                }
                key={to}
                to={to}
              >
                <Icon size={18} />
                {label}
              </NavLink>
            ))}
          </nav>
        </aside>
        <main className="min-w-0 flex-1">{children}</main>
      </div>
      <MadeWithFooter />
    </div>
  )
}
