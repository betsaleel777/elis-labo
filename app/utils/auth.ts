import type { LoginErrorCode } from '~/types/auth'

/** Message affiché selon le code renvoyé par AuthPlugin.login (voir AuthPlugin.kt). */
const loginErrorMessages: Record<LoginErrorCode, string> = {
  INVALID_CREDENTIALS: "Nom d'utilisateur ou mot de passe incorrect.",
  INVALID_URL: "Adresse du serveur invalide. Vérifiez le domaine et le site.",
  OFFLINE: "Aucune connexion réseau. Vérifiez votre connexion et réessayez.",
  INVALID_RESPONSE: "Réponse inattendue du serveur. Réessayez plus tard.",
  SERVER_ERROR: "Le serveur a rencontré une erreur. Réessayez plus tard.",
}

const loginErrorMessage = (error: unknown): string => {
  const code = (error as { code?: string } | null)?.code
  if (code && code in loginErrorMessages) {
    return loginErrorMessages[code as LoginErrorCode]
  }
  return "Impossible de se connecter. Réessayez."
}

export { loginErrorMessages, loginErrorMessage }
