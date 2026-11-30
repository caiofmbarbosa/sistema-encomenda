export const estados = {
  AGUARDANDO_RETIRADA: 'Aguardando retirada', RETIRADA: 'Retirada',
  DEVOLVIDA: 'Devolvida', CANCELADA: 'Cancelada'
}
export const eventos = { ...estados, RECEBIMENTO: 'Recebimento registrado', NOTIFICACAO: 'Notificação interna gerada' }
export const perfis = { PORTARIA: 'Portaria', ADMIN: 'Administração', MORADOR: 'Morador' }
export const codigo = id => 'ENC-' + String(id).padStart(6, '0')
const local = 'America/Fortaleza'
export const data = value => new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short', timeZone: local }).format(new Date(value))
const chaveDia = value => new Intl.DateTimeFormat('sv-SE', { timeZone: local }).format(new Date(value))
export const hoje = value => value && chaveDia(value) === chaveDia(Date.now())
export const mes = value => value && chaveDia(value).slice(0, 7) === chaveDia(Date.now()).slice(0, 7)
export const normalizar = value => value.toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '')
