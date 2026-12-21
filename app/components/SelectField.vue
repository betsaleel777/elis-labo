<script setup lang="ts" generic="T extends SelectValue">
import { useSelectModal, type SelectOption, type SelectValue } from '~/composables/useSelectModal'

/** Sélection unique : la valeur du modèle est la valeur de l'option, l'input n'affiche que le libellé. */
const props = defineProps<{
  modelValue?: T
  items: SelectOption<T>[]
  title?: string
  placeholder?: string
  /** Faux sur un champ requis : la modale n'offre alors pas de ligne « Aucun ». */
  clearable?: boolean
  id?: string
  name?: string
  disabled?: boolean
}>()

const emit = defineEmits<{ 'update:modelValue': [value: T | undefined] }>()

// Branche le champ sur son UFormField : anneau rouge en erreur et validation
// redéclenchée comme avec un input Nuxt UI. `props` brut, jamais un proxy.
const { id, color, highlight, disabled, emitFormChange, emitFormBlur } = useFormField(props)

const { open } = useSelectModal()

const displayed = computed(() => props.items.find(item => item.value === props.modelValue)?.label ?? '')

const openModal = () => {
  if (disabled.value) return

  open({
    title: props.title,
    items: props.items,
    multiple: false,
    clearable: props.clearable ?? true,
    value: props.modelValue,
    onSelect: (value) => {
      emit('update:modelValue', value as T | undefined)
      emitFormChange()
    },
    onClose: emitFormBlur,
  })
}
</script>

<template>
  <!--
    Le clic est porté par le conteneur, et l'UInput est neutralisé au pointeur :
    `inheritAttrs: false` sur UInput ferait tomber un @click sur l'<input> seul,
    donc pas sur le chevron. Conséquence utile : l'input ne peut plus prendre le
    focus, donc le clavier logiciel Android ne monte jamais — `readonly` et
    `inputmode="none"` restent en ceinture et bretelles.
  -->
  <div class="w-full cursor-pointer" @click="openModal">
    <UInput :model-value="displayed" :id="id" :name="name" :color="color" :highlight="highlight"
      :disabled="disabled" :placeholder="placeholder" readonly inputmode="none" size="xl"
      class="w-full pointer-events-none">
      <template #trailing>
        <ion-icon :icon="ioniconsChevronDownOutline" class="text-dimmed" />
      </template>
    </UInput>
  </div>
</template>

<style scoped></style>
