# Prochaines étapes de développement

Notes de cadrage — à affiner avant implémentation. Ordre non définitif.

## 1. Modification d'une demande non encore envoyée

Permettre de rouvrir et d'éditer une demande d'analyse tant qu'elle n'a pas été
transmise au serveur.

- Condition d'édition : la demande est modifiable uniquement si son `status`
  local la place avant l'envoi (brouillon / en attente). Une fois envoyée et
  acquittée par le serveur, elle devient en lecture seule.
- Réutiliser le formulaire de création (`app/pages/create.vue` +
  `useAnalyseRequestForm`) en mode édition, pré-rempli depuis la base locale.
- Côté Kotlin : méthode de mise à jour dans le repository + méthode de plugin
  dédiée, plutôt qu'un nouvel insert.

## 2. Éviter les doublons — copie de l'UID serveur en local (à discuter)

Quand le serveur accuse réception d'une demande, il renvoie un UID. L'idée est
de stocker cet UID sur la ligne locale pour que la demande ne puisse plus être
renvoyée ni recréée.

Points à trancher :

- Colonne `server_uid` nullable sur `analyse_requests`, remplie à l'acquittement
  (migration SQL à ajouter, jamais éditer un fichier déjà appliqué).
- Que faire si l'envoi réussit côté serveur mais que la réponse se perd ? Faut-il
  une clé d'idempotence générée en local et envoyée avec la demande ?
- La présence d'un `server_uid` doit-elle être la source de vérité de l'état
  « envoyée », ou reste-t-on sur la seule colonne `status` ?
- Comportement en cas de conflit : UID déjà présent localement sur une autre ligne.

## 3. Fonctionnalités de la liste

- Recherche plein texte sur les champs utiles (client, identifiant, échantillon…).
- Filtre par `status`.
- Combinaison recherche + filtre, et état vide explicite.
- Filtrage réalisé côté Kotlin (requête SQL) plutôt qu'en JS, pour rester tenable
  quand le volume grandit.

## 4. Actions groupées sur la liste

- Mode sélection multiple dans `app/components/analyse/RequestList.vue`.
- Suppression groupée (avec confirmation).
- Envoi groupé des demandes sélectionnées, avec retour par élément : ce qui est
  parti, ce qui a échoué et pourquoi.
- Les actions disponibles dépendent du `status` des éléments sélectionnés
  (on ne supprime ou ne renvoie pas une demande déjà transmise).

## 5. Mise à jour manuelle des données locales

Bouton de rafraîchissement déclenché par l'utilisateur, qui retélécharge les
données de référence depuis le labo vers SQLite.

- Périmètre : **tout sauf les `analyseRequest`** — profils d'analyse, contacts du
  labo, spécifications, clients, etc. Les demandes d'analyse locales ne sont
  jamais écrasées par le serveur.
- Téléchargement seul : aucune donnée locale n'est poussée pendant cette
  opération.
- Prévoir l'indication de progression et la gestion de l'échec réseau
  (la base locale doit rester cohérente si la mise à jour échoue en cours).
