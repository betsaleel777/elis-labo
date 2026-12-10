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
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined) emit('error', count > 0)
})

const onComplete = async () => {
  if (await form.value?.validate({ silent: true })) emit('complete')
}

const priorities = [
  { label: 'Très haute', value: 1 },
  { label: 'Haute', value: 2 },
  { label: 'Normale', value: 3 },
  { label: 'Basse', value: 4 },
  { label: 'Très basse', value: 5 }
]
const invoiceExclusions = [
  { label: 'Non', value: false },
  { label: 'Oui', value: true }
]
const batchSubGroups = [
  { label: 'Sous-groupe A', value: 'sous-groupe-a' },
  { label: 'Sous-groupe B', value: 'sous-groupe-b' }
]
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
          <span class="text-base font-semibold text-primary">Références et finalisation</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepFourSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="clientOrderNumber" label="Numéro de commande du client"
          description="Numéro de commande côté client pour cette demande.">
          <UInput v-model="state.clientOrderNumber" type="text" placeholder="Numéro de commande" class="w-full" />
        </UFormField>

        <UFormField name="clientReference" label="Référence client" description="Référence côté client pour cette demande.">
          <UInput v-model="state.clientReference" type="text" placeholder="Référence" class="w-full" />
        </UFormField>

        <UFormField name="priority" label="Priorité">
          <USelectMenu :portal="false" v-model="state.priority" value-key="value" :items="priorities" placeholder="Choisir une priorité" class="w-full" />
        </UFormField>

        <UFormField name="excludeFromInvoice" label="Exclus de la facture" description="Les analyses doivent-elles être exclues de la facture ?">
          <USelectMenu :portal="false" v-model="state.excludeFromInvoice" value-key="value" :items="invoiceExclusions" placeholder="Choisir une option" class="w-full" />
        </UFormField>

        <UFormField name="batchSubGroupUid" label="Batch Sub-group" description="Sous-groupe de lot assigné à cette demande.">
          <USelectMenu :portal="false" v-model="state.batchSubGroupUid" value-key="value" :items="batchSubGroups" placeholder="Choisir un sous-groupe" class="w-full" />
        </UFormField>

        <UFormField name="remarks" label="Remarques" description="Remarques et commentaires pour cette demande.">
          <UTextarea v-model="state.remarks" :rows="4" placeholder="Remarques…" class="w-full" />
        </UFormField>

        <UFormField name="internalUse">
          <UCheckbox v-model="state.internalUse" label="Usage interne"
            description="Réserve l'échantillon pour un usage interne: accessible uniquement par le personnel du laboratoire, non par les clients." />
        </UFormField>
      </UForm>
    </ion-content>

    <ion-footer class="ion-no-border">
      <ion-toolbar>
        <div class="flex gap-2 px-4 pb-2">
          <UButton label="Précédent" color="neutral" variant="subtle" block @click="emit('previous')" />
          <UButton label="Terminer" color="primary" block :disabled="hasErrors" @click="onComplete" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
