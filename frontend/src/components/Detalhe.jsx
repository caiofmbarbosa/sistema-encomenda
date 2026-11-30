import React, { useState } from 'react'
import Badge from './Badge'
import { data, eventos } from '../domain/encomendas'

export default function Detalhe({ item, operador, encerrar, busy }) {
  const [operacao, setOperacao] = useState('RETIRADA')
  const rotulos = { RETIRADA: 'Confirmar retirada', DEVOLVIDA: 'Registrar devolução', CANCELADA: 'Cancelar encomenda' }
  const dados = [['Unidade', item.unidade], ['Morador destinatário', item.morador], ['Recebido em', data(item.recebido_em)],
    ['Recebido por', item.recebido_por], ['Transportadora', item.transportadora],
    ['Código de rastreio', item.rastreio], ['Descrição', item.descricao]]
  return <div className="detail">
    <section className="panel form-panel"><div className="section-title"><h2>Dados da encomenda</h2><Badge estado={item.estado} /></div>
      <dl>{dados.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value || '—'}</dd></div>)}</dl>
    </section>
    {operador && item.estado === 'AGUARDANDO_RETIRADA' && <form className="panel form-panel" onSubmit={event => {
      event.preventDefault()
      encerrar({ ...Object.fromEntries(new FormData(event.currentTarget)), estado: operacao })
    }}>
      <h2>Encerramento</h2>
      <label>Operação<select value={operacao} onChange={e => setOperacao(e.target.value)}>
        {Object.entries(rotulos).map(([key, label]) => <option value={key} key={key}>{label}</option>)}</select></label>
      <div className="fields" key={operacao}>{operacao !== 'CANCELADA' && <label>{operacao === 'RETIRADA' ? 'Pessoa que retirou' : 'Pessoa que recebeu a devolução'}<input name="responsavel" required maxLength={120} /></label>}
        <label>{operacao === 'RETIRADA' ? 'Documento ou observação' : 'Motivo'}<input name="observacao" required={operacao !== 'RETIRADA'} maxLength={500} /></label></div>
      <div className="actions"><button className="primary" disabled={busy}>{rotulos[operacao]}</button></div>
    </form>}
    {item.historico && <section className="panel form-panel"><h2>Histórico da encomenda</h2>
      <ol className="timeline">{item.historico.map((e, i) => <li key={i}><strong>{eventos[e.tipo] || e.tipo}</strong>
        <p>{data(e.momento)} · {e.autor}</p>{e.responsavel && <p>Responsável pela retirada ou devolução: {e.responsavel}</p>}{e.observacao && <p>{e.observacao}</p>}</li>)}</ol></section>}
  </div>
}
