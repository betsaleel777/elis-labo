<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm'


const isReady = ref(false)
const ionRouter = useIonRouter()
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
        title: 'Demande envoyée au laboratoire',
        description: 'Elle est enregistrée côté serveur.',
        color: 'success',
      })
    } else if (request.status === 'FAIL') {
      toast.add({
        title: 'Demande enregistrée, mais refusée à l’envoi',
        description: request.syncError ?? 'Corrigez la demande avant de réessayer.',
        color: 'warning',
      })
    } else {
      toast.add({
        title: 'Demande enregistrée',
        description: 'La demande a bien été enregistrée',
        color: 'info',
      })
    }
    goBack()
  } catch (error) {
    // Ici la demande n'est pas en base : rien n'a été enregistré.
    toast.add({
      title: 'Enregistrement impossible',
      description: (error as { message?: string })?.message
        ?? "La demande n'a pas pu être enregistrée. Réessayez.",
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
          <span class="text-lg text-primary font-semibold">Nouvelle demande</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <analyse-steps-card @ready="isReady = $event" />
      <div class="mx-auto w-full max-w-md">
        <UButton label="Enregistrer la demande" color="primary" size="md" block v-show="isReady"
          :loading="saving" :disabled="saving" @click="save" />
      </div>
    </ion-content>
  </ion-page>
</template>

<style scoped></style>
