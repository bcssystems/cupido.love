import { ArrowRight, Clock3, Link2, Trash2 } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Badge } from '@/components/ui/Badge'
import { Card } from '@/components/ui/Card'
import type { PartnerPairResponse } from '@/features/partnerPairs/partnerPair.types'
import { Button } from '@/components/ui/Button'
import { Modal } from '@/components/ui/Modal'
import { partnerPairApi } from '@/features/partnerPairs/partnerPair.api'

export function PartnerPairCard({
  pair,
  onClosed,
}: {
  pair: PartnerPairResponse
  onClosed: (id: string) => void
}) {
  const active = pair.status === 'ACTIVE'
  const [loading, setLoading] = useState(false)
  const [confirmOpen, setConfirmOpen] = useState(false)
  async function close() {
    setLoading(true)
    try {
      await partnerPairApi.close(pair.pairId)
      onClosed(pair.pairId)
      setConfirmOpen(false)
    } finally {
      setLoading(false)
    }
  }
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
      <div className="flex flex-wrap items-center justify-end gap-2">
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
        {pair.status !== 'CLOSED' && (
          <Button onClick={() => setConfirmOpen(true)} size="sm" variant="ghost">
            <Trash2 size={15} /> Revocar
          </Button>
        )}
      </div>
      <Modal
        description="Esta acción cerrará el enlace y ya no podrá utilizarse para continuar con esta dinámica."
        onClose={() => setConfirmOpen(false)}
        open={confirmOpen}
        title="Revocar enlace de pareja"
      >
        <div className="flex flex-wrap justify-end gap-3">
          <Button onClick={() => setConfirmOpen(false)} variant="ghost">
            Cancelar
          </Button>
          <Button loading={loading} onClick={() => void close()}>
            Sí, revocar enlace
          </Button>
        </div>
      </Modal>
    </Card>
  )
}
function statusLabel(status: PartnerPairResponse['status']) {
  return { PENDING: 'Pendiente', ACTIVE: 'Activa', CLOSED: 'Cerrada' }[status]
}
function formatDate(value: string) {
  return new Intl.DateTimeFormat('es', { dateStyle: 'medium' }).format(new Date(value))
}
