import type { FormSubmitEvent } from '@nuxt/ui'
import * as v from 'valibot'
import { AuthNative } from '~/native'
import { useAuthState } from '~/composables/useAuthState'
import { loginErrorKey } from '~/utils/auth'

type Translate = (key: string) => string

const createAuthSchema = (t: Translate) => v.object({
  username: v.pipe(v.string(), v.nonEmpty(t('validation.usernameRequired'))),
  password: v.pipe(v.string(), v.nonEmpty(t('validation.passwordRequired'))),
  url: v.pipe(v.string(), v.nonEmpty(t('validation.urlRequired')))
})
export type Credentials = v.InferInput<ReturnType<typeof createAuthSchema>>
const createInitialState = (): Credentials => ({
  username:'',
  password:'',
  url:''
})
export const useAuthForm = () => {
  const state = useState<Credentials>('auth-form', createInitialState)
  const reset = () => state.value = createInitialState()
  const isValid = (schema: v.GenericSchema) => v.is(schema, state.value)
  const loading = ref(false)
  const { t } = useI18n()
  const authSchema = createAuthSchema(t)
  const toast = useToast()
  const ionRouter = useIonRouter()
  const { refreshAuth } = useAuthState()

  const onSubmit = async (event: FormSubmitEvent<Credentials>) => {
    loading.value = true
    try {
      await AuthNative.login(event.data)
      await refreshAuth() // pour aller recupérer les informations de profile de l'utilisateur qui vient de se connecter
      toast.add({
        title: t('toast.loginSuccess'),
        color: 'success',
      })
      reset()
      ionRouter.push('/')
    } catch (error) {
      toast.add({
        title: t('toast.loginFailed'),
        description: t(loginErrorKey(error)),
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
