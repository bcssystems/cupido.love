import { useCallback, useMemo, useState } from 'react'
import { X } from 'lucide-react'
import type { PropsWithChildren } from 'react'
import { ToastContext, type Toast, type ToastTone } from './toastContext'

export function ToastProvider({ children }: PropsWithChildren) {
  const [toasts, setToasts] = useState<Toast[]>([])
  const showToast = useCallback((message: string, tone: ToastTone = 'info') => {
    const id = Date.now() + Math.random()
    setToasts((current) => [...current, { id, message, tone }])
    window.setTimeout(
      () => setToasts((current) => current.filter((toast) => toast.id !== id)),
      5000,
    )
  }, [])
  const value = useMemo(() => ({ showToast }), [showToast])

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div
        aria-label="Notificaciones"
        className="fixed right-4 top-4 z-50 grid w-[min(24rem,calc(100vw-2rem))] gap-2"
        role="region"
      >
        {toasts.map((toast) => (
          <div
            aria-live="polite"
            className={`flex items-center justify-between gap-3 rounded-2xl p-4 text-sm font-medium shadow-soft ${toast.tone === 'success' ? 'bg-sage text-success' : toast.tone === 'error' ? 'bg-blush text-error' : 'bg-lavender text-ink'}`}
            key={toast.id}
          >
            <span>{toast.message}</span>
            <button
              aria-label="Cerrar notificación"
              className="rounded-lg p-1 hover:bg-black/5"
              onClick={() => setToasts((current) => current.filter((item) => item.id !== toast.id))}
              type="button"
            >
              <X aria-hidden="true" size={16} />
            </button>
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  )
}
