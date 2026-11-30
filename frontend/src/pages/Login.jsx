import React, { useState } from 'react'
import Icon from '../components/Icon'
import Marca from '../components/Marca'
import { autenticar } from '../services/api'

export default function Login({ entrar }) {
  const [erro, setErro] = useState('')
  const [busy, setBusy] = useState(false)
  async function submit(event) {
    event.preventDefault()
    setErro('')
    setBusy(true)
    const body = Object.fromEntries(new FormData(event.currentTarget))
    try {
      entrar(await autenticar(body))
    } catch (error) {
      setErro(error.message)
    } finally {
      setBusy(false)
    }
  }
  return <main className="login">
    <section className="login-brand">
      <Marca />
      <div className="login-title"><div className="hero-icon"><Icon name="box" size={92} /></div><h1>Gestão de<br />encomendas</h1><p>Recebimento, armazenamento e retirada na portaria do condomínio.</p></div>
    </section>
    <section className="login-form">
      <div><h2>Acesse sua conta</h2><p>Entre para acompanhar as encomendas.</p>
        <form onSubmit={submit}>
          <label>Usuário<input name="username" autoComplete="username" required /></label>
          <label>Senha<input name="password" type="password" autoComplete="current-password" required /></label>
          {erro && <p className="error" role="alert">{erro}</p>}
          <button className="primary" disabled={busy}>{busy ? 'Entrando…' : 'Entrar'} <Icon name="arrow" size={17} /></button>
        </form>
        {import.meta.env.VITE_DEMO === 'true' && <div className="demo"><strong>Contas de demonstração</strong><p>portaria, morador, paulo ou admin</p></div>}
      </div>
    </section>
  </main>
}
