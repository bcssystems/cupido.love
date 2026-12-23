import { ArrowRight, Clock3, Link2 } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Badge } from '@/components/ui/Badge'
import { Card } from '@/components/ui/Card'
import type { PartnerPairResponse } from '@/features/partnerPairs/partnerPair.types'

export function PartnerPairCard({ pair }: { pair: PartnerPairResponse }) {
  const active = pair.status === 'ACTIVE'
  return (
    <Card className="grid gap-4 p-5 sm:grid-cols-[1fr_auto] sm:items-center">
      <div>
        <div className="flex flex-wrap items-center gap-2">
          <span className="font-semibold text-ink">Dinámica de pareja</span>
          <Badge tone={active ? 'sage' : pair.status === 'PENDING' ? 'peach' : 'neutral'}>
            {statusLabel(pair.status)}
          </Badge>
        </div>
        <p className="mt-2 flex items-center gap-2 text-sm text-muted">
          <Clock3 size={15} />
          Expira {formatDate(pair.expiresAt)}
        </p>
      </div>
      {active ? (
        <Link
          className="inline-flex min-h-11 items-center justify-center gap-2 rounded-xl bg-rose-dark px-4 text-sm font-semibold text-white hover:bg-rose-dark/90"
          to={`/app/partner-pairs/${pair.pairId}`}
        >
          Continuar <ArrowRight size={17} />
        </Link>
      ) : (
        <span className="flex items-center gap-2 text-sm text-muted">
          <Link2 size={16} />
          {pair.status === 'PENDING' ? 'Esperando a tu pareja' : 'Cerrada'}
        </span>
      )}
    </Card>
  )
}
function statusLabel(status: PartnerPairResponse['status']) {
  return { PENDING: 'Pendiente', ACTIVE: 'Activa', CLOSED: 'Cerrada' }[status]
}
function formatDate(value: string) {
  return new Intl.DateTimeFormat('es', { dateStyle: 'medium' }).format(new Date(value))
}
