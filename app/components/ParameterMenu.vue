<script setup lang="ts">
import { useAuthState } from '~/composables/useAuthState'
import { useNetworkStatus } from '~/composables/useNetworkStatus'

const { isOnline } = useNetworkStatus()
const { profile, logout } = useAuthState()
const ionRouter = useIonRouter()
const toast = useToast()

// Le contenu du popover est téléporté au niveau de <body>, hors de l'ion-router-outlet :
// sans fermeture explicite il reste suspendu au-dessus de la page suivante.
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
    toast.add({ title: 'Déconnexion impossible', color: 'error' })
  } finally {
    loggingOut.value = false
  }
}

const colorMode = useColorMode()
const isDark = computed({
  get: () => colorMode.value === 'dark',
  set: (dark: boolean) => colorMode.preference = dark ? 'dark' : 'light'
})

// UI seulement : la langue n'est pas encore appliquée à l'application
const language = ref<'fr' | 'en'>('fr')
const languages = [
  { value: 'fr', label: 'FR' },
  { value: 'en', label: 'EN' }
] as const
</script>

<template>
  <u-popover v-model:open="open" :content="{ align: 'end' }">
    <button
      type="button"
      class="rounded-full"
      :aria-label="`Paramètres, ${isOnline ? 'en ligne' : 'hors ligne'}`"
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
            <span class="truncate text-sm font-medium">{{ profile?.username ?? 'Invité' }}</span>
          </div>
          <div class="flex shrink-0 items-center gap-1.5">
            <span class="size-2 rounded-full" :class="isOnline ? 'bg-success' : 'bg-error'" />
            <span class="text-xs font-medium text-highlighted">
              {{ isOnline ? 'En ligne' : 'Hors ligne' }}
            </span>
          </div>
        </div>

        <u-separator />

        <u-switch v-model="isDark" label="Mode sombre" />

        <div class="flex items-center justify-between">
          <span class="text-sm font-medium">Langue</span>
          <u-field-group size="sm">
            <u-button
              v-for="item in languages"
              :key="item.value"
              :label="item.label"
              :color="language === item.value ? 'primary' : 'neutral'"
              :variant="language === item.value ? 'solid' : 'outline'"
              :aria-pressed="language === item.value"
              @click="language = item.value"
              size="sm"
            />
          </u-field-group>
        </div>

        <!-- UI seulement : aucune action pour le moment -->
        <u-button color="neutral" variant="subtle" block>
          <template #leading>
            <ion-icon :icon="ioniconsDownloadOutline" />
          </template>
          Mettre à jour les données
        </u-button>

        <u-separator />

        <u-button color="error" variant="subtle" block :loading="loggingOut" @click="onLogout">
          Déconnexion
          <template #trailing>
            <ion-icon :icon="ioniconsLogOutOutline" />
          </template>
        </u-button>
      </div>
    </template>
  </u-popover>
</template>
