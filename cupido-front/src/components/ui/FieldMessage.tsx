export interface FieldMessageProps {
  children?: string
  id?: string
  tone?: 'error' | 'hint'
}

export function FieldMessage({ children, id, tone = 'error' }: FieldMessageProps) {
  if (!children) return null

  return (
    <p className={tone === 'error' ? 'text-sm text-error' : 'text-sm text-muted'} id={id}>
      {children}
    </p>
  )
}
