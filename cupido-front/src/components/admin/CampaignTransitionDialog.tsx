import { useState } from 'react'
import { Button } from '@/components/ui/Button'
import { Modal } from '@/components/ui/Modal'
import type { CampaignStatus } from '@/features/campaigns/campaign.types'

const labels: Record<CampaignStatus, string> = {
  DRAFT: 'borrador',
  OPEN: 'abierta',
  CLOSED: 'cerrada',
  MATCHING: 'en matching',
  RELEASED: 'liberada',
  ARCHIVED: 'archivada',
}
export function CampaignTransitionDialog({
  open,
  status,
  onClose,
  onConfirm,
}: {
  open: boolean
  status: CampaignStatus
  onClose: () => void
  onConfirm: () => Promise<void>
}) {
  const [loading, setLoading] = useState(false)
  async function confirm() {
    setLoading(true)
    try {
      await onConfirm()
    } finally {
      setLoading(false)
    }
  }
  return (
    <Modal
      description="El backend validará que esta transición sea válida para la campaña."
      onClose={onClose}
      open={open}
      title={`Cambiar a ${labels[status]}`}
    >
      <div className="grid gap-4">
        <p className="text-sm leading-6 text-muted">
          {status === 'OPEN'
            ? 'Los usuarios podrán comenzar a responder.'
            : status === 'CLOSED'
              ? 'Esta acción puede impedir nuevos envíos.'
              : status === 'MATCHING'
                ? 'Verifica que las respuestas estén completas antes de iniciar el matching.'
                : status === 'RELEASED'
                  ? 'Los usuarios podrán ver sus twins.'
                  : `¿Quieres marcar la campaña como ${labels[status]}?`}
        </p>
        <div className="flex flex-wrap justify-end gap-3">
          <Button onClick={onClose} variant="ghost">
            Cancelar
          </Button>
          <Button loading={loading} onClick={() => void confirm()}>
            Confirmar cambio
          </Button>
        </div>
      </div>
    </Modal>
  )
}
