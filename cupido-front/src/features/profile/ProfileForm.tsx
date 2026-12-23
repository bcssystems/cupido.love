import { useEffect, useMemo, useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Alert } from '@/components/feedback/Alert'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Checkbox } from '@/components/ui/Checkbox'
import { Input } from '@/components/ui/Input'
import { StepIndicator } from '@/components/forms/StepIndicator'
import { useToast } from '@/components/feedback/useToast'
import { ApiError } from '@/lib/errors'
import { profileApi } from './profile.api'
import { profileSchema, type ProfileFormValues } from './profile.schema'
import {
  genderIdentityValues,
  genderLabels,
  orientationLabels,
  sexualOrientationValues,
  type ProfileResponse,
} from './profile.types'

const steps = ['Datos básicos', 'Quién eres', 'Preferencias', 'Privacidad']
const emptyValues: ProfileFormValues = {
  birthDate: '',
  city: '',
  country: '',
  genderIdentity: 'PREFER_NOT_TO_SAY',
  sexualOrientation: 'PREFER_NOT_TO_SAY',
  preferredGenders: [],
  sameCityOnly: false,
  instagramUsername: '',
  instagramVisible: false,
  matchingEnabled: false,
  sensitiveDataConsent: false,
}

interface ProfileFormProps {
  initialProfile?: ProfileResponse | null
  onSaved: (profile: ProfileResponse) => void
  onboarding?: boolean
}

export function ProfileForm({ initialProfile, onSaved, onboarding = false }: ProfileFormProps) {
  const [step, setStep] = useState(1)
  const [serverError, setServerError] = useState('')
  const { showToast } = useToast()
  const initialValues = useMemo<ProfileFormValues>(
    () =>
      initialProfile
        ? { ...initialProfile, instagramUsername: initialProfile.instagramUsername || '' }
        : emptyValues,
    [initialProfile],
  )
  const {
    register,
    handleSubmit,
    reset,
    setError,
    setValue,
    trigger,
    control,
    formState: { errors, isSubmitting },
  } = useForm<ProfileFormValues>({
    defaultValues: initialValues,
    resolver: zodResolver(profileSchema),
    mode: 'onTouched',
  })
  const preferredGenders = useWatch({ control, name: 'preferredGenders' })
  const instagramVisible = useWatch({ control, name: 'instagramVisible' })
  const instagramUsername = useWatch({ control, name: 'instagramUsername' })
  const sensitiveDataConsent = useWatch({ control, name: 'sensitiveDataConsent' })
  const matchingEnabled = useWatch({ control, name: 'matchingEnabled' })

  useEffect(() => {
    reset(initialValues)
  }, [initialValues, reset])

  function togglePreferredGender(value: ProfileFormValues['preferredGenders'][number]) {
    const next = preferredGenders.includes(value)
      ? preferredGenders.filter((item) => item !== value)
      : [...preferredGenders, value]
    setValue('preferredGenders', next, { shouldDirty: true, shouldValidate: true })
  }

  async function nextStep() {
    const fields =
      step === 1
        ? (['birthDate', 'city', 'country'] as const)
        : step === 2
          ? (['genderIdentity', 'sexualOrientation'] as const)
          : step === 3
            ? (['preferredGenders'] as const)
            : (['instagramUsername', 'instagramVisible', 'sensitiveDataConsent'] as const)
    if (await trigger(fields)) setStep((current) => Math.min(current + 1, steps.length))
  }

  async function onSubmit(values: ProfileFormValues) {
    setServerError('')
    try {
      const saved = await profileApi.updateProfile(values)
      showToast('Tu perfil se guardó correctamente.', 'success')
      onSaved(saved)
    } catch (error) {
      if (error instanceof ApiError) {
        setServerError(error.message)
        Object.entries(error.fieldErrors || {}).forEach(([field, message]) =>
          setError(field as keyof ProfileFormValues, { message }),
        )
      } else setServerError('No pudimos guardar tu perfil. Inténtalo nuevamente.')
    }
  }

  return (
    <form className="grid gap-6" onSubmit={handleSubmit(onSubmit)}>
      <StepIndicator current={step} labels={steps} total={steps.length} />
      {serverError && (
        <Alert title="No pudimos guardar tu perfil" tone="error">
          {serverError}
        </Alert>
      )}
      <Card className="p-6 sm:p-8">
        {step === 1 && (
          <section className="grid gap-5">
            <div>
              <h2 className="font-display text-2xl font-semibold text-ink">
                Empecemos por lo básico
              </h2>
              <p className="mt-2 text-sm leading-6 text-muted">
                Esta información nos ayuda a cuidar la experiencia y encontrar conexiones adecuadas.
              </p>
            </div>
            <Input
              id="birthDate"
              label="Fecha de nacimiento"
              type="date"
              max={new Date().toISOString().slice(0, 10)}
              error={errors.birthDate?.message}
              {...register('birthDate')}
            />
            <div className="grid gap-4 sm:grid-cols-2">
              <Input
                id="city"
                label="Ciudad"
                placeholder="Ej. Guadalajara"
                error={errors.city?.message}
                {...register('city')}
              />
              <Input
                id="country"
                label="País"
                placeholder="Ej. México"
                error={errors.country?.message}
                {...register('country')}
              />
            </div>
          </section>
        )}
        {step === 2 && (
          <section className="grid gap-6">
            <div>
              <h2 className="font-display text-2xl font-semibold text-ink">Cuéntanos sobre ti</h2>
              <p className="mt-2 text-sm leading-6 text-muted">
                Estos datos son privados y solo se usan con tu consentimiento.
              </p>
            </div>
            <OptionField
              error={errors.genderIdentity?.message}
              label="¿Cómo te identificas?"
              name="genderIdentity"
              options={genderIdentityValues.map((value) => ({ value, label: genderLabels[value] }))}
              register={register}
            />
            <OptionField
              error={errors.sexualOrientation?.message}
              label="¿Cuál es tu orientación?"
              name="sexualOrientation"
              options={sexualOrientationValues.map((value) => ({
                value,
                label: orientationLabels[value],
              }))}
              register={register}
            />
          </section>
        )}
        {step === 3 && (
          <section className="grid gap-5">
            <div>
              <h2 className="font-display text-2xl font-semibold text-ink">
                Define tus preferencias
              </h2>
              <p className="mt-2 text-sm leading-6 text-muted">
                Selecciona los perfiles con los que te gustaría coincidir.
              </p>
            </div>
            <fieldset className="grid gap-2">
              <legend className="text-sm font-medium text-ink">Me gustaría conocer a</legend>
              <div className="grid gap-2 sm:grid-cols-2">
                {genderIdentityValues.map((value) => (
                  <label
                    className={`flex min-h-12 cursor-pointer items-center gap-3 rounded-xl border p-3 text-sm ${preferredGenders.includes(value) ? 'border-rose-dark bg-blush text-rose-dark' : 'border-ink/10 bg-white text-ink'}`}
                    key={value}
                  >
                    <input
                      checked={preferredGenders.includes(value)}
                      className="size-4 accent-rose-dark"
                      onChange={() => togglePreferredGender(value)}
                      type="checkbox"
                    />
                    {genderLabels[value]}
                  </label>
                ))}
              </div>
              {errors.preferredGenders?.message && (
                <p className="text-sm text-error">{errors.preferredGenders.message}</p>
              )}
            </fieldset>
            <Checkbox
              description="Limitar las coincidencias a personas de mi ciudad."
              id="sameCityOnly"
              label="Solo mi ciudad"
              {...register('sameCityOnly')}
            />
          </section>
        )}
        {step === 4 && (
          <section className="grid gap-6">
            <div>
              <h2 className="font-display text-2xl font-semibold text-ink">
                Tú decides qué compartir
              </h2>
              <p className="mt-2 text-sm leading-6 text-muted">
                La privacidad está en tus manos. Puedes cambiar estas decisiones después.
              </p>
            </div>
            <div className="grid gap-4 rounded-2xl bg-lavender/60 p-4">
              <Input
                id="instagramUsername"
                label="Usuario de Instagram (opcional)"
                placeholder="tu_usuario"
                error={errors.instagramUsername?.message}
                hint="No necesitas incluir @."
                {...register('instagramUsername')}
              />
              <Checkbox
                description="Solo podrá mostrarse cuando las reglas de consentimiento lo permitan."
                id="instagramVisible"
                label="Permitir mostrar mi Instagram"
                {...register('instagramVisible')}
              />
            </div>
            <Checkbox
              description="Acepto que Cupido guarde y use estos datos sensibles para ofrecerme el matching."
              id="sensitiveDataConsent"
              label="Acepto el consentimiento de datos"
              {...register('sensitiveDataConsent')}
            />
            {errors.sensitiveDataConsent?.message && (
              <p className="-mt-4 text-sm text-error">{errors.sensitiveDataConsent.message}</p>
            )}
            <Checkbox
              description="Podrás desactivarlo desde tu perfil más adelante."
              id="matchingEnabled"
              label="Quiero participar en el matching"
              {...register('matchingEnabled')}
            />
            {instagramVisible && !instagramUsername && (
              <p className="text-sm text-muted">Agrega tu usuario para que pueda mostrarse.</p>
            )}
            {matchingEnabled && !sensitiveDataConsent && (
              <p className="text-sm text-error">
                Necesitas aceptar el consentimiento para activar el matching.
              </p>
            )}
          </section>
        )}
      </Card>
      <div className="flex flex-col-reverse gap-3 sm:flex-row sm:justify-between">
        <Button
          disabled={step === 1 || isSubmitting}
          onClick={() => setStep((current) => current - 1)}
          type="button"
          variant="ghost"
        >
          Atrás
        </Button>
        {step < steps.length ? (
          <Button onClick={() => void nextStep()} type="button">
            Continuar
          </Button>
        ) : (
          <Button loading={isSubmitting} type="submit">
            {onboarding ? 'Guardar y continuar' : 'Guardar cambios'}
          </Button>
        )}
      </div>
    </form>
  )
}

interface OptionFieldProps {
  label: string
  name: 'genderIdentity' | 'sexualOrientation'
  options: { value: string; label: string }[]
  error?: string
  register: ReturnType<typeof useForm<ProfileFormValues>>['register']
}
function OptionField({ error, label, name, options, register }: OptionFieldProps) {
  return (
    <fieldset className="grid gap-2">
      <legend className="text-sm font-medium text-ink">{label}</legend>
      <div className="grid gap-2 sm:grid-cols-2">
        {options.map((option) => (
          <label
            className="flex min-h-12 cursor-pointer items-center gap-3 rounded-xl border border-ink/10 bg-white p-3 text-sm hover:border-rose"
            key={option.value}
          >
            <input
              className="size-4 accent-rose-dark"
              type="radio"
              value={option.value}
              {...register(name)}
            />
            {option.label}
          </label>
        ))}
      </div>
      {error && <p className="text-sm text-error">{error}</p>}
    </fieldset>
  )
}
