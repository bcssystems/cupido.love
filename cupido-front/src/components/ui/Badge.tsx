import type { HTMLAttributes } from 'react'

type BadgeTone = 'rose' | 'sage' | 'lavender' | 'peach' | 'neutral'

const tones: Record<BadgeTone, string> = {
  rose: 'bg-blush text-rose-dark',
  sage: 'bg-sage text-success',
  lavender: 'bg-lavender text-ink/75',
  peach: 'bg-peach text-ink/75',
  neutral: 'bg-ink/5 text-muted',
}

export interface BadgeProps extends HTMLAttributes<HTMLSpanElement> {
  tone?: BadgeTone
}

export function Badge({ className = '', tone = 'rose', ...props }: BadgeProps) {
  return (
    <span
      {...props}
      className={`inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold ${tones[tone]} ${className}`}
    />
  )
}
