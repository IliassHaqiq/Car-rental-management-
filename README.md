# Gestion Location - Hibernate+ (Maven)

Fonctionnalités:
- **Crud Client**:  Add, Edit, Delete 
- **Crud Vehicule**: Add, Edit, Delete
- **Pénalité de retard**: joursRetard × prixJour × coefficient
- **Réservation** (statut RESERVEE) + validation dates
- **Recherche & filtres**: client, véhicule, statut, dates
- **Facture PDF** (export) via Apache PDFBox

## Prérequis
- Java 17+
- Maven
- MySQL

## Base de données
Créer la base:
```sql
CREATE DATABASE gestionclient;
```

Configurer `src/main/resources/hibernate.cfg.xml` (username/password).

## Lancer
```bash
mvn -q clean compile
mvn -q exec:java
```

## Notes
- `hibernate.hbm2ddl.auto=update` crée/ajoute les colonnes automatiquement.
