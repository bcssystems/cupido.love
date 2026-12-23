import { Heart } from 'lucide-react'
import { Outlet } from 'react-router-dom'
import type { PropsWithChildren } from 'react'

export function PublicLayout({ children }: PropsWithChildren) {
  return (
    <div className="min-h-screen bg-cream text-ink">
      <header className="border-b border-blush/80 bg-cream/90 backdrop-blur">
        <div className="mx-auto flex w-full max-w-6xl items-center justify-between px-5 py-4 sm:px-8">
          <div className="flex items-center gap-2.5">
            <span className="grid size-10 place-items-center rounded-2xl bg-blush text-rose-dark shadow-soft">
              <Heart aria-hidden="true" className="fill-current" size={19} />
            </span>
            <span className="font-display text-2xl font-semibold tracking-tight">Cupido</span>
          </div>
          <span className="rounded-full bg-sage px-3 py-1 text-xs font-medium text-ink/70">
            En construcción
          </span>
        </div>
      </header>
      <main className="mx-auto w-full max-w-6xl px-5 py-8 sm:px-8 sm:py-12">
        {children ?? <Outlet />}
      </main>
      <footer className="mx-auto w-full max-w-6xl px-5 pb-8 text-center text-sm text-muted sm:px-8">
        Hecho con calma, privacidad y un poquito de magia.
      </footer>
    </div>
  )
}
