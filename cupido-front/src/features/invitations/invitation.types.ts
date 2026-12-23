export interface CreateInvitationPayload {
  campaignId: string
  expiresAt: string
  maxResponses: number
}

export interface InvitationResponse {
  invitationId: string
  campaignId: string
  campaignSlug: string
  expiresAt: string
  maxResponses: number
  responseCount: number
  revoked: boolean
  invitationUrl: string | null
}
