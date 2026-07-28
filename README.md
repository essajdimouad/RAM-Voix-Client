# RAM Voix Client

Application web Spring Boot developpee dans le cadre d'un projet de stage.

Le projet propose une plateforme de participation client inspiree de Royal Air Maroc. Les clients peuvent creer un compte, proposer des idees d'amelioration, consulter les idees publiees et voter. Les administrateurs disposent d'un espace de moderation pour gerer les idees, les categories, les mots interdits, les utilisateurs et les statistiques.

## Objectif du projet

L'objectif est de centraliser la voix du client dans une application web simple et securisee :

- recueillir les suggestions des clients
- publier les idees valides
- permettre aux clients de voter pour les idees utiles
- aider l'administrateur a moderer les contributions
- suivre les statistiques principales de la plateforme

## Fonctionnalites principales

### Espace public

- Page d'accueil
- Consultation des idees publiees
- Recherche d'idees par mot-cle
- Filtrage par categorie
- Tri par idees recentes ou plus votees
- Redirection vers connexion pour voter

### Espace client

- Inscription avec confirmation du mot de passe
- Connexion securisee
- Option afficher / masquer le mot de passe
- Dashboard client
- Soumission d'une nouvelle idee
- Vote et annulation de vote
- Recherche dans les idees du dashboard
- Consultation des notifications
- Modification du profil
- Deconnexion depuis le menu et la barre laterale

### Espace administrateur

- Dashboard administrateur
- Consultation et moderation des idees
- Changement de statut d'une idee
- Gestion des categories
- Gestion des mots interdits
- Liste des utilisateurs
- Bannissement / reactivation des comptes clients
- Page statistiques
- Protection des comptes administrateurs contre le bannissement

## Statuts des idees

Une idee peut avoir plusieurs statuts :

- `CREEE`
- `BLOQUEE_AUTOMATIQUE`
- `PUBLIEE`
- `EN_COURS_ETUDE`
- `ACCEPTEE`
- `REFUSEE`
- `ARCHIVEE`

Les idees contenant des mots interdits peuvent etre bloquees automatiquement.

## Page statistiques

La page statistiques permet a l'administrateur de voir :

- le nombre total d'idees
- le nombre d'idees publiees
- le nombre d'idees refusees
- le nombre de clients
- les 5 idees les plus votees
- la repartition des idees par statut

## Securite

Le projet integre plusieurs protections :

- Spring Security
- mots de passe hashes avec BCrypt
- protection CSRF
- rate limiting sur les actions sensibles
- validation cote serveur
- pages d'erreur personnalisees
- blocage des comptes bannis
- configuration sans secrets dans le code
- variables d'environnement pour la base de donnees et l'admin initial

Si un compte client est banni, la connexion est refusee avec une page `403 Acces refuse`.

## Technologies utilisees

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- H2 pour les tests
- Maven
- HTML, CSS, JavaScript

## Structure du projet

```text
src/main/java/com/ram/voixclient
├── config
├── controller
├── entity
├── repository
├── security
└── service

src/main/resources
├── static
│   ├── css
│   ├── img
│   └── js
└── templates
    ├── admin
    ├── auth
    ├── client
    ├── error
    ├── fragments
    └── public
```

## Prerequis

- Java 17
- Maven
- PostgreSQL

L'application ecoute par defaut sur :

```text
http://localhost:8081
```

## Configuration

Les secrets ne doivent pas etre stockes dans le code.

Copier `.env.example` comme reference et configurer les variables d'environnement :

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

Ne jamais publier un vrai fichier `.env`.

## Base de donnees

Creer une base PostgreSQL :

```sql
CREATE DATABASE ram_voix_client;
```

En local, pour laisser Hibernate creer ou mettre a jour les tables :

```text
JPA_DDL_AUTO=update
```

En production, il est preferable d'utiliser des migrations controlees avec Flyway ou Liquibase.

## Compte administrateur initial

Le compte administrateur initial est cree uniquement si cette option est active :

```text
ADMIN_INITIALIZATION_ENABLED=true
ADMIN_EMAIL=<email-admin>
ADMIN_INITIAL_PASSWORD=<mot-de-passe-fort>
```

Apres la creation du compte admin, il est recommande de remettre :

```text
ADMIN_INITIALIZATION_ENABLED=false
```

## Lancement local

Installer les dependances puis lancer :

```bash
mvn spring-boot:run
```

Ouvrir ensuite :

```text
http://localhost:8081
```

## Tests

```bash
mvn test
mvn clean verify
```

Les tests utilisent H2 avec le profil `test`, sans dependance a PostgreSQL.

## Scenario de demonstration

Pour presenter le projet :

1. Ouvrir la page d'accueil.
2. Creer un compte client.
3. Se connecter comme client.
4. Soumettre une idee.
5. Voter pour une idee publiee.
6. Tester la recherche et le filtre par categorie.
7. Se connecter comme administrateur.
8. Moderer une idee depuis le dashboard admin.
9. Gerer les categories et les mots interdits.
10. Bannir puis reactiver un compte client.
11. Ouvrir la page statistiques.

## Etat du projet

Le projet est fonctionnel pour une demonstration de stage.

Fonctionnalites terminees :

- authentification
- inscription client
- espace client
- espace administrateur
- moderation
- votes
- categories
- mots interdits
- bannissement utilisateur
- statistiques
- securite principale

Axes d'amelioration possibles :

- ajout d'un vrai envoi email pour mot de passe oublie
- deploiement en ligne
- migrations SQL avec Flyway ou Liquibase
- tests fonctionnels plus complets
- tableau de bord statistique plus graphique

## Depot GitHub

Le projet est disponible ici :

```text
https://github.com/essajdimouad/RAM-Voix-Client
```
