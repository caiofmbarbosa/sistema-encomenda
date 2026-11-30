import React, { useState, useEffect } from 'react'
import Login from './pages/Login'
import Painel from './pages/Painel'
import { restaurarSessao, encerrarSessao } from './services/api'

export default function App() {
  const [user, setUser] = useState(null)
  const [carregando, setCarregando] = useState(true)
  useEffect(() => {
    restaurarSessao().then(setUser).catch(() => encerrarSessao()).finally(() => setCarregando(false))
  }, [])
  if (carregando) return <main className="loading">Carregando…</main>
  return user ? <Painel user={user} sair={() => { encerrarSessao(); setUser(null) }} /> : <Login entrar={setUser} />
}
