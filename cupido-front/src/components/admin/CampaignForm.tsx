import { useState } from 'react'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Input } from '@/components/ui/Input'
import { Select } from '@/components/ui/Select'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import type { CampaignPayload } from '@/features/admin/admin.types'

type FormValues = CampaignPayload
const empty: FormValues = {
  name: '',
  slug: '',
  startsAt: '',
  registrationEndsAt: '',
  matchingClosesAt: '',
  twinsReleaseAt: '',
  timezone: Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC',
}
export function CampaignForm({
  campaign,
  loading,
  onSubmit,
}: {
  campaign?: CampaignResponse
  loading?: boolean
  onSubmit: (values: FormValues) => Promise<void>
}) {
  const [values, setValues] = useState<FormValues>(() =>
    campaign
      ? {
          name: campaign.name,
          slug: campaign.slug,
          startsAt: toLocal(campaign.startsAt),
          registrationEndsAt: toLocal(campaign.registrationEndsAt),
          matchingClosesAt: toLocal(campaign.matchingClosesAt),
          twinsReleaseAt: toLocal(campaign.twinsReleaseAt),
          timezone: campaign.timezone,
        }
      : empty,
  )
  const [errors, setErrors] = useState<Record<string, string>>({})
  function set(field: keyof FormValues, value: string) {
    setValues((current) => ({ ...current, [field]: value }))
    setErrors((current) => {
      const next = { ...current }
      delete next[field]
      return next
    })
  }
  function submit(event: React.FormEvent) {
    event.preventDefault()
    const next: Record<string, string> = {}
    if (!values.name.trim()) next.name = 'El nombre es obligatorio.'
    if (!campaign && !/^[a-z0-9]+(?:-[a-z0-9]+)*$/.test(values.slug))
      next.slug = 'Usa minúsculas, números y guiones.'
    const dates = [
      values.startsAt,
      values.registrationEndsAt,
      values.matchingClosesAt,
      values.twinsReleaseAt,
    ]
    if (dates.some((date) => !date)) next.startsAt = 'Completa todas las fechas.'
    for (let index = 1; index < dates.length; index += 1)
      if (dates[index] && dates[index - 1] && new Date(dates[index]) <= new Date(dates[index - 1]))
        next[(['registrationEndsAt', 'matchingClosesAt', 'twinsReleaseAt'] as const)[index - 1]] =
          'Las fechas deben estar en orden.'
    if (!values.timezone.trim()) next.timezone = 'La zona horaria es obligatoria.'
    setErrors(next)
    if (Object.keys(next).length) return
    void onSubmit({
      ...values,
      name: values.name.trim(),
      slug: values.slug.trim(),
      startsAt: new Date(values.startsAt).toISOString(),
      registrationEndsAt: new Date(values.registrationEndsAt).toISOString(),
      matchingClosesAt: new Date(values.matchingClosesAt).toISOString(),
      twinsReleaseAt: new Date(values.twinsReleaseAt).toISOString(),
      timezone: values.timezone.trim(),
    })
  }
  return (
    <Card className="p-6 sm:p-8">
      <form className="grid gap-5" onSubmit={submit}>
        <Input
          error={errors.name}
          id="campaign-name"
          label="Nombre"
          maxLength={150}
          onChange={(event) => set('name', event.target.value)}
          value={values.name}
        />
        <Input
          disabled={Boolean(campaign)}
          error={errors.slug}
          hint={campaign ? 'El slug no puede modificarse.' : 'Ejemplo: primavera-2027'}
          id="campaign-slug"
          label="Slug"
          maxLength={100}
          onChange={(event) => set('slug', event.target.value)}
          value={values.slug}
        />
        <div className="grid gap-5 sm:grid-cols-2">
          {(
            [
              ['startsAt', 'Inicio'],
              ['registrationEndsAt', 'Cierre de registro'],
              ['matchingClosesAt', 'Cierre de matching'],
              ['twinsReleaseAt', 'Liberación de twins'],
            ] as const
          ).map(([field, label]) => (
            <Input
              error={errors[field] || errors.startsAt}
              id={`campaign-${field}`}
              key={field}
              label={label}
              onChange={(event) => set(field, event.target.value)}
              type="datetime-local"
              value={values[field]}
            />
          ))}
        </div>
        <Select
          id="campaign-timezone"
          label="Zona horaria"
          onChange={(event) => set('timezone', event.target.value)}
          options={[
            { label: values.timezone || 'Zona horaria actual', value: values.timezone },
            { label: 'UTC', value: 'UTC' },
          ]}
          value={values.timezone}
        />
        <Button loading={loading} type="submit">
          {campaign ? 'Guardar cambios' : 'Crear campaña'}
        </Button>
      </form>
    </Card>
  )
}
function toLocal(value: string) {
  const date = new Date(value)
  const offset = date.getTimezoneOffset() * 60000
  return new Date(date.getTime() - offset).toISOString().slice(0, 16)
}
