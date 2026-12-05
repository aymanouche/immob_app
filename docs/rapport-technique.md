# Rapport technique — Horizon Immobilier Maroc

Projet intégrateur « Développement Web et JEE » — Spring Boot et Angular. Domaine : immobilier au Maroc (Horizon Immobilier Maroc, prix en dirhams).

## 1. Besoin et périmètre

Une agence immobilière de taille moyenne suit ses mandats, ses visites et ses négociations dans des tableurs et des mails. Résultat : des offres concurrentes qui se croisent, des visites sans compte rendu, aucune trace de qui a décidé quoi.

Horizon Immobilier Maroc remplace cet outillage par une application web avec trois profils :

| Profil | Besoin |
| --- | --- |
| Administrateur | Ouvrir, modifier et désactiver les comptes ; contrôler le journal |
| Agent | Gérer ses mandats, les dossiers clients, les visites, les offres et les compromis |
| Client | Parcourir les annonces, demander une visite, déposer une offre, suivre son dossier |

Hors périmètre : paiement en ligne, signature électronique réelle, envoi d'e-mails, gestion de photos.

## 2. Architecture

```mermaid
flowchart LR
  subgraph Navigateur
    NG["Angular 19<br/>pages · services · guards · interceptor"]
  end
  subgraph Backend["Spring Boot 3.4 (API REST)"]
    F["JwtAuthFilter<br/>(401 / 403)"] --> CT["Contrôleurs REST<br/>@PreAuthorize"]
    CT --> SV["Services<br/>règles métier · @Transactional"]
    SV --> RP["Repositories<br/>Spring Data JPA"]
    SV --> TR["Traces<br/>journal + notifications"]
  end
  DB[(MySQL 8.4)]
  SW["Swagger UI<br/>/swagger-ui.html"]
  NG -- "HTTP JSON + Bearer JWT" --> F
  RP --> DB
  TR --> DB
  SW -.-> CT
```

- **Frontend** : Angular 19, composants autonomes, signaux, formulaires réactifs, routes protégées par `authGuard` et `roleGuard`, `HttpInterceptor` qui ajoute le jeton et renvoie vers la connexion sur 401. Tous les appels HTTP passent par des services (`core/agence.service.ts`).
- **Backend** : Spring Boot 3.4 / Java 17. Couches : entités (`domain`), repositories (`repo`), services (`service`), contrôleurs (`web`), DTO en `record` (`web/dto`). Les règles métier vivent dans les services, jamais dans les contrôleurs.
- **Base** : MySQL 8.4 via Docker. Les tests utilisent H2 en mémoire.
- **Documentation d'API** : springdoc-openapi, Swagger UI sur `/swagger-ui.html`, JSON sur `/v3/api-docs`.

## 3. Cas d'utilisation

```mermaid
flowchart LR
  classDef acteur fill:#1b332c,color:#f6f1e8,stroke:#1b332c
  classDef cas fill:#f7f1e7,stroke:#8d6b32,color:#241f1a
  C([Client]):::acteur
  A([Agent]):::acteur
  D([Administrateur]):::acteur
  subgraph Plateforme["Horizon Immobilier Maroc"]
    direction TB
    U1["Se connecter / se déconnecter"]:::cas
    U2["Consulter le catalogue et filtrer"]:::cas
    U3["Demander une visite"]:::cas
    U4["Déposer / retirer une offre"]:::cas
    U5["Accepter une contre-proposition"]:::cas
    U6["Suivre ses compromis"]:::cas
    U7["Lire ses notifications"]:::cas
    U8["Gérer ses biens - mandat, publication"]:::cas
    U9["Gérer les dossiers clients"]:::cas
    U10["Confirmer et clôturer les visites"]:::cas
    U11["Étudier, contre-proposer, accepter, refuser une offre"]:::cas
    U12["Conduire le compromis jusqu'à la signature"]:::cas
    U13["Consulter le journal"]:::cas
    U14["Gérer les comptes et les rôles"]:::cas
    U15["Désactiver un compte"]:::cas
    U16["Consulter le tableau de bord"]:::cas
  end
  C --> U1 & U2 & U3 & U4 & U5 & U6 & U7 & U16
  A --> U1 & U2 & U8 & U9 & U10 & U11 & U12 & U13 & U7 & U16
  D --> U1 & U14 & U15 & U13 & U2 & U16
```

## 4. Modèle de données

```mermaid
classDiagram
  direction LR
  class Utilisateur {
    +Long id
    +String email UK
    +String motDePasse BCrypt
    +String prenom
    +String nom
    +Role role
    +boolean actif
    +int tokenVersion
  }
  class Client {
    +Long id
    +String email UK
    +TypeClient type
    +String notes
  }
  class Bien {
    +Long id
    +String reference UK
    +String titre
    +TypeBien type
    +StatutBien statut
    +BigDecimal prix
    +BigDecimal surface
    +String dpe
  }
  class Visite {
    +Long id
    +LocalDateTime dateHeure
    +StatutVisite statut
    +String compteRendu
  }
  class Offre {
    +Long id
    +BigDecimal montant
    +BigDecimal montantContre
    +StatutOffre statut
    +LocalDate dateExpiration
  }
  class Contrat {
    +Long id
    +String reference UK
    +StatutContrat statut
    +BigDecimal prixFinal
    +LocalDate dateSignature
  }
  class Journal {
    +Long id
    +String action
    +String cibleType
    +Long cibleId
    +String detail
    +LocalDateTime creeLe
  }
  class Notification {
    +Long id
    +TypeNotification type
    +String titre
    +boolean lue
  }
  Utilisateur "1" --> "0..*" Bien : agent responsable
  Utilisateur "1" --> "0..1" Client : compte
  Utilisateur "1" --> "0..*" Client : agent référent
  Bien "1" --> "0..*" Visite
  Bien "1" --> "0..*" Offre
  Client "1" --> "0..*" Visite
  Client "1" --> "0..*" Offre
  Offre "1" --> "0..1" Contrat
  Bien "1" --> "0..*" Contrat
  Client "1" --> "0..*" Contrat
  Utilisateur "1" --> "0..*" Journal : auteur
  Utilisateur "1" --> "0..*" Notification : destinataire
```

Intégrité :

- unicité : e-mail du compte, e-mail du dossier client, référence de bien, référence de compromis, un seul compromis par offre ;
- un dossier client peut être rattaché à un compte (`compte_id` unique) ; un compte `CLIENT` reçoit automatiquement son dossier ;
- le script `backend/src/main/resources/db/schema.sql` recrée le schéma ; sinon Hibernate le crée au premier démarrage (`ddl-auto: update`) et `DemoDataLoader` insère le jeu de démonstration.

## 5. Processus métier principal : de la visite au compromis signé

Quatre objets ont un cycle de vie, et leurs transitions s'enchaînent.

```mermaid
stateDiagram-v2
  direction LR
  state "Bien" as B {
    [*] --> BROUILLON
    BROUILLON --> PUBLIE : publier (description complète)
    PUBLIE --> SOUS_OFFRE : offre acceptée
    SOUS_OFFRE --> COMPROMIS : envoi en signature
    COMPROMIS --> VENDU : signature
    COMPROMIS --> PUBLIE : annulation du compromis
    PUBLIE --> RETIRE : retirer
    BROUILLON --> RETIRE : retirer
  }
```

```mermaid
stateDiagram-v2
  direction LR
  [*] --> SOUMISE : le client dépose (≥ 50 % du prix, échéance ≤ 90 j)
  SOUMISE --> EN_ETUDE : l'agent étudie
  SOUMISE --> CONTRE_PROPOSITION : l'agent contre-propose
  EN_ETUDE --> CONTRE_PROPOSITION : l'agent contre-propose
  CONTRE_PROPOSITION --> ACCEPTEE : le client accepte
  SOUMISE --> ACCEPTEE : l'agent accepte
  EN_ETUDE --> ACCEPTEE : l'agent accepte
  SOUMISE --> REFUSEE : refus motivé / offre concurrente acceptée
  EN_ETUDE --> REFUSEE
  CONTRE_PROPOSITION --> REFUSEE : retrait du client
  ACCEPTEE --> [*] : compromis brouillon créé
  REFUSEE --> [*]
```

```mermaid
stateDiagram-v2
  direction LR
  state "Visite" as V {
    [*] --> DEMANDEE
    DEMANDEE --> CONFIRMEE : l'agent confirme
    CONFIRMEE --> REALISEE : compte rendu (créneau passé)
    CONFIRMEE --> NON_PRESENTEE : client absent
    DEMANDEE --> ANNULEE : motif
    CONFIRMEE --> ANNULEE : motif
  }
  state "Compromis" as K {
    [*] --> BROUILLON
    BROUILLON --> EN_SIGNATURE : envoyer en signature
    EN_SIGNATURE --> SIGNE : marquer signé
    BROUILLON --> ANNULE : motif
    EN_SIGNATURE --> ANNULE : motif
  }
```

Conditions vérifiées avant chaque transition (dans les services, avec `@Transactional`) :

- **Publication d'un bien** : description d'au moins 40 caractères, nombre de pièces renseigné ; un agent ne gère que ses propres biens (403 sinon).
- **Visite** : bien publié, date dans le futur, pas d'autre créneau à moins de 45 minutes sur le même bien, une seule visite en cours par client et par bien ; la clôture exige un créneau déjà passé et un compte rendu d'au moins 10 caractères.
- **Offre** : bien publié et sans offre déjà retenue, porteur de type acheteur, montant d'au moins 50 % du prix affiché, échéance à 90 jours au plus, une seule offre ouverte par client et par bien.
- **Acceptation d'une offre** (opération multi-tables, transactionnelle) : les autres offres ouvertes du même bien passent à « refusée », le bien passe « sous offre », un compromis brouillon est créé, les personnes concernées sont notifiées. Si une étape échoue, rien n'est enregistré.
- **Compromis** : envoi en signature (bien « compromis »), signature (bien « vendu »), annulation (bien republié).

Chaque transition écrit une ligne dans la table `journal` (auteur, date, action, cible, détail) et crée une notification interne pour les destinataires concernés.

## 6. Sécurité

- **Mécanisme retenu : JWT stateless.** L'API ne garde pas de session serveur, ce qui convient à une application Angular indépendante. Le jeton est signé (HS256), valable 12 heures, envoyé dans `Authorization: Bearer`.
- **Révocation** : chaque compte a un `tokenVersion` inscrit dans le jeton. La déconnexion, la désactivation et le changement de mot de passe incrémentent cette version : l'ancien jeton répond 401 immédiatement.
- **Mots de passe** : BCrypt, jamais renvoyés dans une réponse ni dans un log. Règle : 8 caractères minimum, une lettre, un chiffre.
- **Autorisation** : `@PreAuthorize` sur les contrôleurs, plus des contrôles de propriété dans les services (un client ne voit que ses visites, offres et compromis ; un agent ne gère que ses biens). Masquer un bouton dans Angular n'est qu'un confort.
- **Erreurs** : 401 (non authentifié ou jeton invalide), 403 (droit insuffisant), 400 (saisie invalide, avec le détail par champ), 404, 405, 409 (donnée liée), 422 (règle métier refusée). Format unique `{"message": "...", "champs": {...}}` géré dans `GlobalExceptionHandler`.
- **Moindre privilège** : la matrice ci-dessous.

| Fonction | Client | Agent | Admin |
| --- | :-: | :-: | :-: |
| Consulter le catalogue | oui | oui | oui |
| Créer / modifier un bien | non | ses biens | tous |
| Dossiers clients | non | oui | oui |
| Demander une visite | oui | oui (pour un client) | oui |
| Confirmer / clôturer une visite | non | oui | oui |
| Déposer une offre | oui | oui (pour un client) | oui |
| Étudier, contre-proposer, accepter, refuser | non | oui | oui |
| Accepter une contre-proposition, retirer son offre | oui | non | non |
| Compromis (signature, annulation) | lecture des siens | oui | oui |
| Journal | non | oui | oui |
| Comptes utilisateurs | non | non | oui |

## 7. Recherche, filtres, tri, pagination

La pagination est faite côté serveur (`page`, `taille`, `tri`, `sens`) sur toutes les listes. Les biens se filtrent par mot-clé, statut, type, ville, fourchette de prix et surface minimale, et se trient par prix, surface, ville ou date d'arrivée. Un message explicite s'affiche quand rien ne correspond. Les champs de tri sont limités à une liste blanche pour éviter toute injection.

## 8. Tableau de bord

Chaque profil a un tableau de bord différent, calculé sur les données réelles :

- **Administrateur et agent** : biens publiés, visites à confirmer, offres en cours, valeur des compromis en préparation ; graphique « visites sur six mois » ; raccourcis vers le catalogue, les comptes ou le journal.
- **Client** : visites à venir, offres en cours, annonces publiées ; graphique de la répartition de ses offres par statut ; raccourcis vers les annonces, ses visites et ses offres.

## 9. Tests

| Classe | Ce qui est vérifié |
| --- | --- |
| `ProcessusVenteTest` | Parcours complet : publication, visite, plancher d'offre, acceptation qui refuse les offres concurrentes, compromis jusqu'à « vendu », recherche paginée, tableau de bord |
| `SecuriteComptesTest` | Droits par rôle (comptes, journal, clients), création de compte et refus des doublons / mots de passe faibles / e-mails invalides, désactivation qui coupe le jeton, déconnexion, jeton falsifié, administrateur qui ne peut pas se désactiver, validation par champ, bien d'un collègue interdit (403), ressource inconnue (404), OpenAPI public |
| `labels.spec.ts`, `auth.service.spec.ts` | Formats d'affichage, session Angular, messages d'erreur |

Commandes : `mvn test` dans `backend`, `npm test` dans `frontend`.

## 10. Difficultés rencontrées et perspectives

- **Acceptation d'une offre** : plusieurs tables changent à la fois et d'autres offres sont refusées au passage. Tout est dans une seule transaction pour éviter un bien « sous offre » sans compromis.
- **Révocation des jetons** : un JWT ne s'annule pas seul. La version de session portée par le compte règle le problème sans liste noire.
- **Perspectives** : envoi d'e-mails réels, photos des biens, agenda partagé, export PDF du compromis, refresh token, rate limiting sur la connexion.

## 11. Conformité au cahier des charges

| Exigence | Réalisation |
| --- | --- |
| 4 entités métier reliées | Bien, Client, Visite, Offre, Contrat (+ Utilisateur, Journal, Notification) |
| 3 rôles aux droits différents | Administrateur, Agent, Client (matrice §6) |
| CRUD | Biens, clients, comptes ; visites et offres créées puis pilotées par transitions |
| Processus multi-étapes | Visite → offre → compromis → vente (§5) |
| Recherche, filtres, tri, pagination serveur | §7 |
| Tableau de bord ≥ 3 indicateurs + graphique | §8 |
| Swagger / OpenAPI | `/swagger-ui.html` |
| Sécurité vérifiée côté backend | JWT, `@PreAuthorize`, tests §9 |
| Traces (auteur, date, action) | Table `journal`, page Journal |
| Notifications internes | Table `notification`, page Messages avec compteur |
| Jeu de démonstration et script SQL | `DemoDataLoader`, `schema.sql` |
| Secrets hors dépôt | `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` surchargeables par variables d'environnement |
