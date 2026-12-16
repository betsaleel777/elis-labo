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

/** Champ select groupé : analyses de laboratoire regroupées par catégorie. */
const labAnalyses = [
  [
    { label: 'Microbiologie', type: 'label' as const },
    { label: 'Dénombrement total', value: 'denombrement-total' },
    { label: 'Escherichia coli', value: 'e-coli' },
    { label: 'Salmonella', value: 'salmonella' }
  ],
  [
    { label: 'Physico-chimie', type: 'label' as const },
    { label: 'pH', value: 'ph' },
    { label: 'Conductivité', value: 'conductivite' },
    { label: 'Turbidité', value: 'turbidite' }
  ],
  [
    { label: 'Métaux lourds', type: 'label' as const },
    { label: 'Plomb', value: 'plomb' },
    { label: 'Mercure', value: 'mercure' },
    { label: 'Cadmium', value: 'cadmium' }
  ]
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
          description="Sélectionner les analyses à réaliser, regroupées par catégorie." required>
          <USelectMenu :portal="false" v-model="state.analysisServiceUids" value-key="value" :items="labAnalyses" multiple placeholder="Choisir des analyses" class="w-full" />
        </UFormField>

        <UFormField name="sampleTemplateUid" label="Sample Template" description="Sélectionner un modèle d'analyse pour cet échantillon.">
          <USelectMenu :portal="false" v-model="state.sampleTemplateUid" value-key="value" :items="sampleTemplates" placeholder="Choisir un modèle" class="w-full" />
        </UFormField>

        <UFormField name="analysisProfileUids" label="Analysis Profiles" description="Sélectionner des profils d'analyse pour cet échantillon.">
          <USelectMenu :portal="false" v-model="state.analysisProfileUids" value-key="value" multiple :items="analysisProfiles" placeholder="Choisir des profils" class="w-full" />
        </UFormField>

        <UFormField name="analysisSpecificationUid" label="Analysis Specification"
          description="Sélectionner une spécification d'analyse pour cet échantillon.">
          <USelectMenu :portal="false" v-model="state.analysisSpecificationUid" value-key="value" :items="analysisSpecifications" placeholder="Choisir une spécification" class="w-full" />
        </UFormField>

        <UFormField name="publicationSpecificationUid" label="Publication Specification"
          description="Spécification d'analyse à utiliser dans le rapport de publication.">
          <USelectMenu :portal="false" v-model="state.publicationSpecificationUid" value-key="value" :items="analysisSpecifications" placeholder="Choisir une spécification" class="w-full" />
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
