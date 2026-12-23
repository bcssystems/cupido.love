import { Award, Trophy } from 'lucide-react'
import { Card } from '@/components/ui/Card'
import type { PartnerScoreResponse } from '@/features/partnerPairs/partnerPair.types'

export function PartnerScoreCard({ score }: { score: PartnerScoreResponse }) {
  const tie = !score.winnerUserId
  return (
    <Card className="grid gap-5 p-6">
      <div className="text-center">
        <p className="text-sm font-medium text-rose-dark">Resultado recreativo</p>
        <h2 className="mt-1 font-display text-3xl font-semibold text-ink">
          ¿Qué tanto se conocen?
        </h2>
        <p className="mt-2 text-sm text-muted">
          Basado en {score.comparedQuestions} preguntas comparadas.
        </p>
      </div>
      <div className="grid gap-3 sm:grid-cols-2">
        <ScoreColumn
          name={score.firstUserName}
          score={score.firstScore}
          winner={score.winnerUserId === score.firstUserId}
        />
        <ScoreColumn
          name={score.secondUserName}
          score={score.secondScore}
          winner={score.winnerUserId === score.secondUserId}
        />
      </div>
      <p className="flex items-center justify-center gap-2 rounded-2xl bg-sage/60 p-3 text-center text-sm font-semibold text-success">
        {tie ? <Award size={18} /> : <Trophy size={18} />}
        {tie ? '¡Empate! Se conocen muy bien.' : 'Tenemos una persona ganadora en esta ronda.'}
      </p>
    </Card>
  )
}
function ScoreColumn({ name, score, winner }: { name: string; score: number; winner: boolean }) {
  return (
    <div
      className={`rounded-2xl p-4 text-center ${winner ? 'bg-blush ring-2 ring-rose' : 'bg-cream'}`}
    >
      <p className="font-semibold text-ink">{name || 'Integrante'}</p>
      <p className="mt-2 text-4xl font-bold text-rose-dark">{Number(score).toFixed(2)}%</p>
      {winner && (
        <span className="mt-2 inline-block text-xs font-semibold text-rose-dark">Ganador/a</span>
      )}
    </div>
  )
}
