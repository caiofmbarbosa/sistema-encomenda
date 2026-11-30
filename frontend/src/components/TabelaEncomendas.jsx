import React from 'react'
import Icon from './Icon'
import Badge from './Badge'
import { estados, codigo, data } from '../domain/encomendas'

export default function TabelaEncomendas({ pagina, residente, visiveis, filtro, setFiltro, estado, setEstado, abrir }) {
  return <section className="panel">
            <div className="panel-heading"><h2>{pagina === 'inicio' ? 'Encomendas aguardando retirada' : 'Registros'}</h2><span className="total">{visiveis.length} {visiveis.length === 1 ? 'encomenda' : 'encomendas'}</span></div>
            <div className="filters"><label className="search"><Icon name="search" size={18} /><input aria-label="Pesquisar encomendas" value={filtro} onChange={e => setFiltro(e.target.value)} placeholder="Pesquisar por código, unidade ou transportadora" /></label>
              {pagina !== 'inicio' && <select aria-label="Filtrar por situação" value={estado} onChange={e => setEstado(e.target.value)}><option value="">Todas as situações</option>
                {Object.entries(estados).filter(([key]) => pagina !== 'historico' || key !== 'AGUARDANDO_RETIRADA').map(([key, label]) => <option key={key} value={key}>{label}</option>)}</select>}</div>
            {visiveis.length ? <div className="table-scroll"><table><thead><tr><th>Código</th><th>Unidade</th>{!residente && <th>Morador</th>}<th>Transportadora</th><th>Recebimento</th><th>Situação</th><th>Ação</th></tr></thead>
              <tbody>{visiveis.map(item => <tr key={item.id}><td><strong>{codigo(item.id)}</strong></td><td>{item.unidade}</td>{!residente && <td>{item.morador}</td>}
                <td>{item.transportadora}</td><td>{data(item.recebido_em)}</td><td><Badge estado={item.estado} /></td>
                <td><button className="link" onClick={() => abrir(item.id)}>Detalhes <Icon name="arrow" size={15} /></button></td></tr>)}</tbody>
            </table></div> : <div className="empty"><Icon name="box" size={36} /><h3>Nenhuma encomenda encontrada</h3><p>{filtro || estado ? 'Ajuste os filtros para buscar outros registros.' : 'Os registros aparecerão aqui.'}</p></div>}
          </section>
}
