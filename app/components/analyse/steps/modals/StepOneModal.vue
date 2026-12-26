<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';
import { useClients } from '~/composables/useClients';
import { useContacts } from '~/composables/useContacts';

const props = defineProps<{ isOpen?: boolean }>()

const emit = defineEmits<{
  dismiss: []
  validate: []
  error: [hasError: boolean]
}>()
const { stepOneSchema, state } = useAnalyseRequestForm()
const { t } = useI18n()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

// Le formulaire est démonté à la fermeture : ni le montage ni le démontage ne doivent changer la couleur.
watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined) emit('error', count > 0)
})

const onNext = async () => {
  if (await form.value?.validate({ silent: true })) emit('validate')
}

const { getList: getListClient } = useClients()
const {getList: getListContact} = useContacts()

const clients = computed(() => getListClient.data.value.map(c => ({ label: c.title, value: c.uid })))
const contacts = computed(() => getListContact.data.value.map(c => ({ label: c.title, value: c.uid })))

watch(() => state.value.clientUid, uid => state.value.clientLabel = clients.value.find(c => c.value === uid)?.label)
watch(() => state.value.contactUid, uid => state.value.contactLabel = contacts.value.find(c => c.value === uid)?.label)

// on lit donc à l'ouverture, ce qui prend en compte un téléchargement survenu
watch(() => props.isOpen, open => {
  if (open) {
    getListClient.execute()
    getListContact.execute()
  }
})
</script>

<template>
  <ion-modal :is-open="isOpen" @did-dismiss="emit('dismiss')">
    <ion-header class="ion-no-border">
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-button @click="emit('dismiss')">
            <ion-icon slot="icon-only" :icon="ioniconsClose" />
          </ion-button>
        </ion-buttons>
        <ion-title>
          <span class="text-base font-semibold text-primary">{{ t('steps.clientSample.title') }}</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepOneSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="clientUid" :label="t('fields.client.label')" required :description="t('fields.client.description')">
          <SelectField v-model="state.clientUid" :items="clients" :title="t('fields.client.label')"
            :placeholder="t('fields.client.placeholder')" :clearable="false" />
        </UFormField>

        <UFormField name="contactUid" :label="t('fields.contact.label')" required :description="t('fields.contact.description')">
          <SelectField v-model="state.contactUid" :items="contacts" :title="t('fields.contact.label')"
            :placeholder="t('fields.contact.placeholder')" :clearable="false" />
        </UFormField>

        <UFormField name="ccContactUids" :label="t('fields.ccContacts.label')" :description="t('fields.ccContacts.description')">
          <MultiSelectField v-model="state.ccContactUids" :items="contacts" :title="t('fields.ccContacts.label')"
            :placeholder="t('fields.ccContacts.placeholder')" />
        </UFormField>

        <UFormField name="ccEmails" :label="t('fields.ccEmails.label')" :description="t('fields.ccEmails.description')">
          <UInput v-model="state.ccEmails" type="text" placeholder="nom@exemple.com, autre@exemple.com" class="w-full" />
        </UFormField>

        <UFormField name="numberOfSamples" :label="t('fields.numberOfSamples.label')"
          :description="t('fields.numberOfSamples.description')">
          <UInputNumber v-model="state.numberOfSamples" :min="1" placeholder="1" class="w-full" />
        </UFormField>

        <UFormField name="clientSampleId" :label="t('fields.clientSampleId.label')" :description="t('fields.clientSampleId.description')">
          <UInput v-model="state.clientSampleId" type="text" :placeholder="t('fields.clientSampleId.placeholder')" class="w-full" />
        </UFormField>

        <UFormField name="composed">
          <UCheckbox v-model="state.composed" :label="t('fields.composed.label')" />
        </UFormField>
      </UForm>
    </ion-content>

    <ion-footer class="ion-no-border">
      <ion-toolbar>
        <div class="flex gap-2 px-4 pb-2">
          <UButton :label="t('common.previous')" color="neutral" variant="subtle" block disabled />
          <UButton :label="t('common.next')" color="primary" block :disabled="hasErrors" @click="onNext" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
