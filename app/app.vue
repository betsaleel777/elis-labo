<script setup lang="ts">
import { fr } from '@nuxt/ui/locale'
</script>
<template>
  <ion-app>
    <u-app :locale="fr">
      <ion-router-outlet />
    </u-app>
  </ion-app>
</template>
