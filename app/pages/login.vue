<script setup lang="ts">
import { useAuthForm } from '~/composables/useAuthForm';

const { state, authSchema, loading, onSubmit } = useAuthForm()
const { t } = useI18n()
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
            <p class="mt-1 text-sm text-muted">{{ t('auth.subtitle') }}</p>
          </div>
        </div>
        <UForm ref="form" :schema="authSchema" :state="state" class="flex flex-col gap-4" @submit="onSubmit">
          <UFormField name="username" :label="t('auth.username')" required>
            <UInput
              v-model="state.username"
              type="text"
              placeholder="Ahoussou"
              autocomplete="username"
              autocapitalize="none"
              :autocorrect="false"
              size="xl"
              class="w-full"
            >
              <template #leading>
                <ion-icon :icon="ioniconsPersonSharp" class="text-lg text-muted" />
              </template>
            </UInput>
          </UFormField>

          <UFormField name="password" :label="t('auth.password')" required>
            <UInput
              v-model="state.password"
              :type="showPassword ? 'text' : 'password'"
              autocomplete="current-password"
              size="xl"
              class="w-full"
              :ui="{ trailing: 'pe-1' }"
            >
              <template #trailing>
                <u-button
                  color="neutral"
                  variant="link"
                  size="sm"
                  :aria-label="showPassword ? t('auth.hidePassword') : t('auth.showPassword')"
                  :aria-pressed="showPassword"
                  @click="showPassword = !showPassword"
                >
                  <ion-icon :icon="showPassword ? ioniconsEyeOffSharp : ioniconsEyeSharp" class="text-lg" />
                </u-button>
              </template>
            </UInput>
          </UFormField>

          <UFormField name="url" :label="t('auth.url')" required>
            <UInput
              v-model="state.url"
              type="text"
              inputmode="url"
              placeholder="mondomaine.com/laboyakro"
              autocapitalize="none"
              :autocorrect="false"
              size="xl"
              class="w-full"
            >
              <template #leading>
                <ion-icon :icon="ioniconsGlobeSharp" class="text-lg text-muted" />
              </template>
            </UInput>
          </UFormField>

          <u-button class="mt-2" type="submit" color="primary" size="lg" block :disabled="hasErrors" :loading="loading">
            <ion-icon :icon="ioniconsLogInSharp" class="text-lg" />
            {{ t('auth.submit') }}
          </u-button>
        </UForm>
      </div>
    </ion-content>
  </ion-page>
</template>

<style scoped></style>
