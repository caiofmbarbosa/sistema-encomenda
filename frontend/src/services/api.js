const CHAVE_TOKEN = 'portaria.accessToken'

export async function api(path, options = {}) {
  const token = sessionStorage.getItem(CHAVE_TOKEN)
  const headers = new Headers(options.headers)
  if (token && path !== '/login') headers.set('Authorization', 'Bearer ' + token)
  if (options.body) headers.set('Content-Type', 'application/json')
  const response = await fetch('/api' + path, { ...options, headers })
  if (!response.ok) {
    const body = await response.json().catch(() => ({}))
    const error = new Error(body.mensagem || ({
      401: 'Confira suas credenciais ou entre novamente.',
      403: 'Seu perfil não tem permissão para esta operação.',
      404: 'Registro não encontrado.'
    }[response.status]) || 'Não foi possível concluir a operação.')
    error.status = response.status
    throw error
  }
  return response.status === 204 ? null : response.json()
}

export function post(path, body) {
  return api(path, { method: 'POST', body: JSON.stringify(body) })
}

export async function autenticar(credenciais) {
  const { accessToken, usuario } = await post('/login', credenciais)
  sessionStorage.setItem(CHAVE_TOKEN, accessToken)
  return usuario
}

export async function restaurarSessao() {
  return sessionStorage.getItem(CHAVE_TOKEN) ? api('/sessao') : null
}

export function encerrarSessao() {
  sessionStorage.removeItem(CHAVE_TOKEN)
}