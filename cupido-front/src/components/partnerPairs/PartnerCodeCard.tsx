import { Check, Copy, KeyRound } from 'lucide-react'
import { useState } from 'react'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'

export function PartnerCodeCard({ code }: { code: string }) {
  const [copied, setCopied] = useState(false)
  async function copy() {
    await navigator.clipboard.writeText(code)
    setCopied(true)
  }
  return (
    <Card className="grid gap-4 border-rose/50 bg-blush/50 p-6 text-center">
      <KeyRound className="mx-auto text-rose-dark" size={28} />
      <div>
        <h2 className="font-display text-2xl font-semibold text-ink">Tu código de pareja</h2>
        <p className="mt-2 text-sm text-muted">
          Cópialo y compártelo ahora. Por seguridad, solo se muestra una vez.
        </p>
      </div>
      <p className="break-all rounded-2xl bg-white p-4 font-mono text-lg font-bold tracking-wider text-rose-dark">
        {code}
      </p>
      <Button className="mx-auto" onClick={() => void copy()} variant="secondary">
        {copied ? <Check size={17} /> : <Copy size={17} />}
        {copied ? 'Copiado' : 'Copiar código'}
      </Button>
    </Card>
  )
}
