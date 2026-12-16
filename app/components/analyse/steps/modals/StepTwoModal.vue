<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';
import { useLabContacts } from '~/composables/useLabContacts';
import { useSampleConditions } from '~/composables/useSampleConditions';
import { useSamplePreservations } from '~/composables/useSamplePreservations';
import { useSampleTypes } from '~/composables/useSampleTypes';
import { useSamplingDeviations } from '~/composables/useSamplingDeviations';
import { useStorageLocations } from '~/composables/useStorageLocations';

const props = defineProps<{ isOpen?: boolean }>()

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

const { getList: getListSampleType } = useSampleTypes()
const { getList: getListPreservation } = useSamplePreservations()
const { getList: getListStorageLocation } = useStorageLocations()
const { getList: getListSampleCondition } = useSampleConditions()
const { getList: getListSamplingDeviation } = useSamplingDeviations()
const { getList: getListLabContact } = useLabContacts()

const sampleTypes = computed(() => getListSampleType.data.value.map(t => ({ label: t.title, value: t.uid })))
const preservations = computed(() => getListPreservation.data.value.map(p => ({ label: p.title, value: p.uid })))
const storageLocations = computed(() => getListStorageLocation.data.value.map(l => ({ label: l.title, value: l.uid })))
const sampleConditions = computed(() => getListSampleCondition.data.value.map(c => ({ label: c.title, value: c.uid })))
const samplingDeviations = computed(() => getListSamplingDeviation.data.value.map(d => ({ label: d.title, value: d.uid })))
const storagePersons = computed(() => getListLabContact.data.value.map(c => ({ label: c.title, value: c.uid })))
const samplePoints = [{ label: 'Point de prélèvement A', value: 'point-a' }, { label: 'Point de prélèvement B', value: 'point-b' }]
const containers = [{ label: 'Flacon 100 ml', value: 'flacon-100' }, { label: 'Flacon 500 ml', value: 'flacon-500' }, { label: 'Sachet stérile', value: 'sachet-sterile' }]

watch(() => state.value.sampleTypeUid, uid => state.value.sampleTypeLabel = sampleTypes.value.find(t => t.value === uid)?.label)
watch(() => state.value.samplePointUid, uid => state.value.samplePointLabel = samplePoints.find(p => p.value === uid)?.label)

// La modale reste montée : on relit à l'ouverture, ce qui prend en compte un
// téléchargement survenu entre-temps. C'est une lecture SQLite, immédiate.
watch(() => props.isOpen, open => {
  if (open) {
    getListSampleType.execute()
    getListPreservation.execute()
    getListStorageLocation.execute()
    getListSampleCondition.execute()
    getListSamplingDeviation.execute()
    getListLabContact.execute()
  }
})

// Les préservations viennent maintenant du labo : il n'y a plus d'entrée « Aucune »,
// l'absence de préservation s'exprime par un menu laissé vide.
const hasPreservation = computed(() => !!state.value.preservationUid)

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

        <UFormField name="sampleTypeUid" label="Sample Type" required description="Nature de l'échantillon prélevé.">
          <USelectMenu :portal="false" v-model="state.sampleTypeUid" value-key="value" :items="sampleTypes" placeholder="Choisir un type" class="w-full" />
        </UFormField>

        <UFormField name="samplePointUid" label="Sample Point" description="Lieu où l'échantillon a été prélevé.">
          <USelectMenu :portal="false" v-model="state.samplePointUid" value-key="value" :items="samplePoints" placeholder="Choisir un point" class="w-full" />
        </UFormField>

        <UFormField name="samplingDeviationUid" label="Sampling Deviation"
          description="Écart constaté par rapport au protocole de prélèvement.">
          <USelectMenu :portal="false" v-model="state.samplingDeviationUid" value-key="value" :items="samplingDeviations" placeholder="Choisir un écart" class="w-full" />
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
