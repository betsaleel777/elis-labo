<script setup lang="ts">
import { useSelectModal, type SelectOption, type SelectValue } from '~/composables/useSelectModal'

/*
 * Instance unique, montée dans app.vue, donc en dehors des modales d'étape :
 * l'empilement est géré par le gestionnaire d'overlays d'Ionic, et le
 * `ion-content` se redimensionne avec le clavier — la recherche reste dans
 * l'en-tête au lieu de passer derrière, comme le faisait le popover.
 */
const { isOpen, request, close } = useSelectModal()
const { t } = useI18n()

const query = ref('')
/** Miroir local de la sélection : la valeur du champ appelant n'est pas relue après coup. */
const selected = ref<SelectValue[]>([])

watch(request, (req) => {
  if (!req) return selected.value = []
  selected.value = Array.isArray(req.value) ? [...req.value] : req.value !== undefined ? [req.value] : []
})

// Recherche sur le libellé seul, insensible à la casse et aux accents :
// « denombrement » doit trouver « Dénombrement ».
const normalize = (value: string) => value.toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '')

const filtered = computed(() => {
  const items = request.value?.items ?? []
  const search = normalize(query.value.trim())
  return search ? items.filter(item => normalize(item.label).includes(search)) : items
})

const showClearRow = computed(() => !!request.value?.clearable && selected.value.length > 0)

const isSelected = (option: SelectOption) => selected.value.includes(option.value)

const select = (option: SelectOption) => {
  if (!request.value) return

  // Multiple : chaque coche s'applique immédiatement, « Confirmer » ne fait que fermer.
  if (request.value.multiple) {
    selected.value = isSelected(option)
      ? selected.value.filter(value => value !== option.value)
      : [...selected.value, option.value]
    return request.value.onSelect([...selected.value])
  }

  selected.value = [option.value]
  request.value.onSelect(option.value)
  close()
}

const clear = () => {
  if (!request.value) return
  selected.value = []
  request.value.onSelect(request.value.multiple ? [] : undefined)
  close()
}

// Fermeture par « Confirmer », par la croix ou par le bouton retour Android :
// tout passe par did-dismiss, donc le nettoyage tient en un seul endroit.
const onDismiss = () => {
  isOpen.value = false
  query.value = ''
  request.value?.onClose?.()
  request.value = null
}
</script>

<template>
  <ion-modal :is-open="isOpen" @did-dismiss="onDismiss">
    <ion-header class="ion-no-border">
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-button @click="close()">
            <ion-icon slot="icon-only" :icon="ioniconsClose" />
          </ion-button>
        </ion-buttons>
        <ion-title>
          <span class="text-base font-semibold text-primary">{{ request?.title }}</span>
        </ion-title>
      </ion-toolbar>

      <ion-toolbar>
        <div class="px-4 pb-2">
          <UInput v-model="query" size="xl" class="w-full" :placeholder="t('common.search')">
            <template #leading>
              <ion-icon :icon="ioniconsSearchOutline" />
            </template>
          </UInput>
        </div>
      </ion-toolbar>
    </ion-header>

    <ion-content>
      <button v-if="showClearRow" type="button"
        class="ion-activatable relative flex min-h-12 w-full items-center gap-3 border-b border-default px-4 py-3 text-left text-muted"
        @click="clear()">
        <span class="flex-1">{{ t('common.none') }}</span>
        <ion-ripple-effect />
      </button>

      <button v-for="option in filtered" :key="String(option.value)" type="button"
        class="ion-activatable relative flex min-h-12 w-full items-center gap-3 border-b border-default px-4 py-3 text-left"
        @click="select(option)">
        <span class="flex-1">{{ option.label }}</span>
        <ion-icon v-if="isSelected(option)" :icon="ioniconsCheckmarkOutline" class="shrink-0 text-lg text-primary" />
        <ion-ripple-effect />
      </button>

      <p v-if="!filtered.length" class="p-8 text-center text-muted">
        {{ query ? t('common.noResults') : t('common.noOptions') }}
      </p>
    </ion-content>

    <ion-footer v-if="request?.multiple" class="ion-no-border">
      <ion-toolbar>
        <div class="px-4 pb-2">
          <UButton :label="t('common.confirm')" color="primary" block @click="close()" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
