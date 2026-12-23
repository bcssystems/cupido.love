export const genderIdentityValues = [
  'WOMAN',
  'MAN',
  'NON_BINARY',
  'OTHER',
  'PREFER_NOT_TO_SAY',
] as const
export const sexualOrientationValues = [
  'HETEROSEXUAL',
  'HOMOSEXUAL',
  'BISEXUAL',
  'PANSEXUAL',
  'ASEXUAL',
  'OTHER',
  'PREFER_NOT_TO_SAY',
] as const

export type GenderIdentity = (typeof genderIdentityValues)[number]
export type SexualOrientation = (typeof sexualOrientationValues)[number]

export interface ProfilePayload {
  birthDate: string
  city: string
  country: string
  genderIdentity: GenderIdentity
  sexualOrientation: SexualOrientation
  preferredGenders: GenderIdentity[]
  sameCityOnly: boolean
  instagramUsername: string
  instagramVisible: boolean
  matchingEnabled: boolean
  sensitiveDataConsent: boolean
}

export interface ProfileResponse extends ProfilePayload {
  profileId: string
  profileCompleted: boolean
}

export const genderLabels: Record<GenderIdentity, string> = {
  WOMAN: 'Mujer',
  MAN: 'Hombre',
  NON_BINARY: 'No binario',
  OTHER: 'Otra identidad',
  PREFER_NOT_TO_SAY: 'Prefiero no decirlo',
}

export const orientationLabels: Record<SexualOrientation, string> = {
  HETEROSEXUAL: 'Heterosexual',
  HOMOSEXUAL: 'Homosexual',
  BISEXUAL: 'Bisexual',
  PANSEXUAL: 'Pansexual',
  ASEXUAL: 'Asexual',
  OTHER: 'Otra orientación',
  PREFER_NOT_TO_SAY: 'Prefiero no decirlo',
}
