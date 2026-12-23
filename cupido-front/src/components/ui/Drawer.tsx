import { X } from 'lucide-react'
import { useEffect, useRef } from 'react'
import type { PropsWithChildren } from 'react'
import { Button } from './Button'

export interface DrawerProps extends PropsWithChildren {
  open: boolean
  onClose: () => void
  title: string
}

export function Drawer({ children, onClose, open, title }: DrawerProps) {
  const closeRef = useRef<HTMLButtonElement>(null)
  useEffect(() => {
    if (!open) return
    closeRef.current?.focus()
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', onKeyDown)
    return () => document.removeEventListener('keydown', onKeyDown)
  }, [onClose, open])
  if (!open) return null

  return (
    <div
      aria-modal="true"
      className="fixed inset-0 z-40 bg-ink/30 backdrop-blur-sm"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onClose()
      }}
      role="dialog"
    >
      <aside
        aria-labelledby="drawer-title"
        className="absolute bottom-0 left-0 max-h-[90vh] w-full overflow-y-auto rounded-t-3xl bg-cream p-6 shadow-soft sm:left-auto sm:right-0 sm:top-0 sm:max-h-full sm:w-[min(28rem,100%)] sm:rounded-none sm:rounded-l-3xl sm:p-8"
      >
        <div className="flex items-center justify-between gap-4">
          <h2 className="font-display text-2xl font-semibold text-ink" id="drawer-title">
            {title}
          </h2>
          <Button
            aria-label="Cerrar"
            className="!min-h-10 !px-2"
            onClick={onClose}
            ref={closeRef}
            variant="ghost"
          >
            <X aria-hidden="true" size={20} />
          </Button>
        </div>
        <div className="mt-6">{children}</div>
      </aside>
    </div>
  )
}
