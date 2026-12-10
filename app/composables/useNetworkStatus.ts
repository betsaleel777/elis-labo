import { Network } from '@capacitor/network'

// Hors de la fonction : une seule valeur partagée par toute l'application
const isOnline = ref(true)
let started = false

async function start() {
  await Network.addListener('networkStatusChange', (status) => {
    isOnline.value = status.connected
  })
  const status = await Network.getStatus()
  isOnline.value = status.connected
}

export function useNetworkStatus() {
  if (!started) {
    started = true
    start()
  }
  return { isOnline: readonly(isOnline) }
}
