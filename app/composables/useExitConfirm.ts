import { App } from '@capacitor/app'

/*
 * Priorité du handler de retour natif. Au-dessus de celui du routeur Ionic (0),
 * qui ferait un `history.go(-1)`, et en dessous des overlays (100) : une modale
 * ouverte se ferme donc d'abord, et un second appui annule l'alerte de sortie.
 */
const EXIT_BACK_BUTTON_PRIORITY = 10

/**
 * Retour natif Android sur une page racine : il n'y a nulle part où revenir, on
 * demande confirmation avant de fermer l'application.
 *
 * À appeler depuis le `setup` de la page elle-même : les hooks de cycle de vie
 * Ionic ne se déclenchent que sur le composant qui porte l'`ion-page`.
 */
export function useExitConfirm() {
  const { t } = useI18n()

  const isOpen = ref(false)

  const buttons = computed(() => [
    { text: t('common.cancel'), role: 'cancel' },
    {
      text: t('app.exitConfirm'),
      role: 'confirm',
      // `exitApp` rejette hors de la WebView Android (`pnpm dev`) : on absorbe.
      handler: () => void App.exitApp().catch(() => {}),
    },
  ])

  /*
   * `useBackButton` ne se désinscrit pas tout seul et `ion-router-outlet` garde
   * la page montée après navigation : sans ce couple enter/leave, le handler
   * resterait actif ailleurs et le retour natif y proposerait de quitter.
   */
  let unregister: (() => void) | undefined

  onIonViewDidEnter(() => {
    unregister = useBackButton(EXIT_BACK_BUTTON_PRIORITY, () => isOpen.value = true).unregister
  })

  onIonViewWillLeave(() => {
    unregister?.()
    unregister = undefined
    isOpen.value = false
  })

  return { isOpen, buttons }
}
