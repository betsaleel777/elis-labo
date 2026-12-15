<script lang="ts" setup>
import { useInitialData } from '~/composables/useInitialData'
const ionRouter = useIonRouter()
const toast = useToast()
const { fetchAll } = useInitialData()

const downloading = ref(false)
onMounted(async () => {
  downloading.value = true
  try {
    const messages = await fetchAll()
    if (messages.length > 0) {
      toast.add({
        title: 'Données non téléchargées',
        description: messages.join(', '),
        color: 'warning',
      })
    }
  } finally {
    downloading.value = false
  }
})
</script>
<template>
  <ion-page>
    <ion-header class="ion-no-border">
      <ion-toolbar class="ion-padding">
        <u-header :toggle="false" :ui="{
          root: 'static h-auto border-0 bg-transparent backdrop-blur-none',
          container: 'px-0 sm:px-0 lg:px-0 max-w-none'
        }">
          <template #left>
            <span class="text-xl text-primary font-semibold">Demandes d'analyse</span>
          </template>
          <template #right>
            <parameter-menu />
          </template>
        </u-header>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <analyse-request-list />
    </ion-content>

    <ion-loading :is-open="downloading" message="Téléchargement des données…" />

    <ion-footer>
      <div class="flex flex-col gap-2 border-t border-default bg-default p-4
                  pb-[calc(1rem+var(--ion-safe-area-bottom,0px))]">
        <UButton color="primary" block label="Nouvelle demande" @click="ionRouter.push('/create')">
          <template #leading>
            <ion-icon :icon="ioniconsAddSharp" class="text-lg" />
          </template>
        </UButton>
      </div>
    </ion-footer>
  </ion-page>
</template>

<style scoped></style>
