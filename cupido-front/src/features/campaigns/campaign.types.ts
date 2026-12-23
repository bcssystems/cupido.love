export type CampaignStatus = 'DRAFT' | 'OPEN' | 'CLOSED' | 'MATCHING' | 'RELEASED' | 'ARCHIVED'

export interface CampaignResponse {
  campaignId: string
  name: string
  slug: string
  startsAt: string
  registrationEndsAt: string
  matchingClosesAt: string
  twinsReleaseAt: string
  timezone: string
  status: CampaignStatus
}

export interface InvitationPreviewResponse {
  ownerDisplayName: string | null
  campaignName: string
  campaignSlug: string
  expiresAt: string
  remainingResponses: number
}
