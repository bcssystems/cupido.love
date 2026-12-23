import { ArrowRight, Check, Heart, LockKeyhole, Sparkles, UsersRound } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { ReactNode } from 'react'
import { Card } from '@/components/ui/Card'

const steps = [
  {
    number: '01',
    title: 'Cuéntanos de ti',
    text: 'Responde con calma un cuestionario pensado para descubrir lo que realmente importa.',
  },
  {
    number: '02',
    title: 'Nosotros conectamos',
    text: 'Nuestro matching busca afinidades con intención, no solo coincidencias rápidas.',
  },
  {
    number: '03',
    title: 'Descubre tu conexión',
    text: 'Conoce a tu twin y empieza una experiencia cuidada, privada y sin presiones.',
  },
]

export function LandingPage() {
  return (
    <div className="grid gap-24 pb-12 sm:gap-32">
      <section className="relative overflow-hidden rounded-[2rem] border border-white/80 bg-white/70 px-6 py-10 shadow-soft sm:px-10 sm:py-16 lg:px-16 lg:py-20">
        <div
          aria-hidden="true"
          className="absolute -right-24 -top-28 size-80 rounded-full bg-lavender/80 blur-3xl"
        />
        <div
          aria-hidden="true"
          className="absolute -bottom-32 -left-24 size-96 rounded-full bg-peach/70 blur-3xl"
        />
        <div className="relative grid items-center gap-12 lg:grid-cols-[1.05fr_0.95fr]">
          <div>
            <div className="mb-6 inline-flex items-center gap-2 rounded-full bg-blush px-3 py-1.5 text-sm font-semibold text-rose-dark">
              <Sparkles aria-hidden="true" size={16} /> Conexiones con intención
            </div>
            <h1 className="max-w-2xl font-display text-5xl font-semibold leading-[1.05] tracking-tight text-ink sm:text-6xl lg:text-7xl">
              Algo bonito puede empezar con una pregunta.
            </h1>
            <p className="mt-6 max-w-xl text-lg leading-8 text-muted sm:text-xl">
              Cupido te ayuda a descubrir conexiones que se sienten auténticas, respetuosas y un
              poquito especiales.
            </p>
            <div className="mt-8 flex flex-col gap-3 sm:flex-row">
              <Link
                className="inline-flex min-h-12 items-center justify-center gap-2 rounded-xl bg-rose-dark px-5 text-base font-semibold text-white shadow-sm transition hover:bg-rose-dark/90 focus-visible:outline-rose-dark"
                to="/signup"
              >
                Crear mi cuenta <ArrowRight aria-hidden="true" size={18} />
              </Link>
              <Link
                className="inline-flex min-h-12 items-center justify-center rounded-xl bg-blush px-5 text-base font-semibold text-rose-dark transition hover:bg-blush/70"
                to="/login"
              >
                Ya tengo una cuenta
              </Link>
            </div>
            <p className="mt-5 text-sm text-muted">
              Gratis para comenzar · Sin presión · Tu privacidad primero
            </p>
          </div>
          <div className="relative mx-auto w-full max-w-md">
            <div aria-hidden="true" className="absolute inset-8 rounded-full bg-rose/30 blur-3xl" />
            <Card className="relative rotate-[-3deg] bg-cream/95 p-6 ring-1 ring-blush sm:p-8">
              <div className="flex items-center justify-between">
                <span className="grid size-12 place-items-center rounded-2xl bg-blush text-rose-dark">
                  <Heart aria-hidden="true" className="fill-current" size={23} />
                </span>
                <span className="rounded-full bg-sage px-3 py-1 text-xs font-semibold text-success">
                  Tu espacio seguro
                </span>
              </div>
              <p className="mt-10 text-sm font-semibold uppercase tracking-[0.18em] text-muted">
                Una conexión especial
              </p>
              <h2 className="mt-3 font-display text-4xl font-semibold text-ink">
                Hay algo en común.
              </h2>
              <p className="mt-4 text-sm leading-6 text-muted">
                Valores, curiosidad y ganas de conocer a alguien de verdad.
              </p>
              <div className="mt-8 grid gap-3">
                <div className="flex items-center gap-3 rounded-2xl bg-white p-3 text-sm font-medium text-ink">
                  <span className="grid size-8 place-items-center rounded-xl bg-lavender text-rose-dark">
                    <Sparkles size={16} />
                  </span>{' '}
                  Compatibilidad con intención
                </div>
                <div className="flex items-center gap-3 rounded-2xl bg-white p-3 text-sm font-medium text-ink">
                  <span className="grid size-8 place-items-center rounded-xl bg-peach text-rose-dark">
                    <LockKeyhole size={16} />
                  </span>{' '}
                  Respuestas cuidadas y privadas
                </div>
              </div>
            </Card>
            <div className="absolute -bottom-6 -left-3 rounded-2xl bg-white px-4 py-3 text-sm font-semibold text-rose-dark shadow-soft sm:-left-8">
              <span className="mr-2">✦</span> Hecho con calma
            </div>
          </div>
        </div>
      </section>

      <section aria-labelledby="how-it-works" className="mx-auto w-full max-w-5xl">
        <div className="mx-auto max-w-2xl text-center">
          <p className="text-sm font-semibold uppercase tracking-[0.18em] text-rose-dark">
            Así funciona
          </p>
          <h2
            className="mt-3 font-display text-4xl font-semibold text-ink sm:text-5xl"
            id="how-it-works"
          >
            Menos deslizar, más conectar.
          </h2>
          <p className="mt-4 text-lg leading-7 text-muted">
            Una experiencia sencilla para quienes quieren conocer a alguien con curiosidad y
            cuidado.
          </p>
        </div>
        <div className="mt-12 grid gap-4 md:grid-cols-3">
          {steps.map((step) => (
            <Card className="relative p-6 sm:p-7" key={step.number}>
              <span className="font-display text-5xl text-rose/70">{step.number}</span>
              <h3 className="mt-7 font-display text-2xl font-semibold text-ink">{step.title}</h3>
              <p className="mt-3 text-sm leading-6 text-muted">{step.text}</p>
            </Card>
          ))}
        </div>
      </section>

      <section className="grid items-center gap-8 lg:grid-cols-[0.85fr_1.15fr]">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.18em] text-rose-dark">
            Diseñado para sentirse bien
          </p>
          <h2 className="mt-3 max-w-lg font-display text-4xl font-semibold leading-tight text-ink sm:text-5xl">
            La conexión empieza por cómo te hacemos sentir.
          </h2>
          <p className="mt-5 max-w-lg text-base leading-7 text-muted">
            No tienes que tener todas las respuestas. Solo traer tu curiosidad y la disposición de
            conocer algo diferente.
          </p>
          <Link
            className="mt-7 inline-flex items-center gap-2 font-semibold text-rose-dark hover:underline"
            to="/signup"
          >
            Empezar ahora <ArrowRight size={17} />
          </Link>
        </div>
        <div className="grid gap-4 sm:grid-cols-2">
          <Feature
            icon={<UsersRound size={20} />}
            title="Matching con intención"
            text="Afinidades que consideran tus valores, intereses y forma de conectar."
            tone="lavender"
          />
          <Feature
            icon={<LockKeyhole size={20} />}
            title="Privacidad de verdad"
            text="Tú decides qué compartir y cuándo. Tus respuestas sensibles se cuidan."
            tone="sage"
          />
          <Feature
            icon={<Heart className="fill-current" size={20} />}
            title="Una experiencia cálida"
            text="Sin ruido, sin conversaciones infinitas y sin convertirte en un perfil más."
            tone="peach"
          />
          <Feature
            icon={<Check size={20} />}
            title="A tu propio ritmo"
            text="Responde, descubre y vuelve cuando te apetezca. Sin presión."
            tone="blush"
          />
        </div>
      </section>

      <section className="relative overflow-hidden rounded-[2rem] bg-ink px-6 py-12 text-white sm:px-12 sm:py-16">
        <div
          aria-hidden="true"
          className="absolute -right-20 -top-32 size-80 rounded-full bg-rose-dark/40 blur-3xl"
        />
        <div className="relative mx-auto max-w-3xl text-center">
          <Heart aria-hidden="true" className="mx-auto mb-5 fill-rose text-rose" size={29} />
          <h2 className="font-display text-4xl font-semibold sm:text-5xl">
            Tu próxima conexión bonita puede empezar hoy.
          </h2>
          <p className="mx-auto mt-5 max-w-xl text-base leading-7 text-white/70">
            Crea tu cuenta y descubre una forma más humana de conocer a alguien.
          </p>
          <Link
            className="mt-8 inline-flex min-h-12 items-center justify-center gap-2 rounded-xl bg-white px-5 text-base font-semibold text-rose-dark transition hover:bg-blush"
            to="/signup"
          >
            Crear mi cuenta <ArrowRight size={18} />
          </Link>
        </div>
      </section>
    </div>
  )
}

function Feature({
  icon,
  title,
  text,
  tone,
}: {
  icon: ReactNode
  title: string
  text: string
  tone: 'lavender' | 'sage' | 'peach' | 'blush'
}) {
  const colors = {
    lavender: 'bg-lavender text-rose-dark',
    sage: 'bg-sage text-success',
    peach: 'bg-peach text-rose-dark',
    blush: 'bg-blush text-rose-dark',
  }
  return (
    <Card className="p-5 sm:p-6">
      <span className={`grid size-10 place-items-center rounded-2xl ${colors[tone]}`}>{icon}</span>
      <h3 className="mt-5 font-display text-xl font-semibold text-ink">{title}</h3>
      <p className="mt-2 text-sm leading-6 text-muted">{text}</p>
    </Card>
  )
}
