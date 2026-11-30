import React from 'react'
import Icon from '../Icon'
import { hoje, mes } from '../../domain/encomendas'

export default function IndicadoresPainel({ lista, pendentes, totalNaoLidas, residente }) {
  const retiradas = lista.filter(item => item.estado === 'RETIRADA')
  const cards = residente
    ? [
        ['Aguardando retirada', pendentes, 'box'],
        ['Notificações não lidas', totalNaoLidas, 'bell'],
        ['Retiradas no mês', retiradas.filter(item => mes(item.encerrado_em)).length, 'check']
      ]
    : [
        ['Recebidas hoje', lista.filter(item => hoje(item.recebido_em)).length, 'box'],
        ['Aguardando retirada', pendentes, 'history'],
        ['Retiradas hoje', retiradas.filter(item => hoje(item.encerrado_em)).length, 'check']
      ]

  return (
    <div className="metrics">
      {cards.map(([label, count, icon]) => (
        <article key={label}>
          <span className="tile-icon"><Icon name={icon} /></span>
          <div><p>{label}</p><strong>{count}</strong></div>
        </article>
      ))}
    </div>
  )
}