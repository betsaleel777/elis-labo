<script lang="ts" setup>
import { useAuthState } from '~/composables/useAuthState'
import { useExitConfirm } from '~/composables/useExitConfirm'
import { useInitialData } from '~/composables/useInitialData'
const ionRouter = useIonRouter()
const { t } = useI18n()
const toast = useToast()
const { fetchAll } = useInitialData()
const { firstConnexion } = useAuthState()
const { isOpen: confirmExit, buttons: exitButtons } = useExitConfirm()

const downloading = ref(false)
onMounted(async () => {
  if (!firstConnexion.value) return
  downloading.value = true
  try {
    const keys = await fetchAll()
    if (keys.length > 0) {
      toast.add({
        title: t('toast.dataNotDownloaded'),
        description: keys.map(key => t(key)).join(', '),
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
            <span class="text-xl text-primary font-semibold">{{ t('app.title') }}</span>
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

    <ion-loading :is-open="downloading" :message="t('app.downloading')" />

    <ion-alert :is-open="confirmExit" :header="t('app.exitTitle')" :message="t('app.exitMessage')"
      :buttons="exitButtons" @did-dismiss="confirmExit = false" />

    <ion-footer>
      <div class="flex flex-col gap-2 border-t border-default bg-default p-4
                  pb-[calc(1rem+var(--ion-safe-area-bottom,0px))]">
        <UButton color="primary" block :label="t('app.newRequest')" @click="ionRouter.push('/create')">
          <template #leading>
            <ion-icon :icon="ioniconsAddSharp" class="text-lg" />
          </template>
        </UButton>
      </div>
    </ion-footer>
  </ion-page>
</template>

<style scoped></style>
