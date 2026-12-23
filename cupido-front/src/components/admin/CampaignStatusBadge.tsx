import { Badge } from '@/components/ui/Badge'
import type { CampaignStatus } from '@/features/campaigns/campaign.types'

const labels: Record<CampaignStatus, string> = {
  DRAFT: 'Borrador',
  OPEN: 'Abierta',
  CLOSED: 'Cerrada',
  MATCHING: 'Matching',
  RELEASED: 'Liberada',
  ARCHIVED: 'Archivada',
}
export function CampaignStatusBadge({ status }: { status: CampaignStatus }) {
  return (
    <Badge
      tone={
        status === 'OPEN'
          ? 'sage'
          : status === 'DRAFT'
            ? 'lavender'
            : status === 'CLOSED'
              ? 'peach'
              : 'neutral'
      }
    >
      {labels[status]}
    </Badge>
  )
}
