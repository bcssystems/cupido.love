import { createPortal } from 'react-dom'
import { useEffect, useLayoutEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { useRef } from 'react'
import {
  Check,
  Copy,
  Download,
  Eye,
  Link2,
  MoreVertical,
  Plus,
  RotateCcw,
  Share2,
  Trash2,
} from 'lucide-react'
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
import cupidoIcon from '@/assets/images/iconocupido.png'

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
              onShowLink={(url) => setNewUrl(url)}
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
  const maxExpiry = new Date(campaign.registrationEndsAt)
  const [maxResponses, setMaxResponses] = useState('5')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  async function submit(event: FormEvent) {
    event.preventDefault()
    setError('')
    if (maxExpiry.getTime() <= Date.now()) {
      setError(
        'La temporada ya cerró sus registros. Actualiza la fecha de cierre de la campaña antes de crear invitaciones.',
      )
      return
    }
    setLoading(true)
    try {
      const result = await invitationApi.create({
        campaignId: campaign.campaignId,
        expiresAt: maxExpiry.toISOString(),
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
      </div>
      {error && (
        <Alert title="No pudimos crearla" tone="error">
          {error}
        </Alert>
      )}
      <form className="grid gap-4 sm:grid-cols-2" onSubmit={submit}>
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
  onShowLink,
  onRevoked,
}: {
  invitation: InvitationResponse
  onShowLink: (url: string) => void
  onRevoked: (id: string) => void
}) {
  const { showToast } = useToast()
  const [loading, setLoading] = useState(false)
  const [menuOpen, setMenuOpen] = useState(false)
  const [menuPosition, setMenuPosition] = useState({ top: 0, left: 0 })
  const storedUrl = invitation.invitationUrl || ''
  const [sharing, setSharing] = useState(false)
  const triggerRef = useRef<HTMLButtonElement>(null)
  const menuRef = useRef<HTMLDivElement>(null)

  function positionMenu() {
    const trigger = triggerRef.current
    const menu = menuRef.current
    if (!trigger) return
    const triggerRect = trigger.getBoundingClientRect()
    const menuWidth = menu?.offsetWidth || 208
    const menuHeight = menu?.offsetHeight || 220
    const gap = 8
    const margin = 12
    const top =
      triggerRect.bottom + gap + menuHeight <= window.innerHeight - margin
        ? triggerRect.bottom + gap
        : triggerRect.top - gap - menuHeight
    const left = Math.min(
      Math.max(margin, triggerRect.right - menuWidth),
      window.innerWidth - menuWidth - margin,
    )
    setMenuPosition({
      top: Math.min(Math.max(margin, top), window.innerHeight - menuHeight - margin),
      left,
    })
  }

  useEffect(() => {
    function closeOnOutside(event: MouseEvent) {
      const target = event.target as Node
      if (
        menuRef.current &&
        !menuRef.current.contains(target) &&
        !triggerRef.current?.contains(target)
      ) {
        setMenuOpen(false)
      }
    }
    document.addEventListener('mousedown', closeOnOutside)
    return () => document.removeEventListener('mousedown', closeOnOutside)
  }, [])

  useLayoutEffect(() => {
    if (!menuOpen) return
    positionMenu()
    const reposition = () => positionMenu()
    window.addEventListener('resize', reposition)
    window.addEventListener('scroll', reposition, true)
    return () => {
      window.removeEventListener('resize', reposition)
      window.removeEventListener('scroll', reposition, true)
    }
  }, [menuOpen])
  async function showLink(regenerate = false) {
    setSharing(true)
    try {
      const result =
        !regenerate && storedUrl ? null : await invitationApi.share(invitation.invitationId)
      const url = storedUrl || result?.invitationUrl || ''
      if (url) onShowLink(url)
      setMenuOpen(false)
    } finally {
      setSharing(false)
    }
  }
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
    <Card className="relative flex flex-col gap-4 p-5 sm:flex-row sm:items-center sm:justify-between">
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
      <div>
        <Button
          aria-label="Acciones de la invitación"
          ref={triggerRef}
          onClick={(event) => {
            if (menuOpen) {
              setMenuOpen(false)
              return
            }
            const rect = event.currentTarget.getBoundingClientRect()
            setMenuPosition({
              top: rect.bottom + 8,
              left: Math.max(12, rect.right - 208),
            })
            setMenuOpen(true)
          }}
          size="sm"
          variant="ghost"
        >
          <MoreVertical size={19} />
        </Button>
        {menuOpen &&
          createPortal(
            <div
              className="fixed z-[100] grid min-w-52 gap-1 rounded-2xl border border-ink/10 bg-white p-2 shadow-soft"
              ref={menuRef}
              style={{ left: menuPosition.left, top: menuPosition.top }}
            >
              {storedUrl && (
                <button
                  className="flex min-h-10 items-center gap-2 rounded-xl px-3 text-left text-sm font-medium text-ink hover:bg-blush"
                  disabled={sharing}
                  onClick={() => void showLink()}
                  type="button"
                >
                  <Eye size={16} /> Volver a ver enlace
                </button>
              )}
              {!invitation.revoked && !storedUrl && (
                <button
                  className="flex min-h-10 items-center gap-2 rounded-xl px-3 text-left text-sm font-medium text-ink hover:bg-blush"
                  disabled={sharing}
                  onClick={() => void showLink()}
                  type="button"
                >
                  <Eye size={16} /> Generar enlace para compartir
                </button>
              )}
              {!invitation.revoked && storedUrl && (
                <button
                  className="flex min-h-10 items-center gap-2 rounded-xl px-3 text-left text-sm font-medium text-ink hover:bg-blush"
                  disabled={sharing}
                  onClick={() => void showLink(true)}
                  type="button"
                >
                  <Link2 size={16} /> Generar nuevo enlace
                </button>
              )}
              {!invitation.revoked && (
                <button
                  className="flex min-h-10 items-center gap-2 rounded-xl px-3 text-left text-sm font-medium text-error hover:bg-blush"
                  disabled={loading || sharing}
                  onClick={() => {
                    setMenuOpen(false)
                    void revoke()
                  }}
                  type="button"
                >
                  <Trash2 size={16} /> Revocar invitación
                </button>
              )}
            </div>,
            document.body,
          )}
      </div>
    </Card>
  )
}
function NewInvitationCard({ url }: { url: string }) {
  const [copied, setCopied] = useState(false)
  const [imageUrl, setImageUrl] = useState('')
  useEffect(() => {
    let generatedUrl = ''
    const canvas = document.createElement('canvas')
    canvas.width = 1080
    canvas.height = 1350
    const context = canvas.getContext('2d')
    if (!context) return
    const gradient = context.createLinearGradient(0, 0, canvas.width, canvas.height)
    gradient.addColorStop(0, '#fff4f1')
    gradient.addColorStop(1, '#eadff4')
    context.fillStyle = gradient
    context.fillRect(0, 0, canvas.width, canvas.height)
    context.fillStyle = '#47213d'
    context.textAlign = 'center'
    context.font = '600 54px Georgia'
    context.fillText('Una invitación especial', canvas.width / 2, 180)
    context.font = '700 92px Georgia'
    context.fillText('Cupido', canvas.width / 2, 290)
    context.font = '400 38px Arial'
    context.fillStyle = '#754f6a'
    context.fillText('Ayúdame a descubrir conexiones', canvas.width / 2, 1040)
    context.fillText('con intención y cariño.', canvas.width / 2, 1095)
    context.font = '700 48px Arial'
    context.fillStyle = '#be3f68'
    context.fillStyle = '#ffffff'
    context.beginPath()
    context.roundRect(190, 1130, 700, 125, 28)
    context.fill()
    context.strokeStyle = '#be3f68'
    context.lineWidth = 6
    context.stroke()
    context.fillStyle = '#be3f68'
    context.fillText('ENLACE AQUÍ', canvas.width / 2, 1210)
    const image = new Image()
    image.onload = () => {
      context.drawImage(image, 390, 360, 300, 300)
      canvas.toBlob((blob) => {
        if (blob) {
          generatedUrl = URL.createObjectURL(blob)
          setImageUrl(generatedUrl)
        }
      }, 'image/png')
    }
    image.src = cupidoIcon
    return () => {
      if (generatedUrl) URL.revokeObjectURL(generatedUrl)
    }
  }, [])
  const copy = async () => {
    await navigator.clipboard.writeText(url)
    setCopied(true)
  }
  const share = async () => {
    await navigator.clipboard.writeText(url)
    const supportsShare = 'share' in navigator
    if (imageUrl && supportsShare) {
      const blob = await fetch(imageUrl).then((response) => response.blob())
      const file = new File([blob], 'invitacion-cupido.png', { type: 'image/png' })
      if (!navigator.canShare || navigator.canShare({ files: [file] })) {
        await navigator.share({
          title: 'Mi invitación de Cupido',
          text: 'Responde aquí:',
          url,
          files: [file],
        })
        return
      }
    }
    if (imageUrl) {
      const anchor = document.createElement('a')
      anchor.href = imageUrl
      anchor.download = 'invitacion-cupido.png'
      anchor.click()
    }
  }
  return (
    <Card className="grid gap-3 border-success/30 bg-sage/40 p-5">
      <p className="flex items-center gap-2 font-semibold text-success">
        <Link2 size={18} />
        Tu enlace está listo
      </p>
      <p className="break-all rounded-xl bg-white/80 p-3 text-sm text-ink">{url}</p>
      {imageUrl && (
        <img
          alt="Invitación visual de Cupido"
          className="mx-auto w-full max-w-sm rounded-2xl shadow-soft"
          src={imageUrl}
        />
      )}
      <div className="flex flex-wrap gap-3">
        <Button onClick={() => void copy()} variant="secondary">
          {copied ? <Check size={17} /> : <Copy size={17} />}
          {copied ? 'Enlace copiado' : 'Copiar enlace'}
        </Button>
        <Button onClick={() => void share()} variant="secondary">
          {'share' in navigator ? <Share2 size={17} /> : <Download size={17} />}
          {'share' in navigator ? 'Compartir en Instagram' : 'Descargar imagen'}
        </Button>
      </div>
      <p className="text-xs text-muted">
        Puedes volver a copiar el enlace o compartir la imagen cuando quieras.
      </p>
    </Card>
  )
}
function formatDate(value: string) {
  return new Intl.DateTimeFormat('es', { dateStyle: 'medium', timeStyle: 'short' }).format(
    new Date(value),
  )
}
