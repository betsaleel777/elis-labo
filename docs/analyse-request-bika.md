# Formulaire de demande d'analyse (Analyse Request)

## Légende
Nom du champ / Description du champ / Nature du champ

## Liste des champs d'origine

- **Primary Sample** : Select a sample to create a secondary Sample. *(select)*
- **CC Contact** : The contacts used in CC for email notifications. *(select)*
- **Contact (required)** : Select the primary contact for this sample. *(select)*
- **Emails** : CC Adresses e-mail supplémentaires à notifier. *(text)*
- **Batch Sub-group** : The assigned batch sub group of this request. *(select)*
- **Sample Template** : Select an analysis template for this sample. *(select)*
- **Analysis Profiles** : Select an analysis profile for this sample. *(select)*
- **Date Sampled (required)** : The date when the sample was taken. *(date)*
- **Container** : Select a container for this sample. *(select)*
- **Preservation** : Select the needed preservation for this sample. *(select)*
- **Personne ayant stocké** : Personne ayant conservé l'échantillon. *(select)*
- **Analysis Specification** : Select an analysis specification for this sample. *(select)*
- **Numéro de commande du client** : The client side order number for this request. *(text)*
- **Référence client** : The client side reference for this request. *(text)*
- **ID échantillon du client** : The client side identifier of the sample. *(text)*
- **Sample Condition** : The condition of the sample. *(select)*
- **Conditions environnementales** : The environmental condition during sampling. *(text)*
- **Number of samples** : Number of samples to create with the information provided. *(number)*
- **Client (required)** : Select the client for this sample. *(select)*
- **Date de conservation** : Date de conservation de l'échantillon. *(date)*
- **Publication Specification** : Select an analysis specification that should be used in the sample publication report. *(select)*
- **Sample Point** : Location where the sample was taken. *(select)*
- **Storage Location** : Location where the sample is kept. *(select)*
- **Priorité** : *(select)*
- **composé** : no description. *(checkbox)*
- **Exclus de la facture** : Should the analyses be excluded from the invoice? *(select)*
- **Remarques** : Remarques et commentaires pour cette demande. *(textarea)*
- **Usage interne** : Réserve l'échantillon pour un usage interne. Il ne pourra être accessible que par le personnel du laboratoire et non pour les clients. *(checkbox)*
- **Analyses de laboratoire** : champ select avec groupage des analyses. *(select groupé)*

## Classification en étapes

### Étape 1 : Client et échantillon
- Client *(obligatoire)*
- Contact *(obligatoire)*
- CC Contact
- Emails
- Number of samples
- ID échantillon du client
- Primary Sample *(affiché seulement pour un sous-échantillon)*
- composé

### Étape 2 : Prélèvement et conservation
- Date Sampled *(obligatoire)*
- Sample Point
- Conditions environnementales
- Sample Condition
- Container
- Preservation
- Date de conservation *(affichée seulement si une préservation est choisie)*
- Personne ayant stocké
- Storage Location

### Étape 3 : Analyses
- Analyses de laboratoire
- Sample Template
- Analysis Profiles
- Analysis Specification
- Publication Specification

### Étape 4 : Références et finalisation
- Numéro de commande du client
- Référence client
- Priorité
- Exclus de la facture
- Batch Sub-group
- Remarques
- Usage interne

## Récapitulatif

| Étape | Titre | Nombre de champs | Champs obligatoires |
|-------|-------|------------------|---------------------|
| 1 | Client et échantillon | 8 | Client, Contact |
| 2 | Prélèvement et conservation | 9 | Date Sampled |
| 3 | Analyses | 5 | Au moins une analyse, un modèle ou un profil |
| 4 | Références et finalisation | 7 | Aucun |

Total : 29 champs répartis sur 4 étapes. Les champs optionnels de l'étape 2 et les options avancées de l'étape 4 peuvent être repliés par défaut pour alléger le parcours.

## Validation (table `analyse_requests`)

### Modèle de validation

Les étapes sont **indépendantes** : l'utilisateur peut renseigner l'étape 3 sans avoir
touché l'étape 1. La validation est **interne à chaque étape** — une étape est valide si,
et seulement si, ses propres champs obligatoires sont renseignés et ses propres règles sont
respectées. Aucune étape ne dépend de la validité d'une autre.

Conséquence sur le schéma : **toutes les colonnes métier sont nullable**. À l'instant où une
ligne est écrite, n'importe quel champ peut être vide, y compris `client_uid` ou
`date_sampled`. Les seules colonnes `not null` sont celles qui ont toujours une valeur par
défaut (compteurs, booléens, `status`, horodatages).

Ces règles ne sont pas des `check` SQL : SQLite ne sait pas supprimer une contrainte
(`ALTER TABLE … DROP CONSTRAINT` n'existe pas) et les migrations kormium sont immuables une
fois appliquées (checksum CRC32 → `MigrationChecksumException`). Elles vivent donc dans le
code Kotlin, dans le repository.

### Étape 1 — Client et échantillon

| Champ | Règle |
|-------|-------|
| `client_uid` | **obligatoire**, non vide — « Client obligatoire » |
| `contact_uid` | **obligatoire**, non vide — « Contact obligatoire » |
| `cc_contact_uids` | JSON valide, tableau de chaînes, défaut `[]` |
| `cc_emails` | adresses séparées par `;`, chacune validée séparément |
| `number_of_samples` | `>= 1` — « Au moins un échantillon » |
| `composed` | `0` ou `1` |
| `primary_sample_uid` | renseigné uniquement pour un sous-échantillon |

### Étape 2 — Prélèvement et conservation

| Champ | Règle |
|-------|-------|
| `date_sampled` | **obligatoire**, format ISO `YYYY-MM-DD` — « Date de prélèvement obligatoire » |
| `preservation_date` | renseignée **uniquement si** `preservation_uid` l'est — « Préservation requise avant la date de conservation » |

### Étape 3 — Analyses

| Champ | Règle |
|-------|-------|
| `analysis_service_uids` | JSON valide, tableau de chaînes, défaut `[]` |
| `analysis_profile_uids` | JSON valide, tableau de chaînes, défaut `[]` |

**Au moins une analyse** : `analysis_service_uids` non vide *ou* `sample_template_uid`
*ou* `analysis_profile_uids` non vide — « Choisir au moins une analyse, un modèle ou un
profil ». L'étape n'est pas valide si elle est vide.

### Étape 4 — Références et finalisation

| Champ | Règle |
|-------|-------|
| `priority` | entre `1` (max) et `5` (min), défaut `3` |
| `exclude_from_invoice` | `0` ou `1` |
| `internal_use` | `0` ou `1` |

Aucun champ obligatoire au niveau de l'étape.

### Règles globales — au passage `draft` → `ready`

Vérifiées seulement à la soumission, pas au sein d'une étape, parce qu'elles croisent
plusieurs étapes ou sortent de la base locale :

- **Toutes les étapes valides** : les obligatoires des étapes 1, 2 et 3 réunis.
- **Cohérence client/contact** : `contact_uid` et `cc_contact_uids` doivent appartenir au
  client `client_uid` — vérification contre le référentiel distant, pas en local.

### Invariants techniques

- `status` ∈ `draft` | `ready` | `synced` | `error`.
- `remote_uid` unique quand non nul — garanti en base par l'index partiel
  `idx_analyse_requests_remote`, seule contrainte d'unicité conservée dans le DDL (un
  `CREATE INDEX` reste supprimable par `DROP INDEX` dans une migration ultérieure). Elle
  protège contre un double envoi au serveur.
- `updated_at` doit être réécrit à chaque `update` : le `default(current_timestamp)` ne
  couvre que l'insertion.

### Rappel kormium

Le `Table`/`Entity` Kotlin ne décrit que la conversion de valeurs, pas le DDL : **rien ne
vérifie à la compilation** que les noms et types des `Column` correspondent au
`CREATE TABLE`. Un écart ne se voit qu'à l'exécution. Les colonnes nullable doivent être
déclarées `Column.Text().nullable()` côté Kotlin, sinon la lecture d'un brouillon incomplet
lève une erreur de mapping.
