#!/bin/bash
# ═══════════════════════════════════════════════════════════════════════════
# EPM Backend - Script de Démarrage
# Excellence Performance Management v8.1
# ═══════════════════════════════════════════════════════════════════════════

set -e

# Couleurs
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Répertoire racine
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(dirname "$SCRIPT_DIR")"

# Services par phase
declare -A PHASE_SERVICES
PHASE_SERVICES[1]="user-service competency-service"
PHASE_SERVICES[2]="profile-service career-service"
PHASE_SERVICES[3]="interview-service talent-service objective-service"
PHASE_SERVICES[4]="pdi-service mobility-service review-service ram-service"
PHASE_SERVICES[5]="workflow-service evaluation-service promotion-service"
PHASE_SERVICES[6]="production-service"
PHASE_SERVICES[7]="analytics-service"

# Ports des services
declare -A SERVICE_PORTS
SERVICE_PORTS[user-service]=8081
SERVICE_PORTS[competency-service]=8082
SERVICE_PORTS[profile-service]=8082
SERVICE_PORTS[career-service]=8086
SERVICE_PORTS[interview-service]=8083
SERVICE_PORTS[talent-service]=8083
SERVICE_PORTS[objective-service]=8087
SERVICE_PORTS[pdi-service]=8083
SERVICE_PORTS[mobility-service]=8083
SERVICE_PORTS[review-service]=8083
SERVICE_PORTS[ram-service]=8089
SERVICE_PORTS[workflow-service]=8088
SERVICE_PORTS[evaluation-service]=8090
SERVICE_PORTS[promotion-service]=8091
SERVICE_PORTS[production-service]=8092
SERVICE_PORTS[analytics-service]=8084
SERVICE_PORTS[gateway]=8080

echo -e "${BLUE}"
echo "═══════════════════════════════════════════════════════════════"
echo "   Excellence Performance Management - Backend"
echo "   Version 8.1.0 - Architecture Simplifiée"
echo "═══════════════════════════════════════════════════════════════"
echo -e "${NC}"

# Fonction d'aide
show_help() {
    echo "Usage: $0 [OPTIONS] [SERVICES...]"
    echo ""
    echo "Options:"
    echo "  -h, --help          Afficher cette aide"
    echo "  -p, --phase N       Démarrer tous les services de la phase N (1-7)"
    echo "  -a, --all           Démarrer tous les services"
    echo "  -i, --infra         Démarrer uniquement l'infrastructure (Docker)"
    echo "  -s, --status        Afficher le statut des services"
    echo "  -b, --build         Compiler avant de démarrer"
    echo ""
    echo "Exemples:"
    echo "  $0 user-service               # Démarrer user-service"
    echo "  $0 -p 1                        # Démarrer Phase 1"
    echo "  $0 -a                          # Démarrer tout"
    echo "  $0 -i                          # Démarrer infra (postgres, redis)"
    echo ""
    echo "Services disponibles:"
    echo "  Phase 1: user-service, competency-service"
    echo "  Phase 2: profile-service, career-service"
    echo "  Phase 3: interview-service, talent-service, objective-service"
    echo "  Phase 4: pdi-service, mobility-service, review-service, ram-service"
    echo "  Phase 5: workflow-service, evaluation-service, promotion-service"
    echo "  Phase 6: production-service"
    echo "  Phase 7: analytics-service"
    echo "  Infra:   gateway"
}

# Démarrer l'infrastructure Docker
start_infra() {
    echo -e "${YELLOW}▶ Démarrage de l'infrastructure Docker...${NC}"
    cd "$ROOT_DIR/docker"
    docker-compose up -d postgres redis minio
    
    echo -e "${YELLOW}⏳ Attente de la disponibilité de PostgreSQL...${NC}"
    until docker-compose exec -T postgres pg_isready -U postgres2 -d epm > /dev/null 2>&1; do
        sleep 1
    done
    echo -e "${GREEN}✓ Infrastructure prête${NC}"
}

# Compiler un service
build_service() {
    local service=$1
    echo -e "${YELLOW}▶ Compilation de $service...${NC}"
    cd "$ROOT_DIR/$service"
    mvn clean package -DskipTests -q
    echo -e "${GREEN}✓ $service compilé${NC}"
}

# Démarrer un service
start_service() {
    local service=$1
    local port=${SERVICE_PORTS[$service]}
    
    # Vérifier si le port est déjà utilisé
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "${YELLOW}⚠ Port $port déjà utilisé, $service peut être déjà en cours${NC}"
        return
    fi
    
    echo -e "${BLUE}▶ Démarrage de $service (port $port)...${NC}"
    cd "$ROOT_DIR/$service"
    
    # Démarrer en arrière-plan
    nohup mvn spring-boot:run -Dspring-boot.run.profiles=dev > "/tmp/$service.log" 2>&1 &
    
    # Attendre que le service soit prêt
    echo -e "${YELLOW}⏳ Attente du démarrage de $service...${NC}"
    local count=0
    while ! curl -s "http://localhost:$port/actuator/health" > /dev/null 2>&1; do
        sleep 2
        count=$((count + 1))
        if [ $count -gt 30 ]; then
            echo -e "${RED}✗ Timeout: $service n'a pas démarré${NC}"
            return 1
        fi
    done
    
    echo -e "${GREEN}✓ $service démarré sur http://localhost:$port${NC}"
}

# Afficher le statut des services
show_status() {
    echo -e "${BLUE}═══════════════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}   Statut des Services EPM${NC}"
    echo -e "${BLUE}═══════════════════════════════════════════════════════════════${NC}"
    
    for service in "${!SERVICE_PORTS[@]}"; do
        local port=${SERVICE_PORTS[$service]}
        if curl -s "http://localhost:$port/actuator/health" > /dev/null 2>&1; then
            local status=$(curl -s "http://localhost:$port/actuator/health" | grep -o '"status":"[^"]*"' | head -1)
            echo -e "  ${GREEN}●${NC} $service (port $port) - $status"
        else
            echo -e "  ${RED}○${NC} $service (port $port) - Arrêté"
        fi
    done
    
    echo ""
    echo -e "${BLUE}Infrastructure Docker:${NC}"
    docker-compose -f "$ROOT_DIR/docker/docker-compose.yml" ps --format "table {{.Name}}\t{{.Status}}\t{{.Ports}}" 2>/dev/null || echo "  Docker Compose non disponible"
}

# Parser les arguments
BUILD=false
SERVICES=()

while [[ $# -gt 0 ]]; do
    case $1 in
        -h|--help)
            show_help
            exit 0
            ;;
        -p|--phase)
            shift
            if [[ $1 =~ ^[1-7]$ ]]; then
                SERVICES+=(${PHASE_SERVICES[$1]})
            else
                echo -e "${RED}Erreur: Phase invalide (1-7)${NC}"
                exit 1
            fi
            ;;
        -a|--all)
            for phase in {1..7}; do
                SERVICES+=(${PHASE_SERVICES[$phase]})
            done
            SERVICES+=(gateway)
            ;;
        -i|--infra)
            start_infra
            exit 0
            ;;
        -s|--status)
            show_status
            exit 0
            ;;
        -b|--build)
            BUILD=true
            ;;
        *)
            SERVICES+=("$1")
            ;;
    esac
    shift
done

# Si aucun service spécifié, afficher l'aide
if [ ${#SERVICES[@]} -eq 0 ]; then
    show_help
    exit 0
fi

# Démarrer l'infra d'abord
start_infra

# Compiler si demandé
if [ "$BUILD" = true ]; then
    echo -e "${YELLOW}▶ Compilation du projet parent...${NC}"
    cd "$ROOT_DIR"
    mvn clean install -DskipTests -q
    echo -e "${GREEN}✓ Compilation terminée${NC}"
fi

# Démarrer les services
for service in "${SERVICES[@]}"; do
    if [ -d "$ROOT_DIR/$service" ]; then
        start_service "$service"
    else
        echo -e "${RED}✗ Service non trouvé: $service${NC}"
    fi
done

echo ""
echo -e "${GREEN}═══════════════════════════════════════════════════════════════${NC}"
echo -e "${GREEN}   Démarrage terminé!${NC}"
echo -e "${GREEN}═══════════════════════════════════════════════════════════════${NC}"
echo ""
echo "Swagger UI disponible sur:"
for service in "${SERVICES[@]}"; do
    local port=${SERVICE_PORTS[$service]}
    echo "  - $service: http://localhost:$port/swagger-ui.html"
done
