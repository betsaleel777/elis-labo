import { registerPlugin } from '@capacitor/core'
import type { AnalyseRequestPlugin } from '~/types/analyse-request'
import type { AuthPlugin } from '~/types/auth'
const AnalyseRequestNative = registerPlugin<AnalyseRequestPlugin>('AnalyseRequest')
const AuthNative = registerPlugin<AuthPlugin>('Auth')
export {AnalyseRequestNative, AuthNative}
