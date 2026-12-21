<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';
import { useLabContacts } from '~/composables/useLabContacts';
import { useSampleConditions } from '~/composables/useSampleConditions';
import { useSampleContainers } from '~/composables/useSampleContainers';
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
const { getList: getListSampleContainer } = useSampleContainers()
const { getList: getListSamplingDeviation } = useSamplingDeviations()
const { getList: getListLabContact } = useLabContacts()

const sampleTypes = computed(() => getListSampleType.data.value.map(t => ({ label: t.title, value: t.uid })))
const preservations = computed(() => getListPreservation.data.value.map(p => ({ label: p.title, value: p.uid })))
const storageLocations = computed(() => getListStorageLocation.data.value.map(l => ({ label: l.title, value: l.uid })))
const sampleConditions = computed(() => getListSampleCondition.data.value.map(c => ({ label: c.title, value: c.uid })))
const samplingDeviations = computed(() => getListSamplingDeviation.data.value.map(d => ({ label: d.title, value: d.uid })))
const storagePersons = computed(() => getListLabContact.data.value.map(c => ({ label: c.title, value: c.uid })))
const containers = computed(() => getListSampleContainer.data.value.map(c => ({ label: c.title, value: c.uid })))
const samplePoints = [{ label: 'Point de prélèvement A', value: 'point-a' }, { label: 'Point de prélèvement B', value: 'point-b' }]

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
    getListSampleContainer.execute()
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
          <SelectField v-model="state.sampleTypeUid" :items="sampleTypes" title="Sample Type" placeholder="Choisir un type" :clearable="false" />
        </UFormField>

        <UFormField name="samplePointUid" label="Sample Point" description="Lieu où l'échantillon a été prélevé.">
          <SelectField v-model="state.samplePointUid" :items="samplePoints" title="Sample Point" placeholder="Choisir un point" />
        </UFormField>

        <UFormField name="samplingDeviationUid" label="Sampling Deviation"
          description="Écart constaté par rapport au protocole de prélèvement.">
          <SelectField v-model="state.samplingDeviationUid" :items="samplingDeviations" title="Sampling Deviation" placeholder="Choisir un écart" />
        </UFormField>

        <UFormField name="environmentalConditions" label="Conditions environnementales"
          description="Conditions environnementales lors du prélèvement.">
          <UInput v-model="state.environmentalConditions" type="text" placeholder="Température, météo, …" class="w-full" />
        </UFormField>

        <UFormField name="sampleConditionUid" label="Sample Condition" description="État de l'échantillon.">
          <SelectField v-model="state.sampleConditionUid" :items="sampleConditions" title="Sample Condition" placeholder="Choisir un état" />
        </UFormField>

        <UFormField name="containerUid" label="Container" description="Sélectionner un contenant pour cet échantillon.">
          <SelectField v-model="state.containerUid" :items="containers" title="Container" placeholder="Choisir un contenant" />
        </UFormField>

        <UFormField name="preservationUid" label="Preservation" description="Sélectionner la préservation nécessaire pour cet échantillon.">
          <SelectField v-model="state.preservationUid" :items="preservations" title="Preservation" placeholder="Choisir une préservation" />
        </UFormField>

        <UFormField v-show="hasPreservation" name="preservationDate" label="Date de conservation" description="Date de conservation de l'échantillon.">
          <UInput v-model="state.preservationDate" type="date" class="w-full" />
        </UFormField>

        <UFormField name="storedByUid" label="Personne ayant stocké" description="Personne ayant conservé l'échantillon.">
          <SelectField v-model="state.storedByUid" :items="storagePersons" title="Personne ayant stocké" placeholder="Choisir une personne" />
        </UFormField>

        <UFormField name="storageLocationUid" label="Storage Location" description="Lieu où l'échantillon est conservé.">
          <SelectField v-model="state.storageLocationUid" :items="storageLocations" title="Storage Location" placeholder="Choisir un emplacement" />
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
