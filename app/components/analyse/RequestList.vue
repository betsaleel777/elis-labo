<script setup lang="ts">
import { useAnalyseRequest } from '~/composables/useAnalyseRequest'
import { syncStatusBadge } from '~/utils'

const { getList } = useAnalyseRequest()

onMounted(() => {
  getList.execute()
})

const analyses = computed(() => getList.data.value)
const hasError = computed(() => Boolean(getList.error.value))

/** Liste vide : soit il n'y a rien en base, soit la lecture a échoué. */
const empty = computed(() => hasError.value
  ? {
      icon: ioniconsAlertCircleOutline,
      title: 'Liste indisponible',
      description: 'Les demandes enregistrées n\'ont pas pu être lues.',
    }
  : {
      icon: ioniconsFileTrayOutline,
      title: 'Aucune demande d\'analyse',
      description: 'Créez une première demande pour la voir apparaître ici.',
    })

const title = (analyse: typeof analyses.value[number]) =>
  analyse.clientSampleId || analyse.clientLabel || `Demande #${analyse.id}`
</script>

<template>
  <UEmpty v-if="analyses.length === 0" class="min-h-full" :title="empty.title" :description="empty.description" :ui="{
    title: hasError ? 'text-error' : undefined,
    description: hasError ? 'text-error/80' : undefined,
  }">
    <template #leading>
      <ion-icon :icon="empty.icon" class="mb-2 text-5xl" :class="hasError ? 'text-error' : 'text-dimmed'" />
    </template>
  </UEmpty>

  <u-page-list v-else class="flex flex-col gap-2">
    <UPageCard v-for="analyse in analyses" :key="analyse.id" variant="soft" :ui="{
      root: 'rounded-2xl transition-colors active:bg-elevated',
      container: 'p-4 sm:p-4 lg:p-4',
      wrapper: 'min-w-0 flex-1',
      title: 'truncate'
    }">
      <div class="flex items-center justify-between gap-3 min-w-0">
        <div class="min-w-0">
          <span class="block truncate font-medium text-highlighted">
            {{ title(analyse) }}
          </span>
          <span class="block truncate text-xs text-muted">
            {{ [analyse.sampleTypeLabel, analyse.dateSampled].filter(Boolean).join(' · ') }}
          </span>
        </div>
        <UBadge :color="syncStatusBadge[analyse.status].color" variant="subtle" class="shrink-0"
          :label="syncStatusBadge[analyse.status].label" />
      </div>
    </UPageCard>
  </u-page-list>
</template>

<style scoped></style>
