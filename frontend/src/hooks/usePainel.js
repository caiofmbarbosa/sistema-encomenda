import { useEffect, useState } from 'react'
import { api, post } from '../services/api'
import { codigo, normalizar } from '../domain/encomendas'

export function usePainel({ residente, sair }) {
  const [pagina, setPagina] = useState('inicio')
  const [lista, setLista] = useState([])
  const [notificacoes, setNotificacoes] = useState([])
  const [detalhe, setDetalhe] = useState(null)
  const [destinatarios, setDestinatarios] = useState([])
  const [erro, setErro] = useState('')
  const [aviso, setAviso] = useState('')
  const [filtro, setFiltro] = useState('')
  const [estado, setEstado] = useState('')
  const [busy, setBusy] = useState(false)

  function falha(error) {
    if (error.status === 401) sair()
    else setErro(error.message)
  }

  async function atualizar() {
    const [encomendas, avisos] = await Promise.all([
      api('/encomendas'),
      residente ? api('/notificacoes') : []
    ])
    setLista(encomendas)
    setNotificacoes(avisos)
  }

  useEffect(() => { atualizar().catch(falha) }, [])

  function voltar() {
    setDetalhe(null)
  }

  function navegar(proxima) {
    setErro('')
    setAviso('')
    setFiltro('')
    setEstado('')
    setPagina(proxima)
    voltar()
  }

  async function executar(acao) {
    setErro('')
    setBusy(true)
    try {
      await acao()
    } catch (error) {
      falha(error)
    } finally {
      setBusy(false)
    }
  }

  function abrir(id) {
    return executar(async () => {
      const dados = await api('/encomendas/' + id)
      setAviso('')
      setDetalhe(dados)
    })
  }

  function nova() {
    return executar(async () => {
      setDestinatarios(await api('/operacao/destinatarios'))
      navegar('nova')
    })
  }

  function registrar(dados) {
    return executar(async () => {
      const { id } = await post('/operacao/encomendas', dados)
      const [atual] = await Promise.all([api('/encomendas/' + id), atualizar()])
      navegar('lista')
      setDetalhe(atual)
      setAviso('Encomenda registrada e morador notificado.')
    })
  }

  function encerrar(dados) {
    const { id } = detalhe
    return executar(async () => {
      await post('/operacao/encomendas/' + id + '/encerramento', dados)
      const [atual] = await Promise.all([api('/encomendas/' + id), atualizar()])
      setDetalhe(atual)
      setAviso('Operação registrada no histórico.')
    })
  }

  const naoLidas = notificacoes.filter(item => !item.lida)
  function marcarComoLidas() {
    return executar(async () => {
      await post('/notificacoes/leitura', naoLidas.map(item => item.id))
      await atualizar()
    })
  }

  const pendentes = lista.filter(item => item.estado === 'AGUARDANDO_RETIRADA')
  const base = pagina === 'inicio' ? pendentes
    : pagina === 'historico' ? lista.filter(item => item.estado !== 'AGUARDANDO_RETIRADA')
    : lista
  const busca = normalizar(filtro.trim())
  const visiveis = base.filter(item => {
    const campos = [codigo(item.id), item.unidade, item.morador, item.transportadora, item.rastreio]
    return (!estado || item.estado === estado) && normalizar(campos.join(' ')).includes(busca)
  })

  return {
    pagina, lista, notificacoes, detalhe, destinatarios, erro, aviso, filtro, estado,
    busy, pendentes, naoLidas, visiveis, setFiltro, setEstado, navegar, voltar, abrir,
    nova, registrar, encerrar, marcarComoLidas
  }
}