# Excellence Performance Management (EPM) - Backend Unifié

[![Java Version](https://img.shields.io/badge/Java-21-orange)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-green)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)](https://www.postgresql.org/)
[![Architecture](https://img.shields.io/badge/Architecture-v8.1-purple)](docs/)

## 📋 Vue d'Ensemble

EPM Backend est le système backend complet pour **Excellence Performance Management**, couvrant la gestion des performances RH de bout en bout. Cette archive unifiée contient **tous les services** des 7 phases de développement.

### 🎯 Statistiques du Projet

| Métrique | Valeur |
|----------|--------|
| **Epics** | 18 |
| **User Stories** | 230 |
| **Story Points** | 1768 SP |
| **Durée Estimée** | 24-29 mois |
| **Services Backend** | 18 microservices |

---

## 🏗️ Architecture Simplifiée v8.1

L'architecture v8.1 adopte une approche simplifiée sans Kafka ni Elasticsearch:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           API GATEWAY (Nginx)                            │
│                              Port 8080                                   │
└─────────────────────────────────────┬───────────────────────────────────┘
                                      │
        ┌─────────────────────────────┼─────────────────────────────┐
        │                             │                             │
        ▼                             ▼                             ▼
┌───────────────┐           ┌───────────────┐           ┌───────────────┐
│  Java/Spring  │           │ Python/FastAPI│           │  Node.js/Nest │
│   Services    │           │   Services    │           │   Services    │
│ (Ports 8081-  │           │ (Ports 8084,  │           │ (Ports 8085,  │
│   8088, 8090) │           │  8089, 8092)  │           │     8093)     │
└───────┬───────┘           └───────┬───────┘           └───────┬───────┘
        │                           │                           │
        └───────────────────────────┼───────────────────────────┘
                                    │
                    ┌───────────────┼───────────────┐
                    ▼               ▼               ▼
            ┌───────────┐   ┌───────────┐   ┌───────────┐
            │PostgreSQL │   │   Redis   │   │   MinIO   │
            │    16     │   │     7     │   │   (S3)    │
            │ FTS+Jobs  │   │  Cache+   │   │ Documents │
            │           │   │  Pub/Sub  │   │           │
            └───────────┘   └───────────┘   └───────────┘
```

### Bénéfices de l'Architecture Simplifiée

| Bénéfice | Description |
|----------|-------------|
| **-60% Coût Infra** | Suppression de Kafka et Elasticsearch |
| **Simplicité Ops** | Une seule base à monitorer/sauvegarder |
| **Transactions ACID** | Jobs et données dans la même transaction |
| **Debug Facile** | Tout visible en SQL |

---

## 📦 Structure des Modules

```
epm-backend/
├── pom.xml                      # POM Parent Unifié
├── README.md                    # Ce fichier
│
├── common/                      # 📦 Module Commun
│   ├── entity/                  # Entités de base, audit
│   ├── dto/                     # DTOs communs, ApiResponse
│   ├── exception/               # Gestion des erreurs globale
│   └── security/                # Configuration sécurité JWT
│
├── database/                    # 🗄️ Scripts Flyway
│   ├── V1_001__foundation_and_competencies.sql
│   ├── V1_002__profiles_and_careers.sql
│   ├── V1_003__interviews_and_keypersons.sql
│   ├── V1_004__pdi_mobility_talentreview_ram.sql
│   ├── V1_005__functions_and_data.sql
│   └── V8.1.0__create_schema_phase5_7.sql
│
│   ═══════════════════════════════════════════════════════
│   PHASE 1 - FONDATIONS (Mois 1-3) ~147 SP
│   ═══════════════════════════════════════════════════════
├── user-service/                # 👤 Port 8081 - Utilisateurs & Auth
├── competency-service/          # 🎯 Port 8082 - Référentiel Compétences
│
│   ═══════════════════════════════════════════════════════
│   PHASE 2 - PROFILS & CARRIÈRES (Mois 4-8) ~280 SP
│   ═══════════════════════════════════════════════════════
├── profile-service/             # 📊 Port 8082 - Profils Compétences
├── career-service/              # 🪜 Port 8086 - Career Ladders
│
│   ═══════════════════════════════════════════════════════
│   PHASE 3 - ENTRETIENS & KEY PERSONS (Mois 8-12) ~267 SP
│   ═══════════════════════════════════════════════════════
├── interview-service/           # 🗓️ Port 8083 - Entretiens Annuels
├── talent-service/              # ⭐ Port 8083 - Personnes Clés (4-Axis)
├── objective-service/           # 🎯 Port 8087 - Objectifs SMART
│
│   ═══════════════════════════════════════════════════════
│   PHASE 4 - PDI, MOBILITÉ, REVUE TALENTS (Mois 12-16) ~340 SP
│   ═══════════════════════════════════════════════════════
├── pdi-service/                 # 📈 Port 8083 - Plans Développement
├── mobility-service/            # 🔄 Port 8083 - Mobilité Interne
├── review-service/              # 📋 Port 8083 - Revue Talents (9-Box)
├── ram-service/                 # 📐 Port 8089 - RAM Matrix
│
│   ═══════════════════════════════════════════════════════
│   PHASE 5 - WORKFLOWS & ÉVALUATIONS (Mois 16-21) ~383 SP
│   ═══════════════════════════════════════════════════════
├── workflow-service/            # 🔀 Port 8088 - Workflow Engine
├── evaluation-service/          # 📝 Port 8090 - Évaluations Individuelles
├── promotion-service/           # 🏆 Port 8091 - Promotions Step Ladder
│
│   ═══════════════════════════════════════════════════════
│   PHASE 6 - PRODUCTION MONITORING (Mois 21-25) ~200 SP
│   ═══════════════════════════════════════════════════════
├── production-service/          # 🏭 Port 8092 - CRMA, KPIs, Valorisation
│
│   ═══════════════════════════════════════════════════════
│   PHASE 7 - ANALYTICS (Mois 25-29) ~151 SP
│   ═══════════════════════════════════════════════════════
├── analytics-service/           # 📊 Port 8084 - Dashboards, Reporting
│
│   ═══════════════════════════════════════════════════════
│   INFRASTRUCTURE
│   ═══════════════════════════════════════════════════════
├── gateway/                     # 🌐 Port 8080 - API Gateway
├── docker/                      # 🐳 Docker Compose & Configs
├── scripts/                     # 🔧 Scripts utilitaires
└── docs/                        # 📚 Documentation
```

---

## 🚀 Démarrage Rapide

### Prérequis

- Java 21 (LTS)
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL 16 (ou via Docker)
- Redis 7 (ou via Docker)

### 1. Cloner et Compiler

```bash
# Extraire l'archive
unzip epm-backend-v8.1.0.zip
cd epm-backend

# Compiler tous les modules
mvn clean install -DskipTests
```

### 2. Démarrer l'Infrastructure

```bash
# Via Docker Compose
docker-compose -f docker/docker-compose.yml up -d
```

### 3. Démarrer les Services

```bash
# Option 1: Démarrer un service spécifique
cd user-service
mvn spring-boot:run

# Option 2: Démarrer tous les services (dev)
./scripts/start-all.sh
```

### 4. Accéder aux APIs

| Service | URL | Swagger UI |
|---------|-----|------------|
| Gateway | http://localhost:8080 | http://localhost:8080/swagger-ui.html |
| User | http://localhost:8081 | http://localhost:8081/swagger-ui.html |
| Competency | http://localhost:8082 | http://localhost:8082/swagger-ui.html |

---

## 📊 Mapping Services & Ports

| Port | Service | Stack | Phase | Epics |
|------|---------|-------|-------|-------|
| 8080 | API Gateway | Nginx/Spring Cloud | 1 | - |
| 8081 | User Service | Java/Spring | 1 | 1 |
| 8082 | Competency + Profile | Java/Spring | 1-2 | 1, 2 |
| 8083 | Interview + Talent + PDI | Java/Spring | 3-4 | 3, 5, 6, 7, 10 |
| 8084 | Integration + Analytics | Python/FastAPI | 1, 7 | 8, 11 |
| 8085 | Notification | Node.js/NestJS | 1 | 9 |
| 8086 | Career Service | Java/Spring | 2 | 4, 12 |
| 8087 | Objective Service | Java/Spring | 3 | 13 |
| 8088 | Workflow Engine | Java/Spring SM | 5 | 9, 15 |
| 8089 | RAM Service | Python/FastAPI | 4 | 14 |
| 8090 | Evaluation Service | Java/Spring | 5 | 16 |
| 8091 | Promotion Service | Java/Spring | 5 | 17 |
| 8092 | Production Service | Python/FastAPI | 6 | 18 |
| 8093 | Signature Service | Node.js/NestJS | 5 | 9 |

---

## 🔧 Configuration

### Variables d'Environnement

```properties
# Database
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=epm
POSTGRES_USER=postgres2
POSTGRES_PASSWORD=postgres

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT
JWT_SECRET=your-256-bit-secret
JWT_EXPIRATION=86400000

# MinIO/S3
MINIO_ENDPOINT=http://localhost:9000
MINIO_ACCESS_KEY=minioadmin
MINIO_SECRET_KEY=minioadmin
```

### Profiles Spring

```bash
# Développement (défaut)
mvn spring-boot:run -Dspring.profiles.active=dev

# Production
mvn spring-boot:run -Dspring.profiles.active=prod

# Tests avec Testcontainers
mvn test -Dspring.profiles.active=test
```

---

## 🧪 Tests

```bash
# Tests unitaires
mvn test

# Tests d'intégration
mvn verify -Pfailsafe

# Couverture de code
mvn jacoco:report
# Rapport: target/site/jacoco/index.html

# Tests avec Testcontainers
mvn test -Dspring.profiles.active=test
```

---

## 📚 Algorithmes Métier Implémentés

### 1. Gap Analysis (Epic 2)
```
Gap = Niveau_Requis - Niveau_Actuel
```

### 2. Triple Scoring (Epic 12)
```
Score = Σ(niveau_possédé × poids) / Σ(niveau_requis × poids) × 100
- Score ACTUAL: vs matrice step actuel
- Score TARGET: vs matrice step N+1
- Seuil atteignable: ≥80% (RG-CL-15)
```

### 3. Key Person 4-Axis Scoring (Epic 10)
```
Score = (Criticité × 0.35) + (Rareté × 0.25) + (Impact × 0.25) + (Risque × 0.15)
```

### 4. HHI Concentration Index (Epic 14)
```
HHI = Σ(part_de_marché)² × 10000
```

### 5. 9-Box Matrix (Epic 7)
```
Position = (Performance [1-3], Potentiel [1-3])
```

---

## 🐳 Docker

### Build des Images

```bash
# Tous les services
mvn clean package -DskipTests -Pdocker

# Service spécifique
cd user-service
mvn spring-boot:build-image
```

### Docker Compose (Production)

```yaml
# docker/docker-compose.yml
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: epm
      POSTGRES_USER: postgres2
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    
  redis:
    image: redis:7-alpine
    
  user-service:
    image: epm/user-service:8.1.0
    depends_on:
      - postgres
      - redis
    ports:
      - "8081:8081"
```

---

## 📈 Monitoring

### Health Checks

```bash
# Actuator endpoints
curl http://localhost:8081/actuator/health
curl http://localhost:8081/actuator/info
curl http://localhost:8081/actuator/metrics
```

### Prometheus Metrics

```yaml
# Métriques disponibles
- http_server_requests_seconds
- jvm_memory_used_bytes
- hikaricp_connections_active
- spring_data_repository_invocations
```

---

## 📝 Changelog

### v8.1.0 (Décembre 2025)
- ✅ Architecture simplifiée (sans Kafka/Elasticsearch)
- ✅ PostgreSQL FTS + pg_trgm pour la recherche
- ✅ Job Queue PostgreSQL pour l'asynchrone
- ✅ Redis Pub/Sub pour le temps réel
- ✅ Fusion des archives Phase 1-4 et Phase 5-7
- ✅ 18 microservices complets
- ✅ Scripts Flyway consolidés

---

## 👥 Contributeurs

- **MEd** - Lead Developer & Architect

---

## 📄 Licence

Propriétaire - Excellence Performance Management © 2025

---

<p align="center">
  <strong>Excellence Performance Management</strong><br>
  Backend Unifié v8.1.0<br>
  <em>Décembre 2025</em>
</p>
