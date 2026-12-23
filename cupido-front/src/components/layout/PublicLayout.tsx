import { Outlet } from 'react-router-dom'
import { Link } from 'react-router-dom'
import type { PropsWithChildren } from 'react'
import logo from '@/assets/images/logocupido.png'

export function PublicLayout({ children }: PropsWithChildren) {
  return (
    <div className="min-h-screen bg-cream text-ink">
      <header className="border-b border-blush/80 bg-cream/90 backdrop-blur">
        <div className="mx-auto flex w-full max-w-6xl items-center justify-between px-5 py-4 sm:px-8">
          <Link className="flex items-center gap-2.5" to="/">
            <img alt="Cupido" className="h-10 w-auto object-contain" src={logo} />
          </Link>
          <nav aria-label="Navegación principal" className="flex items-center gap-2 sm:gap-4">
            <Link
              className="hidden text-sm font-semibold text-muted hover:text-rose-dark sm:inline"
              to="/login"
            >
              Iniciar sesión
            </Link>
            <Link
              className="inline-flex min-h-10 items-center rounded-xl bg-rose-dark px-3.5 text-sm font-semibold text-white transition hover:bg-rose-dark/90 sm:px-4"
              to="/signup"
            >
              Crear cuenta
            </Link>
          </nav>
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
