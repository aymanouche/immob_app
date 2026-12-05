# Horizon Immobilier Maroc

Application métier d’une agence immobilière marocaine (Fès, Casablanca, Rabat, Marrakech, Tanger, Meknès), prix en dirhams (DH) : mandats, visites, offres et compromis. Le backend est une API Spring Boot. Le frontend est une application Angular séparée.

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
cd C:\immob_app-main
docker compose up -d
cd backend
mvn spring-boot:run
```

Dans un second terminal :

```powershell
cd C:\immob_app-main\frontend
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
| admin@horizon.ma | Horizon#2026 | Administrateur |
| ayman@horizon.ma | Agent#2026 | Agent (Fès, Rabat) |
| yassine@horizon.ma | Agent#2026 | Agent (Casablanca, Marrakech, Tanger, Meknès) |
| salma@horizon.ma | Client#2026 | Cliente |
| amine@horizon.ma | Client#2026 | Client |

L’écran de connexion permet de remplir le formulaire d’un clic sur l’un de ces comptes.

**Réinitialiser les données de démonstration.** `DemoDataLoader` crée chaque compte manquant, mais n’insère le reste (biens, visites, offres, contrats) que si la table des biens est vide. Pour repartir d’un jeu de données neuf et cohérent : `docker compose down -v`, puis `docker compose up -d` et relancer le backend.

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

1. Ayman (agent) confirme la visite de Salma sur l’appartement de la Route Immouzer, puis traite sa contre-proposition.
2. Salma accepte ou retire cette contre-proposition depuis Offres.
3. Yassine envoie en signature le contrat du loft de Guéliz, à Marrakech ; Ahmed (administrateur) consulte le journal, le classement des agents et désactive un compte.
4. Amine suit son offre en étude sur la maison de la Route de Sefrou, à Fès.

Côté Angular : `cd frontend` puis `npm test` (Karma, nécessite Chrome).

## Documentation

Le rapport technique, les cas d’utilisation, le modèle de données et les diagrammes du processus sont dans `docs/rapport-technique.md`. Les sources des diagrammes (Mermaid) sont dans `docs/diagrammes/`. GitHub les affiche directement.

## Dépannage

| Symptôme | Cause probable |
| --- | --- |
| `Communications link failure` au démarrage du backend | MySQL n’est pas prêt : `docker compose ps`, attendre l’état `healthy` |
| Page de connexion qui répond « La requête n’a pas abouti » | Le backend n’est pas lancé sur le port 8080 |
| Port 3306 déjà pris | Un MySQL local tourne : l’arrêter ou changer le port dans `docker-compose.yml` et dans `application.yml` |
| `ng` introuvable | `npm install` n’a pas été fait dans `frontend` |

## Photos des annonces

Les annonces de démonstration HZ-2026-1001 à 1010 affichent une photo distante (Unsplash), il faut donc une connexion Internet. Toute annonce sans photo, ou dont l’image ne charge pas, affiche une illustration cohérente avec son type de bien (appartement, maison, studio, loft, local, terrain). Pour associer une vraie photo à une annonce, ajouter son URL dans `frontend/src/app/core/photos.ts`. Utiliser uniquement des images libres de droits ou dont vous détenez l’autorisation.
