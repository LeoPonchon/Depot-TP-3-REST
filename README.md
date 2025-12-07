# TP3 - Services Web REST - Réservation d'Hôtels

## Prérequis

- Java JDK 8 ou supérieur
- Maven 3.6 ou supérieur
- Un terminal/console pour exécuter les commandes Maven

## Structure du Projet

Le projet est organisé en quatre projets Maven indépendants :

- **common** : DTOs partagés entre les projets (doit être compilé en premier)
- **hotel** : Service REST pour chaque hôtel
- **agence** : Service REST pour les agences de voyage
- **comparateur** : Service REST pour comparer les offres de plusieurs agences

**Note importante :** Le projet `common` doit être installé dans le repository local Maven avant de compiler les autres projets.

## Compilation

**Ordre de compilation important :**

1. **Compiler `common` en premier** (nécessaire pour les autres projets) :
```bash
cd common
mvn clean install
```

2. **Compiler les autres projets** (dans n'importe quel ordre) :
```bash
# Hotel
cd hotel
mvn clean install

# Agence
cd agence
mvn clean install

# Comparateur
cd comparateur
mvn clean install
```

**Note :** Chaque projet est indépendant. Vous pouvez ouvrir chaque dossier comme un projet séparé dans IntelliJ IDEA.

## Démarrage des services

### Démarrage des Hôtels

Chaque hôtel doit être lancé dans un terminal séparé avec son profil Spring Boot spécifique :

```bash
# Novotel Paris Les Halles (port 9001)
cd hotel
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=novotel_paris_les_halles"

# Maison Albar Hotels Le Pont-Neuf (port 9002)
cd hotel
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=maison_albar_hotels_le_pont_neuf"

# Hotel Ducs de Bourgogne (port 9003)
cd hotel
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=hotel_ducs_de_bourgogne"

# Mercure Montpellier Centre Comedie (port 9004)
cd hotel
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mercure_montpellier_centre_comedie"

# Citadines Antigone Montpellier (port 9005)
cd hotel
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=citadines_antigone_montpellier"

# Residence Les Consuls de la Mer (port 9006)
cd hotel
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=residence_les_consuls_de_la_mer"
```

### Démarrage des Agences

Chaque agence doit être lancée dans un terminal séparé avec son profil Spring Boot spécifique :

```bash
# Voyages Etoiles (port 8080)
cd agence
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=voyages_etoiles"

# Horizon Bleu (port 8081)
cd agence
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=horizon_bleu"

# Destinations Privilège (port 8082)
cd agence
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=destinations_privilege"
```

### Démarrage du Comparateur

```bash
cd comparateur
mvn spring-boot:run
```

Le comparateur démarre sur le port 8090.

## Ports utilisés

- **Hôtels :** 9001, 9002, 9003, 9004, 9005, 9006
- **Agences :** 8080, 8081, 8082
- **Comparateur :** 8090

## Accès aux interfaces graphiques

- **Agence de voyage :** `http://localhost:8080/` (ou 8081, 8082 selon l'agence)
- **Comparateur :** `http://localhost:8090/`

## API REST

### Exemple de recherche sur l'agence

Vous pouvez effectuer une recherche via l'API REST de l'agence. Exemple :

```
http://localhost:8080/api/agence/recherche?dateDebut=2025-12-10&dateFin=2025-12-15&nbrPersonnes=2
```

Paramètres :
- `dateDebut` : Date de début au format `yyyy-MM-dd`
- `dateFin` : Date de fin au format `yyyy-MM-dd`
- `nbrPersonnes` : Nombre de personnes

## Notes importantes

- Les bases de données H2 sont créées automatiquement au démarrage
- Les données sont initialisées automatiquement via `DatabaseInitializer`
- Les tokens d'agence sont générés automatiquement lors de l'initialisation
- Les dates doivent être au format `yyyy-MM-dd`
