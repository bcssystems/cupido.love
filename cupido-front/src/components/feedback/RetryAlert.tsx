import { RotateCcw } from 'lucide-react'
import { Alert } from './Alert'
import { Button } from '@/components/ui/Button'

export function RetryAlert({ message, onRetry }: { message: string; onRetry: () => void }) {
  return (
    <Alert title="No pudimos cargar la información" tone="error">
      {message}
      <Button className="mt-3" onClick={onRetry} size="sm" variant="secondary">
        <RotateCcw size={16} />
        Intentar nuevamente
      </Button>
    </Alert>
  )
}
