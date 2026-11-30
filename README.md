# Boutique en ligne en microservices

Projet du cours 8INF957 – Programmation objet avancée (UQAC).
Équipe : **Inès ROBIN** · **Aliona VANDAMME** · **Tristan CHARTIER**

Une boutique en ligne découpée en **4 microservices Java (Spring Boot)**, chacun avec sa
propre base de données H2, derrière une passerelle **Nginx**. Tout se lance avec **Docker Compose**.

## Les services

| Service | Port interne | Rôle | Responsable |
| --- | --- | --- | --- |
| nginx | 80 (seul port publié) | Passerelle API (API Gateway) + pages du frontend | Inès |
| user-service | 3001 | Comptes, connexion, jetons JWT | Inès |
| product-service | 3002 | Catalogue et stock | Aliona |
| order-service | 3003 | Commandes | Tristan |
| payment-service | 3004 | Paiement simulé (refusé au-delà de 1 000 €) | Tristan |

Seul Nginx est joignable depuis l'extérieur : les services ne sont accessibles que
dans le réseau interne Docker (`app-network`).

## Prérequis

- **Pour lancer la boutique** : Docker Desktop (ou Docker + Docker Compose v2). Rien d'autre.
- **Pour développer et lancer les tests unitaires** : Java 17.
- **Pour le test de bout en bout** : Git Bash (Windows) ou un terminal Linux / macOS, et `jq`.

## Lancer la boutique

```bash
cp .env.example .env
# ouvrir .env et remplacer la valeur de JWT_SECRET (au moins 32 caractères)

docker compose up --build
```

La première construction prend plusieurs minutes (téléchargement de Maven et des dépendances).

Ouvrir ensuite **http://localhost**

| Commande | Effet |
| --- | --- |
| `docker compose up --build` | construit et lance tout |
| `docker compose up -d` | lance en arrière-plan |
| `docker compose logs -f user-service` | suit le journal d'un service |
| `docker compose down` | arrête tout (les données sont gardées) |
| `docker compose down -v` | arrête tout et efface les bases |

Si le port 80 est déjà utilisé sur votre machine, remplacez `"80:80"` par `"8080:80"`
dans `docker-compose.yml`, et utilisez http://localhost:8080.

## Tester

**Tests unitaires et d'intégration** d'un service (JUnit 5, Mockito, MockMvc) :

```bash
cd user-service
./mvnw test          # sous PowerShell : .\mvnw.cmd test
```

**Test de bout en bout**, à travers Nginx (la boutique doit tourner) :

```bash
bash tests/e2e.sh
```

Le script affiche OK ou KO pour chaque vérification, puis un total.

## Essayer l'API à la main

```bash
# Inscription
curl -X POST http://localhost/api/users/register -H "Content-Type: application/json" \
  -d '{"email":"demo@boutique.fr","password":"demo1234","nom":"Demo"}'

# Connexion : renvoie {"token":"..."}
curl -X POST http://localhost/api/users/login -H "Content-Type: application/json" \
  -d '{"email":"demo@boutique.fr","password":"demo1234"}'

# Profil (remplacer JETON par le jeton reçu)
curl http://localhost/api/users/me -H "Authorization: Bearer JETON"
```

## Organisation du code

Chaque service suit la même architecture en trois couches :

```
src/main/java/com/boutique/<service>/
  controller/   couche HTTP (@RestController) : les routes
  service/      couche métier (@Service) : les règles
  repository/   couche données (Spring Data JPA) : l'accès à la base
  model/        les entités (@Entity) = les tables
  dto/          ce qui entre et sort en JSON (records)
  erreur/       les erreurs métier et leur traduction en codes HTTP
src/test/java/  tests unitaires et d'intégration
```

## Règles de l'équipe

- Une branche par personne, fusion dans `main` par pull request.
- `main` doit toujours démarrer avec `docker compose up --build`.
- On ne change jamais une route du contrat d'API sans prévenir les deux autres.
- Jamais de fichier `.env` ni de mot de passe sur GitHub (seul `.env.example` y est).
