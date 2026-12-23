import { MapPin, ShieldCheck } from 'lucide-react'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { Alert } from '@/components/feedback/Alert'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Modal } from '@/components/ui/Modal'
import { Textarea } from '@/components/ui/Textarea'
import { useToast } from '@/components/feedback/useToast'
import { twinApi } from '@/features/twins/twin.api'
import type { TwinResponse } from '@/features/twins/twin.types'
import { ApiError } from '@/lib/errors'
import { TwinRating } from './TwinRating'

export function TwinCard({
  onBlocked,
  twin,
}: {
  onBlocked: (matchId: string) => void
  twin: TwinResponse
}) {
  const [reportOpen, setReportOpen] = useState(false)
  const [reason, setReason] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const { showToast } = useToast()
  async function block() {
    if (!window.confirm(`¿Quieres bloquear a ${twin.displayName || 'esta persona'}?`)) return
    setLoading(true)
    try {
      await twinApi.block(twin.matchId)
      onBlocked(twin.matchId)
      showToast('Twin bloqueado.', 'success')
    } catch (requestError) {
      showToast(
        requestError instanceof ApiError ? requestError.message : 'No pudimos bloquear este twin.',
        'error',
      )
    } finally {
      setLoading(false)
    }
  }
  async function report(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (reason.trim().length === 0 || reason.trim().length > 1000) {
      setError('Escribe un motivo de entre 1 y 1000 caracteres.')
      return
    }
    setLoading(true)
    setError('')
    try {
      await twinApi.report(twin.matchId, { reason: reason.trim() })
      setReportOpen(false)
      setReason('')
      showToast('Gracias. Revisaremos tu reporte.', 'success')
    } catch (requestError) {
      setError(
        requestError instanceof ApiError && requestError.status === 409
          ? 'Ya habías reportado este twin.'
          : requestError instanceof ApiError
            ? requestError.message
            : 'No pudimos enviar el reporte.',
      )
    } finally {
      setLoading(false)
    }
  }
  return (
    <>
      <Card className="grid gap-5 p-5 sm:p-6">
        <div className="flex items-start gap-4">
          <div
            aria-hidden="true"
            className="grid size-14 shrink-0 place-items-center rounded-2xl bg-blush font-display text-2xl font-semibold text-rose-dark"
          >
            {(twin.displayName || '?').charAt(0).toUpperCase()}
          </div>
          <div className="min-w-0">
            <h2 className="truncate text-xl font-semibold text-ink">
              {twin.displayName || 'Twin Cupido'}
            </h2>
            <p className="mt-1 flex items-center gap-1 text-sm text-muted">
              <MapPin aria-hidden="true" size={15} />
              {twin.city}, {twin.country}
            </p>
          </div>
        </div>
        <div className="flex items-center justify-between rounded-2xl bg-sage/60 p-3">
          <span className="text-sm text-ink">Compatibilidad</span>
          <strong className="text-lg text-success">{formatScore(twin.finalScore)}%</strong>
        </div>
        <div className="text-sm text-muted">
          {genderLabel(twin.genderIdentity)} · Una coincidencia basada en sus respuestas.
        </div>
        {twin.instagramUsername ? (
          <a
            className="text-sm font-semibold text-rose-dark hover:underline"
            href={`https://www.instagram.com/${encodeURIComponent(twin.instagramUsername)}`}
            rel="noreferrer"
            target="_blank"
          >
            @{twin.instagramUsername}
          </a>
        ) : (
          <p className="text-sm text-muted">Instagram no compartido</p>
        )}
        <TwinRating matchId={twin.matchId} />
        <div className="flex flex-wrap gap-2 border-t border-ink/10 pt-4">
          <Button loading={loading} onClick={() => void block()} size="sm" variant="ghost">
            Bloquear
          </Button>
          <Button
            onClick={() => {
              setError('')
              setReportOpen(true)
            }}
            size="sm"
            variant="ghost"
          >
            Reportar
          </Button>
        </div>
        <p className="flex items-center gap-1 text-xs text-muted">
          <ShieldCheck size={14} />
          Información protegida por consentimiento.
        </p>
      </Card>
      <Modal
        description="Tu reporte será revisado de forma privada."
        onClose={() => setReportOpen(false)}
        open={reportOpen}
        title="Reportar twin"
      >
        <form className="grid gap-4" onSubmit={report}>
          {error && (
            <Alert title="No pudimos enviar el reporte" tone="error">
              {error}
            </Alert>
          )}
          <Textarea
            id={`report-${twin.matchId}`}
            label="Motivo del reporte"
            maxLength={1000}
            onChange={(event) => setReason(event.target.value)}
            placeholder="Cuéntanos qué ocurrió..."
            value={reason}
          />
          <div className="flex justify-end gap-3">
            <Button onClick={() => setReportOpen(false)} type="button" variant="ghost">
              Cancelar
            </Button>
            <Button loading={loading} type="submit">
              Enviar reporte
            </Button>
          </div>
        </form>
      </Modal>
    </>
  )
}

function formatScore(value: number) {
  return Math.round(Number(value) * 100) / 100
}
function genderLabel(value: string) {
  return (
    (
      {
        WOMAN: 'Mujer',
        MAN: 'Hombre',
        NON_BINARY: 'No binario',
        OTHER: 'Otra identidad',
        PREFER_NOT_TO_SAY: 'Identidad no indicada',
      } as Record<string, string>
    )[value] || 'Identidad no indicada'
  )
}
