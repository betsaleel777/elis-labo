<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm'


const isReady = ref(false)
const ionRouter = useIonRouter()
const {reset} = useAnalyseRequestForm()
const goBack = () => {
  reset()
  if (ionRouter.canGoBack()) ionRouter.back()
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
        <UButton label="Enregistrer la demande" color="primary" size="md" block v-show="isReady" />
      </div>
    </ion-content>
  </ion-page>
</template>

<style scoped></style>
