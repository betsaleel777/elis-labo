import { registerPlugin } from '@capacitor/core'
import type { AnalyseRequestPlugin } from '~/types/analyse-request'
import type { AuthPlugin } from '~/types/auth'
import type { ClientPlugin } from '~/types/client'

const AnalyseRequestNative = registerPlugin<AnalyseRequestPlugin>('AnalyseRequest')
const AuthNative = registerPlugin<AuthPlugin>('Auth')
const ClientNative = registerPlugin<ClientPlugin>('Client')

export { AnalyseRequestNative, AuthNative, ClientNative }
