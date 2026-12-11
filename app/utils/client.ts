import type { ClientErrorCode } from '~/types/client'

/** Message affiché selon le code renvoyé par ClientPlugin.fetchList (voir ClientPlugin.kt). */
const clientErrorMessages: Record<ClientErrorCode, string> = {
  OFFLINE: "Aucune connexion réseau. Vous pourrez les récupérer depuis « Mettre à jour les données ».",
  UNAUTHORIZED: "Identifiants refusés par le serveur. Reconnectez-vous.",
  INVALID_URL: "Adresse du serveur invalide. Vérifiez le domaine et le site.",
  INVALID_RESPONSE: "Réponse inattendue du serveur. Réessayez plus tard.",
  SERVER_ERROR: "Le serveur a rencontré une erreur. Réessayez plus tard.",
}

/**
 * useAsyncData passe l'erreur dans le createError de h3, qui reconstruit un
 * H3Error et ne recopie que message, stack, data et statusCode : `code` est
 * perdu. L'erreur d'origine survit en revanche dans `cause`, d'où le double essai.
 */
const clientErrorMessage = (error: unknown): string => {
  const source = error as { code?: string, cause?: { code?: string } } | null
  const code = source?.code ?? source?.cause?.code
  if (code && code in clientErrorMessages) {
    return clientErrorMessages[code as ClientErrorCode]
  }
  return "Les données n'ont pas pu être téléchargées. Réessayez."
}

export { clientErrorMessages, clientErrorMessage }
