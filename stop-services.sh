#!/bin/bash

# E-Commerce Microservices Stop Script for WSL/Linux

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
WHITE='\033[1;37m'
NC='\033[0m' # No Color

echo -e "${BLUE}🛑 Stopping E-Commerce Microservices...${NC}"
echo ""

# Function to stop a service
stop_service() {
    local service_name=$1
    
    if [ -f "logs/${service_name,,}.pid" ]; then
        local pid=$(cat "logs/${service_name,,}.pid")
        if ps -p $pid > /dev/null 2>&1; then
            echo -e "${YELLOW}🔄 Stopping $service_name (PID: $pid)...${NC}"
            kill $pid
            sleep 2
            
            # Force kill if still running
            if ps -p $pid > /dev/null 2>&1; then
                echo -e "${YELLOW}   Force killing $service_name...${NC}"
                kill -9 $pid
            fi
            
            echo -e "${GREEN}✅ $service_name stopped${NC}"
        else
            echo -e "${YELLOW}⚠️  $service_name was not running${NC}"
        fi
        rm -f "logs/${service_name,,}.pid"
    else
        echo -e "${YELLOW}⚠️  No PID file found for $service_name${NC}"
    fi
}

# Stop services
stop_service "User-Service"
stop_service "Product-Service" 
stop_service "Order-Service"

# Stop RabbitMQ
echo ""
echo -e "${BLUE}🐰 Stopping RabbitMQ...${NC}"
docker stop rabbitmq-ecommerce 2>/dev/null || echo -e "${YELLOW}⚠️  RabbitMQ container was not running${NC}"
docker rm rabbitmq-ecommerce 2>/dev/null || echo -e "${YELLOW}⚠️  RabbitMQ container was already removed${NC}"

# Kill any remaining Maven processes
echo ""
echo -e "${YELLOW}🧹 Cleaning up any remaining Maven processes...${NC}"
pkill -f "mvn spring-boot:run" 2>/dev/null || true

echo ""
echo -e "${GREEN}🎉 All services stopped successfully!${NC}"
echo ""
echo -e "${CYAN}Log files are preserved in the logs/ directory${NC}"
echo -e "${CYAN}To restart services, run: ./start-services.sh${NC}"