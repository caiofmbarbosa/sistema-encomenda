import React, { useState } from 'react'

export default function Registro({ destinos, cancelar, salvar, busy }) {
  const [unidade, setUnidade] = useState('')
  const unidades = [...new Map(destinos.map(d => [d.unidade_id, d.unidade])).entries()]
  function submit(event) {
    event.preventDefault()
    const values = Object.fromEntries(new FormData(event.currentTarget))
    salvar({ ...values, unidadeId: Number(values.unidadeId), moradorId: Number(values.moradorId) })
  }
  return <form className="panel form-panel" onSubmit={submit}>
    <h2>Dados do recebimento</h2>
    <div className="fields">
      <label>Unidade<select name="unidadeId" required value={unidade} onChange={e => setUnidade(e.target.value)}><option value="">Selecione a unidade</option>
        {unidades.map(([id, label]) => <option key={id} value={id}>{label}</option>)}</select></label>
      <label>Morador destinatário<select name="moradorId" key={unidade} required disabled={!unidade} defaultValue=""><option value="">Selecione o morador</option>
        {destinos.filter(d => String(d.unidade_id) === unidade).map(d => <option key={d.morador_id} value={d.morador_id}>{d.morador}</option>)}</select></label>
      <label>Transportadora<input name="transportadora" required maxLength={100} /></label><label>Código de rastreio <small>Opcional</small><input name="rastreio" maxLength={100} /></label>
    </div>
    <label>Descrição <small>Opcional</small><textarea name="descricao" rows="3" maxLength={500} /></label>
    <div className="actions"><button type="button" className="secondary" onClick={cancelar}>Voltar</button><button className="primary" disabled={busy}>Registrar encomenda</button></div>
  </form>
}
