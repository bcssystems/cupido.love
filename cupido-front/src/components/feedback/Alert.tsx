import { AlertCircle, CheckCircle2, Info, type LucideIcon } from 'lucide-react'
import type { HTMLAttributes } from 'react'

type AlertTone = 'info' | 'success' | 'error'

const config: Record<AlertTone, { icon: LucideIcon; style: string }> = {
  info: { icon: Info, style: 'bg-lavender text-ink' },
  success: { icon: CheckCircle2, style: 'bg-sage text-success' },
  error: { icon: AlertCircle, style: 'bg-blush text-error' },
}

export interface AlertProps extends HTMLAttributes<HTMLDivElement> {
  tone?: AlertTone
  title?: string
}

export function Alert({ children, className = '', title, tone = 'info', ...props }: AlertProps) {
  const { icon: Icon, style } = config[tone]
  return (
    <div
      {...props}
      aria-live={tone === 'error' ? 'assertive' : 'polite'}
      className={`flex gap-3 rounded-2xl p-4 ${style} ${className}`}
      role={tone === 'error' ? 'alert' : 'status'}
    >
      <Icon aria-hidden="true" className="mt-0.5 shrink-0" size={19} />
      <div className="text-sm leading-6">
        <strong className="block font-semibold">{title}</strong>
        {children}
      </div>
    </div>
  )
}
