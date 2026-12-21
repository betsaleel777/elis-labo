<script setup lang="ts">
import { fr } from '@nuxt/ui/locale'
</script>
<template>
  <ion-app>
    <u-app :locale="fr">
      <ion-router-outlet />
      <!-- Instance unique de la modale de sélection, hors des modales d'étape. -->
      <SelectModal />
    </u-app>
  </ion-app>
</template>
