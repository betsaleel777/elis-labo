import type { FormSubmitEvent } from '@nuxt/ui'
import * as v from 'valibot'
import { AuthNative } from '~/native'
import { useAuthState } from '~/composables/useAuthState'
import { fetchClients } from '~/composables/useClients'
import { loginErrorMessage } from '~/utils/auth'

const authSchema = v.object({
  username: v.pipe(v.string(), v.nonEmpty("Le nom d'utilisateur est obligatoire")),
  password: v.pipe(v.string(), v.nonEmpty("Le mot de passe est obligatoire")),
  host: v.pipe(v.string(), v.nonEmpty("Le nom de domaine de l'api est obligatoire")),
  site: v.pipe(v.string(), v.nonEmpty("Le site est obligatoire"))
})
export type Credentials = v.InferInput<typeof authSchema>
const createInitialState = (): Credentials => ({
  username:'',
  password:'',
  host:'',
  site:''
})
export const useAuthForm = () => {
  const state = useState<Credentials>('auth-form', createInitialState)
  const reset = () => state.value = createInitialState()
  const isValid = (schema: v.GenericSchema) => v.is(schema, state.value)
  const loading = ref(false)
  const toast = useToast()
  const ionRouter = useIonRouter()
  const { refreshAuth } = useAuthState()

  const onSubmit = async (event: FormSubmitEvent<Credentials>) => {
    loading.value = true
    try {
      await AuthNative.login(event.data)
      await refreshAuth() // pour aller recupérer les informations de profile de l'utilisateur qui vient de se connecter
      toast.add({
        title: 'Connexion réussie',
        color: 'success',
      })

      try {
        const { error } = await fetchClients()
        if (error) {
          toast.add({
            title: 'Données non téléchargées',
            description: error === 'OFFLINE'
              ? 'Vous pourrez les récupérer depuis « Mettre à jour les données ».'
              : undefined,
            color: 'warning',
          })
        }
      } catch {
        toast.add({ title: 'Données non téléchargées', color: 'warning' })
      }

      reset()
      ionRouter.push('/')
    } catch (error) {
      toast.add({
        title: 'Connexion impossible',
        description: loginErrorMessage(error),
        color: 'error',
      })
    } finally {
      loading.value = false
    }
  }

  return {
    isValid,
    state,
    authSchema,
    loading,
    onSubmit,
    reset,
  }
}
