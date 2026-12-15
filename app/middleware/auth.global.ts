import { AuthNative } from '~/native'

/** Routes atteignables sans session. */
const publicRoutes = ['/login']

/**
 * Redirige vers /login tant qu'aucune session n'existe sur l'appareil.
 */
export default defineNuxtRouteMiddleware(async (to) => {
  if (publicRoutes.includes(to.path)) return

  try {
    const { loggedIn } = await AuthNative.getState()
    if (!loggedIn) return navigateTo('/login', { replace: true })
  } catch {
    // Hors WebView (pnpm dev), le pont rejette : pas de session.
    return navigateTo('/login', { replace: true })
  }
})
