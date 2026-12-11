<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';
import { useClients } from '~/composables/useClients';

const props = defineProps<{ isOpen?: boolean }>()

const emit = defineEmits<{
  dismiss: []
  validate: []
  error: [hasError: boolean]
}>()
const { stepOneSchema, state } = useAnalyseRequestForm()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

// Le formulaire est démonté à la fermeture : ni le montage ni le démontage ne doivent changer la couleur.
watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined) emit('error', count > 0)
})

const onNext = async () => {
  if (await form.value?.validate({ silent: true })) emit('validate')
}

const { getList } = useClients()

const clients = computed(() => getList.data.value.map(c => ({ label: c.title, value: c.uid })))
const contacts = [{ label: 'Contact principal A', value: 'contact-a' }, { label: 'Contact principal B', value: 'contact-b' }]
const ccContacts = [{ label: 'Contact CC A', value: 'cc-a' }, { label: 'Contact CC B', value: 'cc-b' }]
const primarySamples = [{ label: 'ECH-0001', value: 'ech-0001' }, { label: 'ECH-0002', value: 'ech-0002' }]

watch(() => state.value.clientUid, uid => state.value.clientLabel = clients.value.find(c => c.value === uid)?.label ?? null)
watch(() => state.value.contactUid, uid => state.value.contactLabel = contacts.find(c => c.value === uid)?.label)
// La modale reste montée en permanence (Card.vue ne fait que basculer is-open) :
// on lit donc à l'ouverture, ce qui prend en compte un téléchargement survenu
// entre-temps. C'est une lecture SQLite, immédiate.
watch(() => props.isOpen, open => { if (open) getList.execute() })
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
          <span class="text-base font-semibold text-primary">Client et échantillon</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepOneSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="clientUid" label="Client" required description="Sélectionner le client pour cet échantillon.">
          <USelectMenu :portal="false" v-model="state.clientUid" :items="clients" value-key="value" placeholder="Choisir un client" class="w-full" />
        </UFormField>

        <UFormField name="contactUid" label="Contact" required description="Sélectionner le contact principal pour cet échantillon.">
          <USelectMenu :portal="false" v-model="state.contactUid" :items="contacts" value-key="value" placeholder="Choisir un contact" class="w-full" />
        </UFormField>

        <UFormField name="ccContactUids" label="CC Contact" description="Contacts en copie des notifications par e-mail.">
          <USelectMenu :portal="false" v-model="state.ccContactUids" :items="ccContacts" value-key="value" multiple placeholder="Choisir des contacts" class="w-full" />
        </UFormField>

        <UFormField name="ccEmails" label="Emails" description="Adresses e-mail supplémentaires à notifier en copie.">
          <UInput v-model="state.ccEmails" type="text" placeholder="nom@exemple.com, autre@exemple.com" class="w-full" />
        </UFormField>

        <UFormField name="numberOfSamples" label="Nombre d'échantillons"
          description="Nombre d'échantillons à créer avec les informations fournies.">
          <UInputNumber v-model="state.numberOfSamples" :min="1" placeholder="1" class="w-full" />
        </UFormField>

        <UFormField name="clientSampleId" label="ID échantillon du client" description="Identifiant de l'échantillon côté client.">
          <UInput v-model="state.clientSampleId" type="text" placeholder="Identifiant client" class="w-full" />
        </UFormField>

        <UFormField name="primarySampleUid" label="Primary Sample"
          description="Sélectionner un échantillon pour créer un échantillon secondaire.">
          <USelectMenu :portal="false" v-model="state.primarySampleUid" :items="primarySamples" value-key="value" placeholder="Choisir un échantillon" class="w-full" />
        </UFormField>

        <UFormField name="composed">
          <UCheckbox v-model="state.composed" label="Composé" />
        </UFormField>
      </UForm>
    </ion-content>

    <ion-footer class="ion-no-border">
      <ion-toolbar>
        <div class="flex gap-2 px-4 pb-2">
          <UButton label="Précédent" color="neutral" variant="subtle" block disabled />
          <UButton label="Suivant" color="primary" block :disabled="hasErrors" @click="onNext" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
