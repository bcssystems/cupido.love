export interface TwinResponse {
  matchId: string
  userId: string
  displayName: string
  city: string
  country: string
  genderIdentity: string
  finalScore: number
  releasedAt: string
  instagramUsername: string | null
}

export interface RateTwinPayload {
  rating: number
}
export interface ReportTwinPayload {
  reason: string
}
