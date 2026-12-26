<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';

defineProps<{ isOpen?: boolean }>()

const emit = defineEmits<{
  dismiss: []
  complete: []
  previous: []
  error: [hasError: boolean]
}>()
const { stepFourSchema, state } = useAnalyseRequestForm()
const { t } = useI18n()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined) emit('error', count > 0)
})

const onComplete = async () => {
  if (await form.value?.validate({ silent: true })) emit('complete')
}

const priorities = computed(() => [
  { label: t('priority.veryHigh'), value: 1 },
  { label: t('priority.high'), value: 2 },
  { label: t('priority.normal'), value: 3 },
  { label: t('priority.low'), value: 4 },
  { label: t('priority.veryLow'), value: 5 }
])
</script>

<template>
  <ion-modal :is-open="isOpen" @did-dismiss="emit('dismiss')">
    <ion-header class="ion-no-border">
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-button @click="emit('dismiss')">
            <ion-icon slot="icon-only" :icon="ioniconsClose" />
          </ion-button>
        </ion-buttons>
        <ion-title>
          <span class="text-base font-semibold text-primary">{{ t('steps.references.title') }}</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepFourSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="clientOrderNumber" :label="t('fields.clientOrderNumber.label')"
          :description="t('fields.clientOrderNumber.description')">
          <UInput v-model="state.clientOrderNumber" type="text" :placeholder="t('fields.clientOrderNumber.placeholder')" class="w-full" />
        </UFormField>

        <UFormField name="clientReference" :label="t('fields.clientReference.label')" :description="t('fields.clientReference.description')">
          <UInput v-model="state.clientReference" type="text" :placeholder="t('fields.clientReference.placeholder')" class="w-full" />
        </UFormField>

        <UFormField name="priority" :label="t('fields.priority.label')">
          <SelectField v-model="state.priority" :items="priorities" :title="t('fields.priority.label')"
            :placeholder="t('fields.priority.placeholder')" :clearable="false" />
        </UFormField>

        <UFormField name="remarks" :label="t('fields.remarks.label')" :description="t('fields.remarks.description')">
          <UTextarea v-model="state.remarks" :rows="4" :placeholder="t('fields.remarks.placeholder')" class="w-full" />
        </UFormField>

        <UFormField name="excludeFromInvoice">
          <UCheckbox v-model="state.excludeFromInvoice" :label="t('fields.excludeFromInvoice.label')"
            :description="t('fields.excludeFromInvoice.description')" />
        </UFormField>

        <UFormField name="internalUse">
          <UCheckbox v-model="state.internalUse" :label="t('fields.internalUse.label')"
            :description="t('fields.internalUse.description')" />
        </UFormField>
      </UForm>
    </ion-content>

    <ion-footer class="ion-no-border">
      <ion-toolbar>
        <div class="flex gap-2 px-4 pb-2">
          <UButton :label="t('common.previous')" color="neutral" variant="subtle" block @click="emit('previous')" />
          <UButton :label="t('common.finish')" color="primary" block :disabled="hasErrors" @click="onComplete" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
