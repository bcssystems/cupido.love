import { Heart } from 'lucide-react'

export function MadeWithFooter() {
  return (
    <footer className="mx-auto mt-auto w-full max-w-7xl px-5 pb-8 text-center text-sm text-muted sm:px-8">
      <span className="inline-flex items-center gap-1.5">
        Made with <Heart aria-hidden="true" className="fill-rose-dark text-rose-dark" size={14} />{' '}
        by
        <span className="text-xs font-medium text-muted/80">Axel, Benyi</span>
      </span>
    </footer>
  )
}
