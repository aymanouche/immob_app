# Agence Horizon

Application métier d’une agence immobilière lyonnaise : mandats, visites, offres et compromis. Le backend est une API Spring Boot. Le frontend est une application Angular séparée.

Le domaine retenu est l’immobilier, conformément au cahier des charges du projet intégrateur (Spring Boot, Spring MVC, Spring Data JPA, Spring Security, Angular).

## Rôles

| Profil | Ce qu’il peut faire |
| --- | --- |
| Administrateur | Comptes (création, modification, désactivation), tout le catalogue, journal complet |
| Agent | Ses biens, les clients, les visites et les offres de son portefeuille, les compromis |
| Client | Annonces publiées, demande de visite, dépôt et retrait d’offre, suivi de ses compromis |

Les contrôles sont appliqués dans Spring Security (`@PreAuthorize` et règles dans les services). Masquer un bouton dans Angular ne suffit pas.

## Processus de vente

1. L’agent enregistre un bien en brouillon, puis le publie si la description est complète.
2. Un acheteur demande une visite. L’agent confirme, puis saisit le compte rendu une fois le créneau passé.
3. L’acheteur dépose une offre (au moins 50 % du prix, échéance sous 90 jours).
4. L’agent étudie, contre-propose, accepte ou refuse. L’acceptation est transactionnelle : les autres offres ouvertes du même bien sont refusées, le bien passe « sous offre », un compromis brouillon est créé.
5. Le compromis part en signature (bien « compromis »), puis est signé (bien « vendu »). L’annulation republie le bien.

Chaque transition est écrite dans le journal (auteur, date, action). Les personnes concernées reçoivent une notification interne.

## Lancer l’application

Prérequis : JDK 17, Maven, Node.js 20+, Docker.

```powershell
cd C:\Users\Utilisateur\Projects\agence-horizon
docker compose up -d
cd backend
mvn spring-boot:run
```

Dans un second terminal :

```powershell
cd C:\Users\Utilisateur\Projects\agence-horizon\frontend
npm install
npm start
```

- Application : http://localhost:4200
- API : http://localhost:8080
- Swagger : http://localhost:8080/swagger-ui.html

MySQL écoute sur le port 3306 (`agence_horizon` / utilisateur `horizon` / mot de passe `horizon`). Ces valeurs sont locales. En déploiement, surcharger `DB_USER`, `DB_PASSWORD` et `JWT_SECRET` (32 caractères minimum).

Au premier démarrage, Hibernate crée les tables et `DemoDataLoader` insère le jeu de démonstration. Le script `backend/src/main/resources/db/schema.sql` permet de recréer le schéma à la main.

## Comptes de démonstration

| Email | Mot de passe | Rôle |
| --- | --- | --- |
| helene.caron@horizon-lyon.fr | Horizon#2026 | Administratrice |
| camille.martin@horizon-lyon.fr | Agent#2026 | Agente |
| julien.bernard@horizon-lyon.fr | Agent#2026 | Agent |
| ines.dupont@horizon-lyon.fr | Client#2026 | Acheteuse |
| marc.morel@horizon-lyon.fr | Client#2026 | Acheteur |

Les mots de passe sont stockés avec BCrypt. Ils ne sortent jamais dans les réponses JSON.

## Authentification

JWT stateless, envoyé en `Authorization: Bearer`. Le jeton porte une version de session. La déconnexion et la désactivation incrémentent cette version : l’ancien jeton répond 401. Un accès sans droit répond 403.

## Tests

```powershell
cd backend
mvn test
```

`ProcessusVenteTest` couvre l’authentification, le refus d’accès client sur la création d’un bien, la publication, la visite, le plancher d’offre, l’acceptation qui refuse les offres concurrentes, le passage du compromis jusqu’à la vente, la recherche paginée et le tableau de bord.

## Scénarios de démonstration

1. Camille confirme la visite d’Inès sur la Croix-Rousse, puis traite la contre-proposition.
2. Inès accepte ou retire cette contre-proposition depuis Offres.
3. Julien envoie en signature le compromis du loft Confluence, ou Hélène consulte le journal et désactive un compte.
4. Marc suit son offre en étude sur la maison de Tassin.

Le rapport, les cas d’utilisation et le processus sont dans `docs/rapport-technique.md`.
