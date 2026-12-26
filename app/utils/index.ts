const statusConfig = {
  neutral: {
    card: 'bg-elevated/50 ring-default hover:bg-elevated',
    ripple: 'text-dimmed',
    badge: 'bg-default text-muted ring-default',
    marker: 'bg-default text-muted ring-default',
    line: 'bg-accented',
    icon: 'text-muted',
    title: 'text-highlighted',
    description: 'text-muted'
  },
  success: {
    card: 'bg-success/10 ring-success/40 hover:bg-success/15',
    ripple: 'text-success',
    badge: 'bg-success/15 text-success ring-success/30',
    marker: 'bg-success text-inverted ring-success/40',
    line: 'bg-success/40',
    icon: 'text-success',
    title: 'text-success',
    description: 'text-success/80'
  },
  error: {
    card: 'bg-error/10 ring-error/40 hover:bg-error/15',
    ripple: 'text-error',
    badge: 'bg-error/15 text-error ring-error/30',
    marker: 'bg-error text-inverted ring-error/40',
    line: 'bg-error/40',
    icon: 'text-error',
    title: 'text-error',
    description: 'text-error/80'
  }
} as const

/** Couleur du badge selon le `status` de synchronisation renvoyé par Kotlin. Le libellé vient de `syncStatus.*`. */
const syncStatusBadge = {
  PENDING: { color: 'warning' },
  SYNCED: { color: 'success' },
  FAIL: { color: 'error' }
} as const

export { statusConfig, syncStatusBadge }
