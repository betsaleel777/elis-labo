# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A hybrid Android app: a Nuxt 4 SPA (Ionic Vue + Nuxt UI) shipped inside a Capacitor Android shell. The business logic that touches storage lives in **Kotlin**, not JS — the web layer calls it through a custom Capacitor plugin. The domain is laboratory analysis requests ("demandes d'analyse"); UI copy is in French.

## Commands

Package manager is **pnpm** (`pnpm-lock.yaml`, `pnpm-workspace.yaml`).

```bash
pnpm install          # postinstall runs `nuxt prepare` (regenerates .nuxt/tsconfig.*)
pnpm dev              # browser dev server on :3000 — native plugin calls fail here
pnpm generate         # static build into dist/ (Capacitor's webDir)
pnpm android          # generate + cap sync android + cap run android --target Pixel
```

Native side (run from `android/`, uses the Gradle wrapper):

```bash
cd android && ./gradlew assembleDebug
./gradlew test                                     # JVM unit tests
./gradlew test --tests '*ExampleUnitTest*'         # single test class
./gradlew connectedAndroidTest                     # instrumented tests (device/emulator)
```

There is no lint or test setup on the web side — no ESLint config, no test runner, no typecheck script. Don't invent `pnpm lint` / `pnpm test`; type-check with `npx nuxi typecheck` if needed.

After changing anything under `app/`, the APK only picks it up via `pnpm generate && cap sync android` (both are in `pnpm android`). Changing only Kotlin needs just a Gradle/`cap run` rebuild.

## Architecture

### Native bridge (the part that spans both languages)

Adding a native capability means touching four places, in this order:

1. `android/app/src/main/java/com/hybrid/app/plugins/*Plugin.kt` — `@CapacitorPlugin(name = "X")`, `@PluginMethod` functions that take a `PluginCall` and `call.resolve(JSObject)`. Values cross the bridge as `JSObject`/`JSArray` only.
2. `android/app/src/main/java/com/hybrid/app/MainActivity.kt` — `registerPlugin(XPlugin::class.java)` **before** `super.onCreate()`.
3. `app/native/<name>.ts` — `registerPlugin<XPlugin>('X')` with a hand-written TS interface that must match the Kotlin shape. The plugin name string is the contract between the two.
4. `app/native/index.ts` — re-export it, so pages import from `~/native`.

Pages consume it through `useAsyncData` (see [app/pages/index.vue](app/pages/index.vue)). These calls only resolve inside the Android WebView; in `pnpm dev` they reject, so pages should handle the error branch.

### Kotlin data layer

Uses **kormium** (`io.github.kormium`, BOM 0.13.0) rather than Room:

- `database/AppDatabase.kt` holds a process-wide singleton `Database<App>`. `initDatabase(context)` is called from `HybridApplication.onCreate()` and opens `getDatabasePath("tasks.db")`; `db` throws if accessed before that.
- `database/AppMigration.kt` loads migrations from `android/app/src/main/assets/migrations/*.sql`, one `Migration` per file, id = filename without `.sql`, applied in `.sorted()` order. Append new files, never edit an applied one: kormium checksums them and throws `MigrationChecksumException`. The journal lives in the `kormium_migrations` table; an entry with no matching file is ignored, not an error.
- `models/` declares a `Table`/`Entity` pair plus a plain data class and a `toX()` mapper. The Entity's delegated properties come from the Table's `Column` declarations.
- `repository/` are `object`s wrapping queries in `db.autocommit { ... }`; plugins call repositories, never the `Database` directly.

### Web layer conventions

- `ssr: false`. Pages are Ionic pages: every route's root is `<ion-page>` with `<ion-header>`/`<ion-content>`; navigate with `useIonRouter()`, not Vue Router directly, so the Ionic page transitions fire.
- **Use `ionRouter.push(path)`, never `ionRouter.navigate(path, 'forward')`.** `navigate`'s third argument is the router *action*, and `handleNavigate` falls through to `router.replace` for anything that isn't the literal `"push"` — so a two-argument `navigate` silently destroys the history entry, and the back button has nothing to return to. `push()` is `navigate(path, 'forward', 'push')`.
- Two component libraries coexist. Ionic components (`ion-*`, auto-imported by `@nuxtjs/ionic`) handle app chrome: pages, headers, tab bars. Nuxt UI (`U*` / `u-*`) handles content inside `<ion-content>`.
- **Icons are always ionicons, never `i-lucide-*` or any other Iconify set.** Use the `ioniconsAddSharp`-style auto-imports with `<ion-icon :icon="...">`, including inside Nuxt UI components (pass one through a `#leading` slot rather than a `UButton`'s `icon` prop). Two reasons: it is the project's convention, and Nuxt Icon's client bundle is empty (`.nuxt/nuxt-icon-client-bundle.mjs` is `export function init() {}`), so an Iconify icon is fetched over the network at runtime and renders as nothing in the offline APK.
- Styling is the fragile seam. `nuxt.config.ts` disables Ionic's own CSS injection (`ionic.css: { core/basic/utilities: false }`); instead `app/assets/css/main.css` imports the Ionic stylesheets into an explicit `@layer ionic` that sits *below* Tailwind and Nuxt UI, and `app/assets/css/ionic.css` maps every `--ion-color-*` onto the Nuxt UI `--ui-*` tokens. Keep that mapping in sync when theme colors change; don't re-enable Ionic's CSS flags.
- `nuxt.config.ts` also re-registers `useHead` from `#app/composables/head` with `priority: 3` to win the auto-import conflict between Nuxt and Ionic — leave it.
- Components under `app/components/analyse/...` resolve as `analyse-request-list`, `analyse-steps-card` (directory-prefixed auto-import).

`app/components/analyse/RequestList.vue` and `steps/Card.vue` currently hold hardcoded placeholder data. No Capacitor plugin is registered yet: `MainActivity` has no `registerPlugin` call and `app/native/index.ts` is an empty barrel — the `analyse_requests` table exists in SQLite but nothing reads or writes it.

## Config notes

- `capacitor.config.json`: `appId` `com.hybrid.app`, `webDir` `dist` — must match where `nuxt generate` writes.
- `android/variables.gradle` holds SDK/dependency versions; `app/build.gradle` targets JVM 21.
- `README.md` is the untouched Nuxt starter template and describes nothing project-specific.
