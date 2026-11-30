import React from 'react'
import Icon from './Icon'
import { codigo, data } from '../domain/encomendas'

export default function Notificacoes({ notificacoes, naoLidas, busy, abrir, marcarComoLidas }) {
  return <section className="panel notices">
          <div className="panel-heading"><h2>Caixa de entrada</h2><button className="secondary" disabled={!naoLidas.length || busy}
            onClick={marcarComoLidas}>Marcar como lidas</button></div>
          {notificacoes.length ? notificacoes.map(n => <div className="notice" key={n.id}>
            <span className="tile-icon"><Icon name="bell" /></span><div><strong>{n.mensagem}{!n.lida && <span className="dot" aria-label="Não lida" />}</strong>
              <p>{codigo(n.encomenda_id)} · {data(n.momento)}</p></div><button className="link" onClick={() => abrir(n.encomenda_id)}>Ver encomenda</button>
          </div>) : <div className="empty"><Icon name="bell" size={32} /><p>Você ainda não tem notificações.</p></div>}
        </section>
}
