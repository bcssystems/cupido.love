import { X } from 'lucide-react'
import { useEffect, useRef } from 'react'
import type { PropsWithChildren } from 'react'
import { Button } from './Button'

export interface ModalProps extends PropsWithChildren {
  open: boolean
  onClose: () => void
  title: string
  description?: string
}

export function Modal({ children, description, onClose, open, title }: ModalProps) {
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
      className="fixed inset-0 z-40 grid place-items-center bg-ink/30 p-4 backdrop-blur-sm"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onClose()
      }}
      role="dialog"
    >
      <div
        aria-labelledby="modal-title"
        className="max-h-[calc(100vh-2rem)] w-full max-w-lg overflow-y-auto rounded-3xl bg-cream p-6 shadow-soft sm:p-8"
      >
        <div className="flex items-start justify-between gap-4">
          <div>
            <h2 className="font-display text-2xl font-semibold text-ink" id="modal-title">
              {title}
            </h2>
            {description && <p className="mt-2 text-sm leading-6 text-muted">{description}</p>}
          </div>
          <Button
            aria-label="Cerrar"
            className="shrink-0 !min-h-10 !px-2"
            onClick={onClose}
            ref={closeRef}
            variant="ghost"
          >
            <X aria-hidden="true" size={20} />
          </Button>
        </div>
        <div className="mt-6">{children}</div>
      </div>
    </div>
  )
}
