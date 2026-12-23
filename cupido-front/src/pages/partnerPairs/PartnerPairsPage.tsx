import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Plus, UsersRound } from 'lucide-react'
import { Alert } from '@/components/feedback/Alert'
import { EmptyState } from '@/components/feedback/EmptyState'
import { LoadingState } from '@/components/feedback/LoadingState'
import { useToast } from '@/components/feedback/useToast'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Input } from '@/components/ui/Input'
import { PartnerCodeCard } from '@/components/partnerPairs/PartnerCodeCard'
import { PartnerPairCard } from '@/components/partnerPairs/PartnerPairCard'
import { partnerPairApi } from '@/features/partnerPairs/partnerPair.api'
import type { PartnerPairResponse } from '@/features/partnerPairs/partnerPair.types'
import { ApiError } from '@/lib/errors'

export function PartnerPairsPage() {
  const [pairs, setPairs] = useState<PartnerPairResponse[]>([])
  const [code, setCode] = useState('')
  const [joinCode, setJoinCode] = useState('')
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(false)
  const [error, setError] = useState('')
  const [joinError, setJoinError] = useState('')
  const { showToast } = useToast()
  async function load() {
    setLoading(true)
    try {
      setPairs(await partnerPairApi.list())
    } catch {
      setError('No pudimos cargar tus dinámicas de pareja.')
    } finally {
      setLoading(false)
    }
  }
  useEffect(() => {
    queueMicrotask(() => void load())
  }, [])
  async function create() {
    setActionLoading(true)
    setError('')
    try {
      const result = await partnerPairApi.create()
      setPairs((current) => [result, ...current])
      setCode(result.invitationCode || '')
      showToast('Pareja creada. Comparte el código.', 'success')
    } catch (requestError) {
      setError(
        requestError instanceof ApiError ? requestError.message : 'No pudimos crear la pareja.',
      )
    } finally {
      setActionLoading(false)
    }
  }
  async function join(event: FormEvent) {
    event.preventDefault()
    if (!joinCode.trim()) {
      setJoinError('Escribe el código de pareja.')
      return
    }
    setActionLoading(true)
    setJoinError('')
    try {
      const result = await partnerPairApi.join(joinCode.trim())
      setPairs((current) => [result, ...current])
      setJoinCode('')
      showToast('Te uniste a la pareja.', 'success')
    } catch (requestError) {
      setJoinError(
        requestError instanceof ApiError ? requestError.message : 'No pudimos usar ese código.',
      )
    } finally {
      setActionLoading(false)
    }
  }
  if (loading) return <LoadingState label="Cargando tus parejas..." />
  return (
    <div className="mx-auto grid max-w-4xl gap-6">
      <div>
        <p className="text-sm font-medium text-rose-dark">Una dinámica para dos</p>
        <h1 className="mt-1 font-display text-4xl font-semibold text-ink">Parejas</h1>
        <p className="mt-3 text-muted">
          Comparen cuánto se conocen de una forma ligera, privada y recreativa.
        </p>
      </div>
      {error && (
        <Alert title="No pudimos completar la acción" tone="error">
          {error}
        </Alert>
      )}
      {code && <PartnerCodeCard code={code} />}
      <div className="grid gap-4 md:grid-cols-2">
        <Card className="grid gap-4 p-6">
          <UsersRound className="text-rose-dark" size={25} />
          <div>
            <h2 className="font-display text-2xl font-semibold text-ink">Crear una pareja</h2>
            <p className="mt-2 text-sm leading-6 text-muted">
              Genera un código para compartirlo con tu pareja. El código se mostrará solo una vez.
            </p>
          </div>
          <Button loading={actionLoading} onClick={() => void create()}>
            <Plus size={18} />
            Crear código
          </Button>
        </Card>
        <Card className="grid gap-4 p-6">
          <h2 className="font-display text-2xl font-semibold text-ink">Unirme con código</h2>
          <p className="text-sm leading-6 text-muted">Pega el código que te compartieron.</p>
          <form className="grid gap-3" onSubmit={join}>
            <Input
              error={joinError}
              id="partnerCode"
              label="Código de pareja"
              onChange={(event) => setJoinCode(event.target.value)}
              value={joinCode}
            />
            <Button loading={actionLoading} type="submit">
              Unirme
            </Button>
          </form>
        </Card>
      </div>
      {pairs.length === 0 ? (
        <EmptyState
          description="Crea una dinámica o únete usando un código."
          title="Todavía no tienes parejas"
        />
      ) : (
        <div className="grid gap-4">
          <h2 className="font-display text-2xl font-semibold text-ink">Tus dinámicas</h2>
          {pairs.map((pair) => (
            <PartnerPairCard
              key={pair.pairId}
              onClosed={(pairId) =>
                setPairs((current) =>
                  current.map((item) =>
                    item.pairId === pairId ? { ...item, status: 'CLOSED' } : item,
                  ),
                )
              }
              pair={pair}
            />
          ))}
        </div>
      )}
    </div>
  )
}
