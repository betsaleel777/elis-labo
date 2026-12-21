/** Les valeurs ne sont pas toutes des uid : `priority` est un nombre, `excludeFromInvoice` un booléen. */
export type SelectValue = string | number | boolean

export interface SelectOption<T extends SelectValue = SelectValue> {
  label: string
  value: T
}

export interface SelectModalRequest {
  /** Titre affiché dans l'en-tête de la modale. */
  title?: string
  /** Les options sont poussées par le champ : la modale ne connaît aucune source de données. */
  items: SelectOption[]
  multiple: boolean
  /** Affiche une ligne « Aucun » quand une valeur est posée. Faux sur les champs requis. */
  clearable: boolean
  /** Valeur courante du champ, ou tableau de valeurs en multiple. */
  value: SelectValue | SelectValue[] | undefined
  onSelect: (value: SelectValue | SelectValue[] | undefined) => void
  onClose?: () => void
}

/*
 * État au niveau module plutôt que `useState` : la charge contient des callbacks,
 * qui n'ont rien à faire dans l'état Nuxt. `ssr: false`, donc pas de fuite entre requêtes.
 *
 * Une seule instance de `SelectModal` (montée dans app.vue) sert tous les champs.
 */
const isOpen = ref(false)
const request = ref<SelectModalRequest | null>(null)

export const useSelectModal = () => ({
  isOpen,
  request,
  open: (req: SelectModalRequest) => {
    request.value = req
    isOpen.value = true
  },
  close: () => {
    isOpen.value = false
  },
})
