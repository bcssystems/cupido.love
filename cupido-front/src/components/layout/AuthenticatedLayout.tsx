import type { PropsWithChildren } from 'react'
import { Link } from 'react-router-dom'
import { DesktopSidebar } from './DesktopSidebar'
import { MobileBottomNav } from './MobileBottomNav'
import { NotificationBell } from '@/components/notifications/NotificationBell'
import logo from '@/assets/images/logocupido.png'

export function AuthenticatedLayout({ children }: PropsWithChildren) {
  return (
    <div className="min-h-screen bg-cream text-ink">
      <header className="border-b border-blush/80 bg-cream/90 backdrop-blur">
        <div className="mx-auto flex w-full max-w-7xl items-center justify-between px-5 py-4 sm:px-8">
          <Link aria-label="Volver a la landing de Cupido" className="flex items-center" to="/">
            <img alt="Cupido" className="h-11 w-auto object-contain" src={logo} />
          </Link>
          <div className="flex items-center gap-2">
            <NotificationBell />
            <span className="hidden text-sm text-muted sm:block">Tu espacio seguro</span>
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
