<script setup lang="ts" generic="T extends SelectValue">
import { useSelectModal, type SelectOption, type SelectValue } from '~/composables/useSelectModal'

/** Sélection multiple : la valeur du modèle est un tableau de valeurs d'options. */
const props = defineProps<{
  modelValue?: T[]
  items: SelectOption<T>[]
  title?: string
  placeholder?: string
  clearable?: boolean
  /** Nombre de libellés affichés avant de basculer sur un compteur « +n ». */
  maxLabels?: number
  id?: string
  name?: string
  disabled?: boolean
}>()

const emit = defineEmits<{ 'update:modelValue': [value: T[]] }>()

const { id, color, highlight, disabled, emitFormChange, emitFormBlur } = useFormField(props)

const { open } = useSelectModal()

// « Dupont, Martin +3 » : les premiers libellés, puis le reste en compteur.
const displayed = computed(() => {
  const labels = (props.modelValue ?? [])
    .map(value => props.items.find(item => item.value === value)?.label)
    .filter((label): label is string => !!label)

  const max = props.maxLabels ?? 2
  const rest = labels.length - max
  return rest > 0 ? `${labels.slice(0, max).join(', ')} +${rest}` : labels.join(', ')
})

const openModal = () => {
  if (disabled.value) return

  open({
    title: props.title,
    items: props.items,
    multiple: true,
    clearable: props.clearable ?? true,
    value: props.modelValue,
    onSelect: (value) => {
      emit('update:modelValue', (value ?? []) as T[])
      emitFormChange()
    },
    onClose: emitFormBlur,
  })
}
</script>

<template>
  <!-- Même montage que SelectField : clic sur le conteneur, input neutralisé au pointeur. -->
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
