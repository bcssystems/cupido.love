import { ShieldCheck } from 'lucide-react'

export function TwinPrivacyNotice() {
  return (
    <div className="flex gap-3 rounded-2xl bg-lavender/60 p-4 text-sm leading-6 text-ink">
      <ShieldCheck aria-hidden="true" className="mt-0.5 shrink-0 text-rose-dark" size={20} />
      <p>
        Solo mostramos información que ambas personas han autorizado compartir. No verás emails,
        edades exactas ni respuestas privadas.
      </p>
    </div>
  )
}
