import React from 'react'
import Icon from '../Icon'
import Marca from '../Marca'
import { perfis } from '../../domain/encomendas'

export default function MenuPainel({ user, residente, pagina, totalNaoLidas, navegar, sair }) {
  const menu = [
    ['inicio', 'Painel', 'grid'],
    ['lista', residente ? 'Minhas encomendas' : 'Encomendas', 'box'],
    residente ? ['notificacoes', 'Notificações', 'bell'] : ['historico', 'Histórico', 'history']
  ]
  const iniciais = user.nome.split(' ').slice(0, 2).map(parte => parte[0]).join('')

  return (
    <aside className="sidebar">
      <Marca />
      <nav aria-label="Menu principal">
        {menu.map(([id, label, icon]) => (
          <button key={id} className={pagina === id ? 'active' : ''}
            aria-current={pagina === id ? 'page' : undefined} onClick={() => navegar(id)}>
            <Icon name={icon} />
            {label}
            {id === 'notificacoes' && totalNaoLidas > 0 && <span className="count">{totalNaoLidas}</span>}
          </button>
        ))}
      </nav>
      <div className="account">
        <span className="avatar">{iniciais}</span>
        <div><strong>{user.nome}</strong><small>{perfis[user.perfil]}</small></div>
        <button title="Sair" aria-label="Sair" onClick={sair}><Icon name="logout" size={18} /></button>
      </div>
    </aside>
  )
}