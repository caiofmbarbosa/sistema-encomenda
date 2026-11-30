import React from 'react'
import Icon from '../Icon'
import { codigo } from '../../domain/encomendas'

export default function CabecalhoPainel({ nome, pagina, residente, operador, detalhe, busy, nova, voltar }) {
  const titulos = {
    inicio: 'Painel de encomendas',
    lista: residente ? 'Minhas encomendas' : 'Encomendas',
    historico: 'Histórico de encomendas',
    notificacoes: 'Notificações',
    nova: 'Nova encomenda'
  }

  return (
    <header>
      <div>
        {detalhe && <button className="link back" onClick={voltar}>← Voltar para a lista</button>}
        <h1>{detalhe ? codigo(detalhe.id) : titulos[pagina]}</h1>
        {pagina === 'inicio' && !detalhe && (
          <p>Olá, {nome.split(' ')[0]}. Acompanhe a movimentação das encomendas.</p>
        )}
      </div>
      {operador && !detalhe && pagina !== 'nova' && (
        <button className="primary" onClick={nova} disabled={busy}>
          <Icon name="plus" size={18} /> Nova encomenda
        </button>
      )}
    </header>
  )
}