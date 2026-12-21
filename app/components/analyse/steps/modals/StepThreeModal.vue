<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';
import { useAnalysisProfiles } from '~/composables/useAnalysisProfiles';
import { useAnalysisSpecifications } from '~/composables/useAnalysisSpecifications';

const props = defineProps<{ isOpen?: boolean }>()

const emit = defineEmits<{
  dismiss: []
  validate: []
  previous: []
  error: [hasError: boolean]
}>()
const { stepThreeSchema, state } = useAnalyseRequestForm()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

// Le formulaire est démonté à la fermeture : ni le montage ni le démontage ne doivent changer la couleur.
watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined)
    emit('error', count > 0)
})

// La règle porte sur trois champs : choisir un modèle ou un profil doit aussi lever l'erreur.
watch(() => [state.value.analysisServiceUids, state.value.sampleTemplateUid, state.value.analysisProfileUids], () => {
  if (hasErrors.value) form.value?.validate({ name: 'analysisServiceUids', silent: true })
}, { deep: true })

const onNext = async () => {
  if (await form.value?.validate({ silent: true })) emit('validate')
}

/** Analyses de laboratoire : liste plate, la catégorie est reprise dans le libellé. */
const labAnalyses = [
  { label: 'Microbiologie — Dénombrement total', value: 'denombrement-total' },
  { label: 'Microbiologie — Escherichia coli', value: 'e-coli' },
  { label: 'Microbiologie — Salmonella', value: 'salmonella' },
  { label: 'Physico-chimie — pH', value: 'ph' },
  { label: 'Physico-chimie — Conductivité', value: 'conductivite' },
  { label: 'Physico-chimie — Turbidité', value: 'turbidite' },
  { label: 'Métaux lourds — Plomb', value: 'plomb' },
  { label: 'Métaux lourds — Mercure', value: 'mercure' },
  { label: 'Métaux lourds — Cadmium', value: 'cadmium' }
]

const sampleTemplates = [{ label: 'Modèle eau potable', value: 'eau-potable' }, { label: 'Modèle eau usée', value: 'eau-usee' }, { label: 'Modèle alimentaire', value: 'alimentaire' }]
const publicationSpecifications = [{ label: 'Spécification de rapport A', value: 'rapport-a' }, { label: 'Spécification de rapport B', value: 'rapport-b' }]

const { getList: getListAnalysisSpecification } = useAnalysisSpecifications()
const { getList: getListAnalysisProfile } = useAnalysisProfiles()

const analysisSpecifications = computed(() =>
  getListAnalysisSpecification.data.value.map(s => ({ label: s.title, value: s.uid })))
const analysisProfiles = computed(() =>
  getListAnalysisProfile.data.value.map(p => ({ label: p.title, value: p.uid })))


watch(() => props.isOpen, open => {
  if (open) {
    getListAnalysisSpecification.execute()
    getListAnalysisProfile.execute()
  }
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
          <span class="text-base font-semibold text-primary">Analyses</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepThreeSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="analysisServiceUids" label="Analyses de laboratoire"
          description="Sélectionner les analyses à réaliser." required>
          <MultiSelectField v-model="state.analysisServiceUids" :items="labAnalyses" title="Analyses de laboratoire" placeholder="Choisir des analyses" />
        </UFormField>

        <UFormField name="sampleTemplateUid" label="Sample Template" description="Sélectionner un modèle d'analyse pour cet échantillon.">
          <SelectField v-model="state.sampleTemplateUid" :items="sampleTemplates" title="Sample Template" placeholder="Choisir un modèle" />
        </UFormField>

        <UFormField name="analysisProfileUids" label="Analysis Profiles" description="Sélectionner des profils d'analyse pour cet échantillon.">
          <MultiSelectField v-model="state.analysisProfileUids" :items="analysisProfiles" title="Analysis Profiles" placeholder="Choisir des profils" />
        </UFormField>

        <UFormField name="analysisSpecificationUid" label="Analysis Specification"
          description="Sélectionner une spécification d'analyse pour cet échantillon.">
          <SelectField v-model="state.analysisSpecificationUid" :items="analysisSpecifications" title="Analysis Specification" placeholder="Choisir une spécification" />
        </UFormField>

        <UFormField name="publicationSpecificationUid" label="Publication Specification"
          description="Spécification d'analyse à utiliser dans le rapport de publication.">
          <SelectField v-model="state.publicationSpecificationUid" :items="analysisSpecifications" title="Publication Specification" placeholder="Choisir une spécification" />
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
