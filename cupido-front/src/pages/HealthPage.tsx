import { CheckCircle2, Heart, Sparkles } from 'lucide-react'
import { Badge } from '@/components/ui/Badge'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'

export function HealthPage() {
  return (
    <section className="relative overflow-hidden rounded-[2rem] border border-white/80 bg-white/75 p-6 shadow-soft sm:p-10 lg:p-14">
      <div
        aria-hidden="true"
        className="absolute -right-12 -top-14 size-48 rounded-full bg-lavender/70 blur-2xl"
      />
      <div
        aria-hidden="true"
        className="absolute -bottom-20 -left-12 size-52 rounded-full bg-peach/70 blur-2xl"
      />
      <div className="relative grid items-center gap-10 lg:grid-cols-[1.15fr_0.85fr]">
        <div>
          <Badge className="mb-5 gap-2 px-3 py-1.5" tone="rose">
            <Sparkles aria-hidden="true" size={16} />
            Primera fase lista
          </Badge>
          <h1 className="max-w-xl font-display text-4xl font-semibold leading-tight tracking-tight text-ink sm:text-6xl">
            Conexiones bonitas, con intención.
          </h1>
          <p className="mt-5 max-w-lg text-base leading-7 text-muted sm:text-lg">
            La base de Cupido está funcionando. Aquí crecerá una experiencia cálida, sencilla y
            respetuosa para descubrir conexiones especiales.
          </p>
          <Button className="mt-6" onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}>
            Conocer Cupido
          </Button>
        </div>
        <Card className="relative bg-cream/90 p-6 ring-1 ring-blush sm:p-8">
          <div className="mb-6 flex items-center justify-between">
            <span className="grid size-12 place-items-center rounded-2xl bg-sage text-success">
              <CheckCircle2 aria-hidden="true" size={25} />
            </span>
            <Heart aria-hidden="true" className="fill-peach text-rose" size={26} />
          </div>
          <p className="text-sm font-medium uppercase tracking-[0.18em] text-muted">Estado</p>
          <p className="mt-2 text-2xl font-semibold text-ink">Frontend funcionando</p>
          <p className="mt-3 text-sm leading-6 text-muted">
            React, TypeScript, Vite y Tailwind están listos para las siguientes fases.
          </p>
        </Card>
      </div>
    </section>
  )
}
