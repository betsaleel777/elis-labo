import { AuthNative } from '~/native'
import type { UserProfile } from '~/types/auth'

// Hors de la fonction : une seule valeur partagée par toute l'application
const profile = ref<UserProfile | null>(null)
const loggedIn = ref(false)
const firstConnexion = ref(false)
let started = false

/**
 * Lecture locale, sans réseau (voir AuthPlugin.getState / AuthRepository.currentState).
 * En dehors de la WebView Android (pnpm dev), l'appel rejette : on considère alors
 * qu'il n'y a pas de session plutôt que de laisser une erreur remonter.
 */
async function refreshAuth() {
  try {
    const state = await AuthNative.getState()
    loggedIn.value = state.loggedIn
    profile.value = state.profile ?? null
    firstConnexion.value = state.firstConnexion
  } catch {
    loggedIn.value = false
    profile.value = null
    firstConnexion.value = false
  }
}

/**
 * Efface identifiants et profil de l'appareil, puis l'état partagé.
 * Laisse remonter un éventuel rejet : l'appelant décide quoi afficher.
 */
async function logout() {
  await AuthNative.logout()
  loggedIn.value = false
  profile.value = null
  firstConnexion.value = false
}

export function useAuthState() {
  if (!started) {
    started = true
    refreshAuth()
  }
  return {
    profile: readonly(profile),
    loggedIn: readonly(loggedIn),
    firstConnexion: readonly(firstConnexion),
    refreshAuth,
    logout,
  }
}
