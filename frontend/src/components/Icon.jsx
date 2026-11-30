import React from 'react'

export default function Icon({ name, size = 20 }) {
  const paths = {
    box: 'M12 22 3 17V7l9-5 9 5v10l-9 5ZM3 7l9 5 9-5M12 12v10M7.5 4.5l9 5',
    grid: 'M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h7v7h-7z',
    bell: 'M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9M10 21h4',
    history: 'M3 12a9 9 0 1 0 3-7M3 4v5h5m4-2v5l3 2',
    arrow: 'M5 12h14m-6-6 6 6-6 6', plus: 'M12 5v14M5 12h14',
    search: 'm21 21-4.4-4.4M19 11a8 8 0 1 1-16 0 8 8 0 0 1 16 0Z',
    check: 'm5 12 4 4L19 6', logout: 'M10 17l5-5-5-5m5 5H3m10-9h7v18h-7',
  }
  return <svg aria-hidden="true" width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.65" strokeLinecap="round" strokeLinejoin="round"><path d={paths[name]} /></svg>
}
