<script setup lang="ts">
type AnalyseSatus = keyof typeof statusColor
type Analyse = { id: number, title: string, status: AnalyseSatus }
const analyses: Analyse[] = [
  { id: 1, title: "Analyse verte", status: 'terminé' },
  { id: 2, title: "Analyse violete", status: 'en cours' },
  { id: 3, title: "Analyse du red potara", status: 'en vérification' },
  { id: 4, title: "Vega Punk analyse du cerveau", status: 'en cours' },
]
</script>

<template>
  <u-page-list class="flex flex-col gap-2">
    <UPageCard v-for="analyse in analyses" :key="analyse.id" variant="soft" :ui="{
      root: 'rounded-2xl transition-colors active:bg-elevated',
      container: 'p-4 sm:p-4 lg:p-4',
      wrapper: 'min-w-0 flex-1',
      title: 'truncate'
    }">
      <div class="flex items-center justify-between gap-3 min-w-0">
        <span class="truncate font-medium text-highlighted">
          {{ analyse.title }}
        </span>
        <UBadge :color="statusColor[analyse.status]" variant="subtle" class="shrink-0" :label="analyse.status" />
      </div>
    </UPageCard>
  </u-page-list>
</template>

<style scoped></style>
