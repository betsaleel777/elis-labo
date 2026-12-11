# elis-labo

Application Android hybride de saisie de **demandes d'analyse** pour un laboratoire
sous [SENAITE LIMS](https://www.senaite.com/). L'interface est une SPA Nuxt 4
(Ionic Vue + Nuxt UI) embarquée dans une coque Capacitor ; toute la logique qui
touche au stockage et au réseau est écrite en **Kotlin** et exposée au web via des
plugins Capacitor maison.

L'objectif est l'usage **hors ligne** : un technicien saisit une demande sur le
terrain sans réseau, elle est enregistrée en SQLite sur l'appareil, et sera envoyée
au laboratoire plus tard.

## Sommaire

- [Pourquoi Kotlin et pas JavaScript](#pourquoi-kotlin-et-pas-javascript)
- [Architecture](#architecture)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Lancer l'application](#lancer-lapplication)
- [Structure du projet](#structure-du-projet)
- [Base de données et migrations](#base-de-données-et-migrations)
- [Build de release](#build-de-release)

## Pourquoi Kotlin et pas JavaScript

Une app Capacitor classique garderait les données côté web (IndexedDB, plugin
Preferences). Ici le choix inverse a été fait : **la WebView ne fait que de
l'affichage**.

- Les données survivent au vidage du cache de la WebView.
- Les identifiants ne transitent jamais par le JS après la connexion : c'est Kotlin
  qui les lit depuis le stockage privé de l'app et les joint aux appels HTTP.
- Les requêtes SQL et les appels réseau tournent hors du thread JS.

Conséquence pratique : **la plupart des fonctionnalités ne marchent pas dans un
navigateur.** `pnpm dev` sert à travailler la mise en page ; les appels natifs y
échouent (les composables traitent ce cas, voir `app/composables/useAuthState.ts`).

## Prérequis

- **Node.js** et **pnpm** (le projet utilise `pnpm-lock.yaml` ; npm et yarn ne sont
  pas supportés)
- **JDK 21** (`android/app/build.gradle` cible JVM 21)
- **Android SDK** : `compileSdk` / `targetSdk` 36, `minSdk` 24 (Android 7.0)
- Un émulateur ou un appareil Android. Le script `pnpm android` vise un AVD nommé
  `Pixel` — adapte `--target` si le tien porte un autre nom.
- Un serveur **SENAITE** accessible avec le module `senaite.jsonapi` activé

## Installation

```bash
pnpm install          # le postinstall lance `nuxt prepare`
```

Le SDK Android est localisé par `android/local.properties` (`sdk.dir=…`), qui n'est
pas versionné. Android Studio le crée à la première ouverture du dossier `android/`.

## Lancer l'application

```bash
pnpm android          # nuxt generate + cap sync android + cap run android
```

C'est la commande à utiliser au quotidien. Les trois étapes comptent :

```bash
pnpm dev              # navigateur sur :3000 — mise en page seulement, pas de natif
pnpm generate         # build statique dans dist/ (le webDir de Capacitor)
cd android && ./gradlew assembleDebug
```

**À retenir :** après une modification sous `app/`, l'APK ne la voit qu'après
`pnpm generate && cap sync android` (les deux sont dans `pnpm android`). Si tu n'as
touché que du Kotlin, un rebuild Gradle suffit.

## Architecture

```
┌─────────────────────────────────────────────────┐
│  app/   Nuxt 4 SPA (ssr: false)                 │
│         Ionic Vue (chrome) + Nuxt UI (contenu)  │
│         valibot pour la validation du formulaire│
└───────────────────────┬─────────────────────────┘
                        │  app/native/  registerPlugin<T>()
                        │  ⇅ JSObject / JSArray uniquement
┌───────────────────────┴─────────────────────────┐
│  plugins/     AuthPlugin · AnalyseRequestPlugin │
│  repository/  AuthRepository · AnalyseRequest…  │
│  ├── network/   OkHttp → senaite.jsonapi        │
│  ├── database/  kormium → SQLite (tasks.db)     │
│  ├── security/  CredentialStore (identifiants)  │
│  └── settings/  SettingsStore (profil, langue)  │
└─────────────────────────────────────────────────┘
```

Règles de couches : les plugins appellent les *repositories*, jamais la base ni le
réseau directement. Les *repositories* sont des `object` Kotlin sans état.

**Le nom du plugin est le contrat entre les deux langages** :
`@CapacitorPlugin(name = "Auth")` côté Kotlin doit correspondre exactement à
`registerPlugin<AuthPlugin>('Auth')` côté TS. Il n'y a aucune génération de code :
l'interface TypeScript est écrite à la main et rien ne vérifie qu'elle correspond
à la forme renvoyée par Kotlin.

## Structure du projet

```
app/                      SPA Nuxt (ssr: false)
├── pages/                login · index · create — chaque racine est un <ion-page>
├── components/analyse/   liste des demandes, formulaire en 4 étapes (modales)
├── composables/          useAuthState (session partagée), useAnalyseRequestForm…
├── native/               registerPlugin — le point d'entrée du pont
├── types/                les interfaces TS des plugins (contrat avec Kotlin)
└── assets/css/           main.css (couches CSS) · ionic.css (jetons de thème)

android/app/src/main/
├── java/com/hybrid/app/
│   ├── HybridApplication.kt   initialise base, identifiants et préférences
│   ├── MainActivity.kt        registerPlugin AVANT super.onCreate()
│   ├── plugins/ repository/ models/ database/ network/ security/ settings/
└── assets/migrations/*.sql    schéma SQLite, un fichier par migration

docs/analyse-request-bika.md   spécification des champs du formulaire
CLAUDE.md                      conventions détaillées (pont natif, CSS, icônes)
```

### Conventions web à connaître

Les trois qui conventions utilisées sont:

- **Icônes** : uniquement des **ionicons**, jamais `i-lucide-*` ni un autre jeu
  Iconify. Le bundle client de Nuxt Icon est vide, donc une icône Iconify serait
  téléchargée au runtime et ne s'afficherait pas dans un APK hors ligne.
- **CSS** : les feuilles d'Ionic sont injectées à la main dans un `@layer ionic`
  placé *sous* Tailwind et Nuxt UI ; `app/assets/css/ionic.css` fait correspondre
  chaque `--ion-color-*` à un jeton `--ui-*`. Ne pas réactiver `ionic.css` dans
  `nuxt.config.ts`.

## Base de données et migrations

La couche données utilise **[kormium](https://github.com/kormium)** (BOM 0.13.0),
pas Room.

Les migrations sont des fichiers SQL dans `android/app/src/main/assets/migrations/`,
une migration par fichier, l'identifiant étant le nom du fichier sans `.sql`,
appliqués par ordre alphabétique.

> **Ne jamais modifier un fichier de migration déjà appliqué.** kormium en calcule
> une empreinte et lèvera `MigrationChecksumException` au démarrage. Pour changer le
> schéma, ajoute un nouveau fichier.


## Build de release

La configuration de signature lit `android/keystore.properties`, qui n'est **pas**
versionné (comme le keystore lui-même). Crée-le à partir de ces clés :

```properties
storeFile=/chemin/absolu/vers/mon-keystore.jks
storePassword=…
keyAlias=…
keyPassword=…
```

```bash
cd android && ./gradlew assembleRelease     # APK dans android/app/release/
```

Si le fichier est absent, le build ne casse pas mais l'APK produit n'est pas signé.

> Sauvegarde le keystore hors du dépôt. Le perdre signifie ne plus jamais pouvoir
> publier de mise à jour de `com.hybrid.app` sur le Play Store.
