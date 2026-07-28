# RAM Voix Client

Application Spring Boot 3 / Thymeleaf pour une plateforme Royal Air Maroc permettant aux clients de proposer des idees, voter, consulter les idees publiees et aux administrateurs de moderer les contributions.

## Prerequis

- Java 17
- Maven
- PostgreSQL

L'application ecoute sur :

```text
http://localhost:8081
```

## Configuration securisee

Les secrets ne doivent pas etre stockes dans le code. Configure les variables d'environnement suivantes avant de lancer l'application :

```text
DB_URL
DB_USERNAME
DB_PASSWORD
ADMIN_INITIALIZATION_ENABLED
ADMIN_EMAIL
ADMIN_INITIAL_PASSWORD
RATE_LIMIT_LOGIN_MAX_ATTEMPTS
RATE_LIMIT_LOGIN_WINDOW_MINUTES
RATE_LIMIT_REGISTRATION_MAX_ATTEMPTS
RATE_LIMIT_REGISTRATION_WINDOW_MINUTES
RATE_LIMIT_WRITE_MAX_ATTEMPTS
RATE_LIMIT_WRITE_WINDOW_MINUTES
RATE_LIMIT_ADMIN_MAX_ATTEMPTS
RATE_LIMIT_ADMIN_WINDOW_MINUTES
SECURE_COOKIES
SESSION_TIMEOUT
```

Copie `.env.example` comme reference seulement. Ne commit jamais un vrai fichier `.env`.

## Base de donnees

Creer une base PostgreSQL :

```sql
CREATE DATABASE ram_voix_client;
```

Recommandation production : utiliser un utilisateur PostgreSQL dedie avec privileges minimaux, pas le super-utilisateur `postgres`.

Exemple de privileges a adapter sans commiter de mot de passe :

```sql
CREATE USER ram_voix_client_app WITH PASSWORD '<mot-de-passe-fort>';
GRANT CONNECT ON DATABASE ram_voix_client TO ram_voix_client_app;
GRANT USAGE, CREATE ON SCHEMA public TO ram_voix_client_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO ram_voix_client_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO ram_voix_client_app;
```

En local, si Hibernate doit creer ou mettre a jour les tables :

```text
JPA_DDL_AUTO=update
```

En production, preferer des migrations controlees et une valeur plus stricte.

## Premier administrateur

Le compte administrateur initial n'a plus de mot de passe code en dur.

Pour l'activer au premier lancement :

```text
ADMIN_INITIALIZATION_ENABLED=true
ADMIN_EMAIL=<email-admin>
ADMIN_INITIAL_PASSWORD=<mot-de-passe-fort>
```

Si l'administrateur existe deja, son mot de passe n'est pas modifie au demarrage. Apres creation, tu peux remettre `ADMIN_INITIALIZATION_ENABLED=false`.

## Lancement

Configurer les variables d'environnement, puis :

```bash
mvn spring-boot:run
```

Ouvrir :

```text
http://localhost:8081
```

## Tests

```bash
mvn test
mvn clean verify
```

Les tests utilisent H2 avec le profil `test`, sans dependance a la base PostgreSQL locale.

## Rate limiting

Le serveur applique des limites cote backend :

- login : maximum strict de tentatives echouees par fenetre de temps, cle par email normalise + IP
- inscription : limite separee
- actions client : limite sur les endpoints d'ecriture
- actions admin : limite separee

Quand une limite est depassee, la reponse est `429 Too Many Requests` avec un header `Retry-After` quand applicable.

## Notes de securite production

- Utiliser HTTPS et activer `SECURE_COOKIES=true`
- Ne jamais commiter `.env`, mots de passe, cles ou dumps de base
- Changer/rotater tout secret deja expose
- Utiliser des mots de passe forts et uniques
- Desactiver les logs SQL en production
- Mettre en place des migrations SQL controlees
- Surveiller les logs de securite sans y stocker de donnees sensibles
- Executer regulierement un scan de dependances
