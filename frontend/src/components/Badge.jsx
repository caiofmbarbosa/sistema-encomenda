import React from 'react'
import { estados } from '../domain/encomendas'

export default function Badge({ estado }) {
  return <span className={'badge badge-' + estado}>{estados[estado]}</span>
}
