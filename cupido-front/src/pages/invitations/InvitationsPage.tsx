import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Check, Copy, Link2, Plus, RotateCcw, Trash2 } from 'lucide-react'
import { Alert } from '@/components/feedback/Alert'
import { EmptyState } from '@/components/feedback/EmptyState'
import { LoadingState } from '@/components/feedback/LoadingState'
import { useToast } from '@/components/feedback/useToast'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Input } from '@/components/ui/Input'
import { campaignApi } from '@/features/campaigns/campaign.api'
import type { CampaignResponse } from '@/features/campaigns/campaign.types'
import { invitationApi } from '@/features/invitations/invitation.api'
import type { InvitationResponse } from '@/features/invitations/invitation.types'
import { ApiError } from '@/lib/errors'

export function InvitationsPage() {
  const [campaign, setCampaign] = useState<CampaignResponse | null>(null)
  const [invitations, setInvitations] = useState<InvitationResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [showCreate, setShowCreate] = useState(false)
  const [newUrl, setNewUrl] = useState('')
  useEffect(() => {
    Promise.all([campaignApi.getActive().catch(() => null), invitationApi.list()])
      .then(([activeCampaign, currentInvitations]) => {
        setCampaign(activeCampaign)
        setInvitations(currentInvitations)
      })
      .catch(() => setError('No pudimos cargar tus invitaciones.'))
      .finally(() => setLoading(false))
  }, [])
  if (loading) return <LoadingState label="Cargando tus invitaciones..." />
  if (error)
    return (
      <div className="mx-auto max-w-lg">
        <Alert title="No pudimos cargar tus invitaciones" tone="error">
          {error}
        </Alert>
        <Button className="mt-4" onClick={() => window.location.reload()}>
          <RotateCcw size={17} />
          Intentar nuevamente
        </Button>
      </div>
    )
  return (
    <div className="mx-auto grid max-w-4xl gap-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <p className="text-sm font-medium text-rose-dark">Comparte la experiencia</p>
          <h1 className="mt-1 font-display text-4xl font-semibold text-ink">Mis invitaciones</h1>
          <p className="mt-3 text-muted">
            Invita a tus amistades a responder sobre ti. El enlace se muestra una sola vez al
            crearlo.
          </p>
        </div>
        <Button
          disabled={!campaign || campaign.status !== 'OPEN'}
          onClick={() => {
            setNewUrl('')
            setShowCreate(true)
          }}
        >
          <Plus size={18} />
          Crear invitación
        </Button>
      </div>
      {newUrl && <NewInvitationCard url={newUrl} />}
      {showCreate && campaign && (
        <CreateInvitationForm
          campaign={campaign}
          onCancel={() => setShowCreate(false)}
          onCreated={(invitation) => {
            setInvitations((current) => [invitation, ...current])
            setNewUrl(invitation.invitationUrl || '')
            setShowCreate(false)
          }}
        />
      )}
      {invitations.length === 0 ? (
        <EmptyState
          action={
            campaign?.status === 'OPEN' ? (
              <Button onClick={() => setShowCreate(true)}>Crear mi primera invitación</Button>
            ) : undefined
          }
          description="Cuando crees una invitación, aparecerá aquí."
          title="Todavía no tienes invitaciones"
        />
      ) : (
        <div className="grid gap-4">
          {invitations.map((invitation) => (
            <InvitationCard
              invitation={invitation}
              key={invitation.invitationId}
              onRevoked={(id) =>
                setInvitations((current) =>
                  current.map((item) =>
                    item.invitationId === id ? { ...item, revoked: true } : item,
                  ),
                )
              }
            />
          ))}
        </div>
      )}
    </div>
  )
}

function CreateInvitationForm({
  campaign,
  onCancel,
  onCreated,
}: {
  campaign: CampaignResponse
  onCancel: () => void
  onCreated: (invitation: InvitationResponse) => void
}) {
  const { showToast } = useToast()
  const [minimumExpiry] = useState(() => new Date(Date.now() + 60 * 60 * 1000))
  const maxExpiry = new Date(campaign.registrationEndsAt)
  const defaultExpiry = new Date(
    Math.min(minimumExpiry.getTime() + 5 * 24 * 60 * 60 * 1000, maxExpiry.getTime()),
  )
  const [expiryMode, setExpiryMode] = useState<'five-days' | 'season' | 'custom'>('five-days')
  const [expiresAt, setExpiresAt] = useState(toLocalDateTime(defaultExpiry))
  const [maxResponses, setMaxResponses] = useState('5')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  async function submit(event: FormEvent) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      const selectedExpiry = expiryMode === 'season' ? maxExpiry : new Date(expiresAt)
      const result = await invitationApi.create({
        campaignId: campaign.campaignId,
        expiresAt: selectedExpiry.toISOString(),
        maxResponses: Number(maxResponses),
      })
      onCreated(result)
      showToast('Invitación creada. Copia el enlace ahora.', 'success')
    } catch (requestError) {
      setError(
        requestError instanceof ApiError ? requestError.message : 'No pudimos crear la invitación.',
      )
    } finally {
      setLoading(false)
    }
  }
  return (
    <Card className="grid gap-5 border-rose/50 p-6">
      <div>
        <h2 className="font-display text-2xl font-semibold text-ink">Crear invitación</h2>
        <p className="mt-2 text-sm text-muted">
          La invitación debe expirar antes del cierre de respuestas de la campaña.
        </p>
      </div>
      {error && (
        <Alert title="No pudimos crearla" tone="error">
          {error}
        </Alert>
      )}
      <form className="grid gap-4 sm:grid-cols-2" onSubmit={submit}>
        <div className="grid gap-2">
          <label className="text-sm font-medium text-ink" htmlFor="invitationExpiryMode">
            Duración del enlace
          </label>
          <select
            className="min-h-11 rounded-xl border border-ink/15 bg-white px-3 text-sm"
            id="invitationExpiryMode"
            onChange={(event) => setExpiryMode(event.target.value as typeof expiryMode)}
            value={expiryMode}
          >
            <option value="five-days">5 días (recomendado)</option>
            <option value="season">Toda la temporada</option>
            <option value="custom">Elegir fecha</option>
          </select>
          {expiryMode === 'custom' && (
            <Input
              id="invitationExpiresAt"
              label="Fecha de expiración"
              max={toLocalDateTime(maxExpiry)}
              min={toLocalDateTime(minimumExpiry)}
              onChange={(event) => setExpiresAt(event.target.value)}
              type="datetime-local"
              value={expiresAt}
            />
          )}
        </div>
        <Input
          id="maxResponses"
          label="Máximo de respuestas"
          max="50"
          min="1"
          onChange={(event) => setMaxResponses(event.target.value)}
          type="number"
          value={maxResponses}
        />
        <div className="flex gap-3 sm:col-span-2">
          <Button onClick={onCancel} type="button" variant="ghost">
            Cancelar
          </Button>
          <Button loading={loading} type="submit">
            Crear enlace
          </Button>
        </div>
      </form>
    </Card>
  )
}

function InvitationCard({
  invitation,
  onRevoked,
}: {
  invitation: InvitationResponse
  onRevoked: (id: string) => void
}) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(false)
  async function revoke() {
    if (!window.confirm('¿Quieres revocar esta invitación?')) return
    setLoading(true)
    try {
      await invitationApi.revoke(invitation.invitationId)
      onRevoked(invitation.invitationId)
      showToast('Invitación revocada.', 'success')
    } catch {
      showToast('No pudimos revocar la invitación.', 'error')
    } finally {
      setLoading(false)
    }
  }
  return (
    <Card className="flex flex-col gap-4 p-5 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <div className="flex flex-wrap items-center gap-2">
          <span className="font-semibold text-ink">Campaña: {invitation.campaignSlug}</span>
          <span
            className={`rounded-full px-2.5 py-1 text-xs font-semibold ${invitation.revoked ? 'bg-blush text-error' : 'bg-sage text-success'}`}
          >
            {invitation.revoked ? 'Revocada' : 'Activa'}
          </span>
        </div>
        <p className="mt-2 text-sm text-muted">
          {invitation.responseCount} de {invitation.maxResponses} respuestas · Expira{' '}
          {formatDate(invitation.expiresAt)}
        </p>
      </div>
      {!invitation.revoked && (
        <Button loading={loading} onClick={() => void revoke()} variant="ghost">
          <Trash2 size={16} />
          Revocar
        </Button>
      )}
    </Card>
  )
}
function NewInvitationCard({ url }: { url: string }) {
  const [copied, setCopied] = useState(false)
  const copy = async () => {
    await navigator.clipboard.writeText(url)
    setCopied(true)
  }
  return (
    <Card className="grid gap-3 border-success/30 bg-sage/40 p-5">
      <p className="flex items-center gap-2 font-semibold text-success">
        <Link2 size={18} />
        Tu enlace está listo
      </p>
      <p className="break-all rounded-xl bg-white/80 p-3 text-sm text-ink">{url}</p>
      <Button className="w-fit" onClick={() => void copy()} variant="secondary">
        {copied ? <Check size={17} /> : <Copy size={17} />}
        {copied ? 'Copiado' : 'Copiar enlace'}
      </Button>
      <p className="text-xs text-muted">
        Por seguridad, este enlace solo se muestra aquí después de crear la invitación.
      </p>
    </Card>
  )
}
function toLocalDateTime(date: Date) {
  const offset = date.getTimezoneOffset() * 60000
  return new Date(date.getTime() - offset).toISOString().slice(0, 16)
}
function formatDate(value: string) {
  return new Intl.DateTimeFormat('es', { dateStyle: 'medium', timeStyle: 'short' }).format(
    new Date(value),
  )
}
