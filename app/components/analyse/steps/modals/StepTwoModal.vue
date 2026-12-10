<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';

defineProps<{ isOpen?: boolean }>()

const emit = defineEmits<{
  dismiss: []
  validate: []
  previous: []
  error: [hasError: boolean]
}>()
const { stepTwoSchema, state } = useAnalyseRequestForm()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

// Le formulaire est démonté à la fermeture : ni le montage ni le démontage ne doivent changer la couleur.
watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined)
    emit('error', count > 0)
})

const onNext = async () => {
  if (await form.value?.validate({ silent: true })) emit('validate')
}

const samplePoints = [{ label: 'Point de prélèvement A', value: 'point-a' }, { label: 'Point de prélèvement B', value: 'point-b' }]
const sampleConditions = [{ label: 'Bon état', value: 'bon-etat' }, { label: 'Dégradé', value: 'degrade' }, { label: 'Congelé', value: 'congele' }]
const containers = [{ label: 'Flacon 100 ml', value: 'flacon-100' }, { label: 'Flacon 500 ml', value: 'flacon-500' }, { label: 'Sachet stérile', value: 'sachet-sterile' }]
const preservations = [{ label: 'Aucune', value: 'aucune' }, { label: 'Réfrigération 4 °C', value: 'refrigeration' }, { label: 'Congélation -20 °C', value: 'congelation' }]
const storagePersons = [{ label: 'Technicien A', value: 'tech-a' }, { label: 'Technicien B', value: 'tech-b' }]
const storageLocations = [{ label: 'Chambre froide 1', value: 'chambre-1' }, { label: 'Chambre froide 2', value: 'chambre-2' }, { label: 'Étagère A', value: 'etagere-a' }]

watch(() => state.value.samplePointUid, uid => state.value.samplePointLabel = samplePoints.find(p => p.value === uid)?.label)

const hasPreservation = computed(() => !!state.value.preservationUid && state.value.preservationUid !== 'aucune')

// Une date masquée ne doit pas être enregistrée.
watch(hasPreservation, visible => {
  if (!visible) state.value.preservationDate = undefined
})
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
          <span class="text-base font-semibold text-primary">Prélèvement et conservation</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepTwoSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="dateSampled" label="Date de prélèvement" required description="Date à laquelle l'échantillon a été prélevé.">
          <UInput v-model="state.dateSampled" type="date" class="w-full" />
        </UFormField>

        <UFormField name="samplePointUid" label="Sample Point" description="Lieu où l'échantillon a été prélevé.">
          <USelectMenu :portal="false" v-model="state.samplePointUid" value-key="value" :items="samplePoints" placeholder="Choisir un point" class="w-full" />
        </UFormField>

        <UFormField name="environmentalConditions" label="Conditions environnementales"
          description="Conditions environnementales lors du prélèvement.">
          <UInput v-model="state.environmentalConditions" type="text" placeholder="Température, météo, …" class="w-full" />
        </UFormField>

        <UFormField name="sampleConditionUid" label="Sample Condition" description="État de l'échantillon.">
          <USelectMenu :portal="false" v-model="state.sampleConditionUid" value-key="value" :items="sampleConditions" placeholder="Choisir un état" class="w-full" />
        </UFormField>

        <UFormField name="containerUid" label="Container" description="Sélectionner un contenant pour cet échantillon.">
          <USelectMenu :portal="false" v-model="state.containerUid" value-key="value" :items="containers" placeholder="Choisir un contenant" class="w-full" />
        </UFormField>

        <UFormField name="preservationUid" label="Preservation" description="Sélectionner la préservation nécessaire pour cet échantillon.">
          <USelectMenu :portal="false" v-model="state.preservationUid" value-key="value" :items="preservations" placeholder="Choisir une préservation" class="w-full" />
        </UFormField>

        <UFormField v-show="hasPreservation" name="preservationDate" label="Date de conservation" description="Date de conservation de l'échantillon.">
          <UInput v-model="state.preservationDate" type="date" class="w-full" />
        </UFormField>

        <UFormField name="storedByUid" label="Personne ayant stocké" description="Personne ayant conservé l'échantillon.">
          <USelectMenu :portal="false" v-model="state.storedByUid" value-key="value" :items="storagePersons" placeholder="Choisir une personne" class="w-full" />
        </UFormField>

        <UFormField name="storageLocationUid" label="Storage Location" description="Lieu où l'échantillon est conservé.">
          <USelectMenu :portal="false" v-model="state.storageLocationUid" value-key="value" :items="storageLocations" placeholder="Choisir un emplacement" class="w-full" />
        </UFormField>
      </UForm>
    </ion-content>

    <ion-footer class="ion-no-border">
      <ion-toolbar>
        <div class="flex gap-2 px-4 pb-2">
          <UButton label="Précédent" color="neutral" variant="subtle" block @click="emit('previous')" />
          <UButton label="Suivant" color="primary" block :disabled="hasErrors" @click="onNext" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
