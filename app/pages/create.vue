<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm'
import { analyseRequestErrorKey, syncErrorKey } from '~/utils/analyse-request'

const isReady = ref(false)
const ionRouter = useIonRouter()
const { t } = useI18n()
const toast = useToast()
const { reset, submit } = useAnalyseRequestForm()
const saving = ref(false)

const goBack = () => {
  reset()
  if (ionRouter.canGoBack()) ionRouter.back()
}

const save = async () => {
  saving.value = true
  try {
    const request = await submit()
    if (request.status === 'SYNCED') {
      toast.add({
        title: t('toast.requestSent.title'),
        description: t('toast.requestSent.description'),
        color: 'success',
      })
    } else if (request.status === 'FAIL') {
      toast.add({
        title: t('toast.requestRejected.title'),
        description: t(syncErrorKey(request.syncError)),
        color: 'warning',
      })
    } else {
      toast.add({
        title: t('toast.requestSaved.title'),
        description: t('toast.requestSaved.description'),
        color: 'info',
      })
    }
    goBack()
  } catch (error) {
    // Ici la demande n'est pas en base : rien n'a été enregistré.
    toast.add({
      title: t('toast.saveFailed.title'),
      description: t(analyseRequestErrorKey(error)),
      color: 'error',
    })
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <ion-page>
    <ion-header class="ion-no-border">
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-back-button @click="goBack" :icon="ioniconsArrowBack" text="" />
        </ion-buttons>
        <ion-title>
          <span class="text-lg text-primary font-semibold">{{ t('app.newRequest') }}</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <analyse-steps-card @ready="isReady = $event" />
      <div class="mx-auto w-full max-w-md">
        <UButton :label="t('app.saveRequest')" color="primary" size="md" block v-show="isReady"
          :loading="saving" :disabled="saving" @click="save" />
      </div>
    </ion-content>
  </ion-page>
</template>

<style scoped></style>
