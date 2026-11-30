import React from 'react'
import CabecalhoPainel from '../components/painel/CabecalhoPainel'
import IndicadoresPainel from '../components/painel/IndicadoresPainel'
import MenuPainel from '../components/painel/MenuPainel'
import Detalhe from '../components/Detalhe'
import Notificacoes from '../components/Notificacoes'
import Registro from '../components/Registro'
import TabelaEncomendas from '../components/TabelaEncomendas'
import { usePainel } from '../hooks/usePainel'

export default function Painel({ user, sair }) {
  const residente = user.perfil === 'MORADOR'
  const operador = user.perfil === 'PORTARIA'
  const {
    pagina, lista, notificacoes, detalhe, destinatarios, erro, aviso, filtro, estado,
    busy, pendentes, naoLidas, visiveis, setFiltro, setEstado, navegar, voltar, abrir,
    nova, registrar, encerrar, marcarComoLidas
  } = usePainel({ residente, sair })

  let conteudo
  if (detalhe) {
    conteudo = <Detalhe key={detalhe.id + detalhe.estado} item={detalhe}
      operador={operador} busy={busy} encerrar={encerrar} />
  } else if (pagina === 'nova') {
    conteudo = <Registro destinos={destinatarios} busy={busy}
      cancelar={() => navegar('inicio')} salvar={registrar} />
  } else if (pagina === 'notificacoes') {
    conteudo = <Notificacoes notificacoes={notificacoes} naoLidas={naoLidas}
      busy={busy} abrir={abrir} marcarComoLidas={marcarComoLidas} />
  } else {
    conteudo = <>
      {pagina === 'inicio' && <IndicadoresPainel lista={lista} pendentes={pendentes.length}
        totalNaoLidas={naoLidas.length} residente={residente} />}
      <TabelaEncomendas pagina={pagina} residente={residente} visiveis={visiveis}
        filtro={filtro} setFiltro={setFiltro} estado={estado} setEstado={setEstado} abrir={abrir} />
    </>
  }

  return (
    <div className="shell">
      <MenuPainel user={user} residente={residente} pagina={pagina}
        totalNaoLidas={naoLidas.length} navegar={navegar} sair={sair} />
      <main className="workspace">
        <CabecalhoPainel nome={user.nome} pagina={pagina} residente={residente}
          operador={operador} detalhe={detalhe} busy={busy} nova={nova} voltar={voltar} />
        {erro && <p className="error" role="alert">{erro}</p>}
        {aviso && <p className="success" role="status">{aviso}</p>}
        {conteudo}
      </main>
    </div>
  )
}