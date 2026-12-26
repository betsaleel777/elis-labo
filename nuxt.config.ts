// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  ssr: false,
  modules: ['@nuxtjs/ionic', '@nuxt/ui', '@nuxtjs/i18n'],
  compatibilityDate: '2025-07-15',
  devtools: { enabled: true },
  css: [
    '~/assets/css/ionic.css',
    '~/assets/css/main.css'
  ],
  imports: {
    presets: [
      {
        from: '#app/composables/head',
        imports: ['useHead'],
        priority: 3
      }
    ]
  },
  ionic: {
    css: {
      core: false,
      basic: false,
      utilities: false
    }
  },
  i18n: {
    strategy: 'no_prefix',
    detectBrowserLanguage: false,
    defaultLocale: 'en',
    locales: [
      { code: 'en', name: 'English', file: 'en.json' },
      { code: 'fr', name: 'Français', file: 'fr.json' }
    ]
  }
})
