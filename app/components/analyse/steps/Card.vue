<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';

const emit = defineEmits<{
  ready: [isReady: boolean]
}>()
const { isStepValid, stepOneSchema, stepTwoSchema, stepThreeSchema, stepFourSchema } = useAnalyseRequestForm()

type StepStatus = keyof typeof statusConfig

interface Step {
  id: number
  title: string
  description: string
  icon: string
  status: StepStatus
}

const steps = ref<Step[]>([
  { id: 1, title: 'Client et échantillon', description: 'Informations du client et identification de l’échantillon', icon: ioniconsPersonOutline, status: 'neutral' },
  { id: 2, title: 'Prélèvement et conservation', description: 'Conditions de prélèvement et de conservation', icon: ioniconsEyedropOutline, status: 'neutral' },
  { id: 3, title: 'Analyses', description: 'Sélection et résultats des analyses', icon: ioniconsFlaskOutline, status: 'neutral' },
  { id: 4, title: 'Références et finalisation', description: 'Références du dossier et validation finale', icon: ioniconsDocumentTextOutline, status: 'neutral' }
])

const openStep = ref<number | null>(null)
const openStepModal = (id: number) => openStep.value = id
const closeStepModal = (id: number) => openStep.value === id ? openStep.value = null : null

const setStepError = (id: number, hasError: boolean) => {
  const step = steps.value.find(s => s.id === id)
  if (!step) return
  if (hasError) step.status = 'error'
  else if (step.status === 'error') step.status = 'neutral'
}

const previousStepModal = (id: number) => openStep.value = id - 1

const validateStepModal = (id: number) => {
  const step = steps.value.find(s => s.id === id)
  if (step) step.status = 'success'
  openStep.value = id < steps.value.length ? id + 1 : null
}

const invalidStepIds = computed(() => [
  isStepValid(stepOneSchema),
  isStepValid(stepTwoSchema),
  isStepValid(stepThreeSchema),
  isStepValid(stepFourSchema),
].flatMap((valid, index) => valid ? [] : [index + 1]))

const completed = ref(false)

const completeSteps = () => {
  completed.value = true
  validateStepModal(4)
  invalidStepIds.value.forEach(id => setStepError(id, true))
}

watch(() => completed.value && invalidStepIds.value.length === 0, isReady => emit('ready', isReady))
</script>

<template>
  <ol class="mx-auto flex w-full max-w-md flex-col">
    <li v-for="(step, index) in steps" :key="step.id" class="flex gap-3">
      <div class="flex flex-col items-center">
        <span class="inline-flex size-8 shrink-0 items-center justify-center rounded-full text-sm font-semibold ring"
          :class="statusConfig[step.status].marker">
          {{ step.id }}
        </span>
        <span v-if="index < steps.length - 1" class="my-1 w-px flex-1 rounded-full"
          :class="statusConfig[step.status].line" />
      </div>

      <button type="button"
        class="ion-activatable relative mb-3 flex flex-1 flex-col items-center justify-center gap-2 overflow-hidden rounded-lg p-4 text-center ring transition-colors"
        :class="statusConfig[step.status].card" @click="openStepModal(step.id)">
        <span class="inline-flex size-11 items-center justify-center rounded-full ring"
          :class="statusConfig[step.status].badge">
          <ion-icon :icon="step.icon" class="text-xl" :class="statusConfig[step.status].icon" />
        </span>
        <div class="flex flex-col items-center gap-0.5">
          <span class="text-base font-semibold" :class="statusConfig[step.status].title">
            {{ step.title }}
          </span>
          <span class="text-sm text-balance" :class="statusConfig[step.status].description">
            {{ step.description }}
          </span>
        </div>
        <ion-ripple-effect :class="statusConfig[step.status].ripple" />
      </button>
    </li>
  </ol>

  <!-- modales : une par étape -->
  <analyse-steps-modals-step-one-modal :is-open="openStep === 1" @dismiss="closeStepModal(1)"
    @validate="validateStepModal(1)" @error="setStepError(1, $event)" />
  <analyse-steps-modals-step-two-modal :is-open="openStep === 2" @dismiss="closeStepModal(2)" @previous="previousStepModal(2)"
    @validate="validateStepModal(2)" @error="setStepError(2, $event)" />
  <analyse-steps-modals-step-three-modal :is-open="openStep === 3" @dismiss="closeStepModal(3)" @previous="previousStepModal(3)"
    @validate="validateStepModal(3)" @error="setStepError(3, $event)" />
  <analyse-steps-modals-step-four-modal :is-open="openStep === 4" @dismiss="closeStepModal(4)" @previous="previousStepModal(4)"
    @complete="completeSteps" @error="setStepError(4, $event)" />
</template>
