<template>
  <ion-app>
    <u-app>
      <ion-router-outlet />
      <!-- Instance unique de la modale de sélection, hors des modales d'étape. -->
      <SelectModal />
    </u-app>
  </ion-app>
</template>
