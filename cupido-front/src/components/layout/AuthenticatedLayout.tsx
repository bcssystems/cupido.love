import { Heart, LogOut } from 'lucide-react'
import type { PropsWithChildren } from 'react'
import { useNavigate } from 'react-router-dom'
import { DesktopSidebar } from './DesktopSidebar'
import { MobileBottomNav } from './MobileBottomNav'
import { NotificationBell } from '@/components/notifications/NotificationBell'
import { Button } from '@/components/ui/Button'
import { useAuth } from '@/features/auth/useAuth'

export function AuthenticatedLayout({ children }: PropsWithChildren) {
  const { logout } = useAuth()
  const navigate = useNavigate()
  async function handleLogout() {
    await logout()
    navigate('/login', { replace: true })
  }
  return (
    <div className="min-h-screen bg-cream text-ink">
      <header className="border-b border-blush/80 bg-cream/90 backdrop-blur">
        <div className="mx-auto flex w-full max-w-7xl items-center justify-between px-5 py-4 sm:px-8">
          <div className="flex items-center gap-2.5">
            <span className="grid size-10 place-items-center rounded-2xl bg-blush text-rose-dark shadow-soft">
              <Heart aria-hidden="true" className="fill-current" size={19} />
            </span>
            <span className="font-display text-2xl font-semibold tracking-tight">Cupido</span>
          </div>
          <div className="flex items-center gap-2">
            <NotificationBell />
            <span className="hidden text-sm text-muted sm:block">Tu espacio seguro</span>
            <Button className="ml-1" onClick={() => void handleLogout()} size="sm" variant="ghost">
              <LogOut size={16} />
              <span className="hidden sm:inline">Cerrar sesión</span>
            </Button>
          </div>
        </div>
      </header>
      <div className="mx-auto flex w-full max-w-7xl gap-6 px-5 py-6 pb-24 sm:px-8 lg:py-8 lg:pb-8">
        <DesktopSidebar />
        <main className="min-w-0 flex-1">{children}</main>
      </div>
      <MobileBottomNav />
    </div>
  )
}
