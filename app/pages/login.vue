<script setup lang="ts">
import { useAuthForm } from '~/composables/useAuthForm';

const { state, authSchema, loading, onSubmit } = useAuthForm()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)
const showPassword = ref(false)
</script>

<template>
  <ion-page>
    <ion-content class="ion-padding">
      <div class="flex min-h-full flex-col justify-center gap-8 py-6">
        <!-- Identité de l'application -->
        <div class="flex flex-col items-center gap-3 text-center">
          <div class="flex size-16 items-center justify-center rounded-2xl bg-primary/10 text-primary">
            <ion-icon :icon="ioniconsFlaskSharp" class="text-3xl" />
          </div>
          <div>
            <h1 class="text-2xl font-semibold text-highlighted">ElisLab</h1>
            <p class="mt-1 text-sm text-muted">Connectez-vous pour accéder à votre laboratoire</p>
          </div>
        </div>

        <u-card class="w-full">
          <UForm ref="form" :schema="authSchema" :state="state" class="flex flex-col gap-6" @submit="onSubmit">
            <!-- Compte -->
            <fieldset class="flex flex-col gap-4">
              <legend class="mb-2 text-xs font-medium uppercase tracking-wide text-muted">Compte</legend>

              <UFormField name="username" label="Nom d'utilisateur" required>
                <UInput
                  v-model="state.username"
                  type="text"
                  placeholder="Ahoussou"
                  autocomplete="username"
                  autocapitalize="none"
                  :autocorrect="false"
                  size="lg"
                  class="w-full"
                >
                  <template #leading>
                    <ion-icon :icon="ioniconsPersonSharp" class="text-lg text-muted" />
                  </template>
                </UInput>
              </UFormField>

              <UFormField name="password" label="Mot de passe" required>
                <UInput
                  v-model="state.password"
                  :type="showPassword ? 'text' : 'password'"
                  autocomplete="current-password"
                  size="lg"
                  class="w-full"
                  :ui="{ trailing: 'pe-1' }"
                >
                  <template #trailing>
                    <u-button
                      color="neutral"
                      variant="link"
                      size="sm"
                      :aria-label="showPassword ? 'Masquer le mot de passe' : 'Afficher le mot de passe'"
                      :aria-pressed="showPassword"
                      @click="showPassword = !showPassword"
                    >
                      <ion-icon :icon="showPassword ? ioniconsEyeOffSharp : ioniconsEyeSharp" class="text-lg" />
                    </u-button>
                  </template>
                </UInput>
              </UFormField>
            </fieldset>

            <u-separator />

            <!-- Serveur -->
            <fieldset class="flex flex-col gap-4">
              <legend class="mb-2 text-xs font-medium uppercase tracking-wide text-muted">Serveur</legend>

              <UFormField name="host" label="Nom de domaine" required>
                <UInput
                  v-model="state.host"
                  type="text"
                  inputmode="url"
                  placeholder="mondomaine.com"
                  autocapitalize="none"
                  :autocorrect="false"
                  size="lg"
                  class="w-full"
                >
                  <template #leading>
                    <ion-icon :icon="ioniconsGlobeSharp" class="text-lg text-muted" />
                  </template>
                </UInput>
              </UFormField>

              <UFormField name="site" label="Site" required>
                <UInput
                  v-model="state.site"
                  type="text"
                  placeholder="lobakro"
                  autocapitalize="none"
                  :autocorrect="false"
                  size="lg"
                  class="w-full"
                >
                  <template #leading>
                    <ion-icon :icon="ioniconsLocationSharp" class="text-lg text-muted" />
                  </template>
                </UInput>
              </UFormField>
            </fieldset>

            <u-button type="submit" color="primary" size="lg" block :disabled="hasErrors" :loading="loading">
              <ion-icon :icon="ioniconsLogInSharp" class="text-lg" />
              Se connecter
            </u-button>
          </UForm>
        </u-card>
      </div>
    </ion-content>
  </ion-page>
</template>

<style scoped></style>
