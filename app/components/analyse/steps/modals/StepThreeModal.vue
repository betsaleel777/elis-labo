<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';
import { useAnalysisProfiles } from '~/composables/useAnalysisProfiles';
import { useAnalysisServices } from '~/composables/useAnalysisServices';
import { useAnalysisSpecifications } from '~/composables/useAnalysisSpecifications';

const props = defineProps<{ isOpen?: boolean }>()

const emit = defineEmits<{
  dismiss: []
  validate: []
  previous: []
  error: [hasError: boolean]
}>()
const { stepThreeSchema, state } = useAnalyseRequestForm()
const { t } = useI18n()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

// Le formulaire est démonté à la fermeture : ni le montage ni le démontage ne doivent changer la couleur.
watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined) emit('error', count > 0)
})

// La règle porte sur trois champs : choisir un modèle ou un profil doit aussi lever l'erreur.
watch(() => [state.value.analysisServiceUids, state.value.sampleTemplateUid, state.value.analysisProfileUids], () => {
  if (hasErrors.value) form.value?.validate({ name: 'analysisServiceUids', silent: true })
}, { deep: true })

const onNext = async () => {
  if (await form.value?.validate({ silent: true })) emit('validate')
}

const { getList: getListAnalysisSpecification } = useAnalysisSpecifications()
const { getList: getListAnalysisProfile } = useAnalysisProfiles()
const { getList: getListAnalysisService } = useAnalysisServices()

/** Analyses de laboratoire : le catalogue des prestations du labo. */
const labAnalyses = computed(() =>
  getListAnalysisService.data.value.map(s => ({ label: s.title, value: s.uid })))
const analysisSpecifications = computed(() =>
  getListAnalysisSpecification.data.value.map(s => ({ label: s.title, value: s.uid })))
const analysisProfiles = computed(() =>
  getListAnalysisProfile.data.value.map(p => ({ label: p.title, value: p.uid })))


watch(() => props.isOpen, open => {
  if (open) {
    getListAnalysisSpecification.execute()
    getListAnalysisProfile.execute()
    getListAnalysisService.execute()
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
          <span class="text-base font-semibold text-primary">{{ t('steps.analyses.title') }}</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepThreeSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="analysisServiceUids" :label="t('fields.analysisServices.label')"
          :description="t('fields.analysisServices.description')" required>
          <MultiSelectField v-model="state.analysisServiceUids" :items="labAnalyses" :title="t('fields.analysisServices.label')"
            :placeholder="t('fields.analysisServices.placeholder')" />
        </UFormField>

        <UFormField name="analysisProfileUids" :label="t('fields.analysisProfiles.label')"
          :description="t('fields.analysisProfiles.description')">
          <MultiSelectField v-model="state.analysisProfileUids" :items="analysisProfiles" :title="t('fields.analysisProfiles.label')"
            :placeholder="t('fields.analysisProfiles.placeholder')" />
        </UFormField>

        <UFormField name="analysisSpecificationUid" :label="t('fields.analysisSpecification.label')"
          :description="t('fields.analysisSpecification.description')">
          <SelectField v-model="state.analysisSpecificationUid" :items="analysisSpecifications"
            :title="t('fields.analysisSpecification.label')" :placeholder="t('fields.analysisSpecification.placeholder')" />
        </UFormField>

        <UFormField name="publicationSpecificationUid" :label="t('fields.publicationSpecification.label')"
          :description="t('fields.publicationSpecification.description')">
          <SelectField v-model="state.publicationSpecificationUid" :items="analysisSpecifications"
            :title="t('fields.publicationSpecification.label')" :placeholder="t('fields.publicationSpecification.placeholder')" />
        </UFormField>
      </UForm>
    </ion-content>

    <ion-footer class="ion-no-border">
      <ion-toolbar>
        <div class="flex gap-2 px-4 pb-2">
          <UButton :label="t('common.previous')" color="neutral" variant="subtle" block @click="emit('previous')" />
          <UButton :label="t('common.next')" color="primary" block :disabled="hasErrors" @click="onNext" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
