# collector-antifraude

Microservice **antifraude** de la plateforme Collector.shop. Analyse de chaque changement de prix pour repérer les prix anormaux.

Il fait partie de la version 1 (prototype) de Collector. L'infrastructure, le déploiement sur Kubernetes, la documentation d'architecture et la backlog sont dans le dépôt [collector-app](https://github.com/Mathys97459/collector-app).

## Méthode de travail

Une user story = une issue dans collector-app = une branche = une pull request. Commits au format Conventional Commits. Détails : [conventions](https://github.com/Mathys97459/collector-app/blob/main/docs/conventions.md).

## Contrat d'intégration (antifraude interne ou achetée)

L'antifraude ne reçoit rien en direct du service articles : elle s'abonne au topic Kafka `article.prix-modifie` dans son propre groupe de consommateurs (`antifraude`). Un outil acheté peut la remplacer, ou tourner à côté, en lisant le même topic dans un autre groupe, sans aucune modification du service articles.

Message (clé = identifiant de l'article, valeur JSON) :

| Champ | Type | Exemple |
|---|---|---|
| `articleId` | UUID | `3f1c…` |
| `vendeurId` | texte (identifiant Keycloak) | `8a2e…` |
| `categorieId` | UUID | `91b0…` |
| `titre` | texte | `Montre Lip 1970` |
| `ancienPrix` | décimal, euros | `300.00` |
| `nouveauPrix` | décimal, euros | `250.00` |
| `modifieLe` | date ISO 8601 (UTC) | `2026-12-29T10:00:00Z` |

Garanties : au moins une livraison, ordre conservé pour un même article, rejeu possible depuis le début du topic. L'antifraude interne ignore un événement déjà analysé (même article et même date).
