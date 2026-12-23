import { z } from 'zod'
import { genderIdentityValues, sexualOrientationValues } from './profile.types'

const today = new Date()
const todayString = today.toISOString().slice(0, 10)
const minimumBirthDate = new Date(today.getFullYear() - 18, today.getMonth(), today.getDate())
const minimumBirthDateString = minimumBirthDate.toISOString().slice(0, 10)

export const profileSchema = z
  .object({
    birthDate: z
      .string()
      .min(1, 'Indica tu fecha de nacimiento.')
      .max(10)
      .refine((value) => value <= todayString, 'La fecha no puede ser futura.'),
    city: z.string().trim().min(1, 'Indica tu ciudad.').max(100, 'Máximo 100 caracteres.'),
    country: z.string().trim().min(1, 'Indica tu país.').max(100, 'Máximo 100 caracteres.'),
    genderIdentity: z.enum(genderIdentityValues, { error: 'Selecciona una identidad.' }),
    sexualOrientation: z.enum(sexualOrientationValues, { error: 'Selecciona una orientación.' }),
    preferredGenders: z
      .array(z.enum(genderIdentityValues))
      .min(1, 'Selecciona al menos una preferencia.'),
    sameCityOnly: z.boolean(),
    instagramUsername: z.string().trim().max(100, 'Máximo 100 caracteres.'),
    instagramVisible: z.boolean(),
    matchingEnabled: z.boolean(),
    sensitiveDataConsent: z
      .boolean()
      .refine(Boolean, 'Necesitas aceptar el consentimiento para continuar.'),
  })
  .refine((value) => value.birthDate <= minimumBirthDateString, {
    message: 'Debes tener al menos 18 años.',
    path: ['birthDate'],
  })
  .refine((value) => !value.instagramVisible || value.instagramUsername.length > 0, {
    message: 'Agrega tu usuario antes de activar su visibilidad.',
    path: ['instagramUsername'],
  })
  .refine((value) => !value.matchingEnabled || value.sensitiveDataConsent, {
    message: 'Acepta el consentimiento antes de activar el matching.',
    path: ['sensitiveDataConsent'],
  })

export type ProfileFormValues = z.infer<typeof profileSchema>
