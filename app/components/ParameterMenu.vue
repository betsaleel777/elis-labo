<script setup lang="ts">
import { useAuthState } from '~/composables/useAuthState'
import { useNetworkStatus } from '~/composables/useNetworkStatus'

const { t, locale, locales, setLocale } = useI18n()
const { fetchAll } = useInitialData()
const { isOnline } = useNetworkStatus()
const { profile, logout } = useAuthState()
const ionRouter = useIonRouter()
const toast = useToast()

const open = ref(false)

const loggingOut = ref(false)
const onLogout = async () => {
  loggingOut.value = true
  try {
    await logout()
    open.value = false
    await nextTick()
    ionRouter.push('/login')
  } catch {
    toast.add({ title: t('toast.logoutFailed'), color: 'error' })
  } finally {
    loggingOut.value = false
  }
}

const colorMode = useColorMode()
const isDark = computed({
  get: () => colorMode.value === 'dark',
  set: (dark: boolean) => colorMode.preference = dark ? 'dark' : 'light'
})
const downloading = ref(false)
const onUpdateData = async () => {
  open.value = false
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
}
</script>

<template>
  <u-popover v-model:open="open" :content="{ align: 'end' }">
    <button
      type="button"
      class="rounded-full"
      :aria-label="isOnline ? t('menu.settingsOnline') : t('menu.settingsOffline')"
    >
      <u-chip :color="isOnline ? 'success' : 'error'" inset>
        <u-avatar size="lg">
          <ion-icon :icon="ioniconsSettingsOutline" class="text-xl" />
        </u-avatar>
      </u-chip>
    </button>

    <template #content>
      <div class="w-64 p-4 space-y-4">
        <div class="flex items-center justify-between gap-2">
          <!-- min-w-0 : sans lui, truncate n'a aucun effet sur un enfant flex -->
          <div class="flex min-w-0 items-center gap-2">
            <ion-icon :icon="ioniconsPersonCircleOutline" class="text-2xl text-muted shrink-0" />
            <span class="truncate text-sm font-medium">{{ profile?.username ?? t('menu.guest') }}</span>
          </div>
          <div class="flex shrink-0 items-center gap-1.5">
            <span class="size-2 rounded-full" :class="isOnline ? 'bg-success' : 'bg-error'" />
            <span class="text-xs font-medium text-highlighted">
              {{ isOnline ? t('menu.online') : t('menu.offline') }}
            </span>
          </div>
        </div>

        <u-separator />

        <u-switch v-model="isDark" :label="t('menu.darkMode')" />

        <div class="flex items-center justify-between">
          <span class="text-sm font-medium">{{ t('menu.language') }}</span>
          <u-field-group size="sm">
            <u-button
              v-for="item in locales"
              :key="item.code"
              :label="item.code.toUpperCase()"
              :aria-label="item.name"
              :color="locale === item.code ? 'primary' : 'neutral'"
              :variant="locale === item.code ? 'solid' : 'outline'"
              :aria-pressed="locale === item.code"
              @click="setLocale(item.code)"
              size="sm"
            />
          </u-field-group>
        </div>

        <u-button @click="onUpdateData" color="neutral" variant="subtle" block>
          <template #leading>
            <ion-icon :icon="ioniconsDownloadOutline" />
          </template>
          {{ t('menu.updateData') }}
        </u-button>

        <u-separator />

        <u-button color="error" variant="subtle" block :loading="loggingOut" @click="onLogout">
          {{ t('menu.logout') }}
          <template #trailing>
            <ion-icon :icon="ioniconsLogOutOutline" />
          </template>
        </u-button>
      </div>
    </template>
  </u-popover>
  <ion-loading :is-open="downloading" :message="t('app.downloading')" />
</template>
