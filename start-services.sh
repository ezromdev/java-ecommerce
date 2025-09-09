#!/bin/bash

# E-Commerce Microservices Startup Script for WSL/Linux

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
WHITE='\033[1;37m'
NC='\033[0m' # No Color

echo -e "${GREEN}🚀 Starting E-Commerce Microservices...${NC}"
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}❌ Maven is not installed. Please install Maven first.${NC}"
    echo -e "${YELLOW}   Install with: sudo apt update && sudo apt install maven${NC}"
    exit 1
fi
echo -e "${GREEN}✅ Maven is installed${NC}"

# Check if Docker is running (for RabbitMQ)
if ! docker version &> /dev/null; then
    echo -e "${RED}❌ Docker is not running. Please start Docker first.${NC}"
    echo -e "${YELLOW}   Install Docker: https://docs.docker.com/engine/install/ubuntu/${NC}"
    exit 1
fi
echo -e "${GREEN}✅ Docker is running${NC}"

# Check if curl is installed (for testing)
if ! command -v curl &> /dev/null; then
    echo -e "${YELLOW}⚠️  curl is not installed. Installing...${NC}"
    sudo apt update && sudo apt install curl -y
fi

# Start RabbitMQ
echo ""
echo -e "${BLUE}🐰 Starting RabbitMQ...${NC}"

# Stop and remove existing container if it exists
docker stop rabbitmq-ecommerce 2>/dev/null || true
docker rm rabbitmq-ecommerce 2>/dev/null || true

# Start new RabbitMQ container
docker run -d --name rabbitmq-ecommerce -p 5672:5672 -p 15672:15672 rabbitmq:3-management

# Wait for RabbitMQ to start
echo -e "${YELLOW}⏳ Waiting for RabbitMQ to start...${NC}"
sleep 10

# Function to start a service in background
start_service() {
    local service_name=$1
    local service_path=$2
    local port=$3
    
    echo -e "${CYAN}🔄 Starting $service_name on port $port...${NC}"
    
    # Start service in background and redirect output to log file
    cd "$service_path"
    nohup mvn spring-boot:run > "../logs/${service_name,,}.log" 2>&1 &
    echo $! > "../logs/${service_name,,}.pid"
    cd ..
    
    echo -e "${GREEN}✅ $service_name started in background${NC}"
}

# Create logs directory
mkdir -p logs

# Start services
start_service "User-Service" "user-service" 8081
sleep 3

start_service "Product-Service" "product-service" 8082
sleep 3

start_service "Order-Service" "order-service" 8083

echo ""
echo -e "${GREEN}🎉 All services are starting up!${NC}"
echo ""
echo -e "${YELLOW}Service URLs:${NC}"
echo -e "${WHITE}  User Service:    http://localhost:8081${NC}"
echo -e "${WHITE}  Product Service: http://localhost:8082${NC}"
echo -e "${WHITE}  Order Service:   http://localhost:8083${NC}"
echo -e "${WHITE}  RabbitMQ UI:     http://localhost:15672 (guest/guest)${NC}"
echo ""
echo -e "${YELLOW}⏳ Services will take 30-60 seconds to fully start...${NC}"
echo ""
echo -e "${CYAN}To test the services, run:${NC}"
echo -e "${WHITE}  ./test-microservices.sh${NC}"
echo ""
echo -e "${CYAN}To view service logs:${NC}"
echo -e "${WHITE}  tail -f logs/user-service.log${NC}"
echo -e "${WHITE}  tail -f logs/product-service.log${NC}"
echo -e "${WHITE}  tail -f logs/order-service.log${NC}"
echo ""
echo -e "${CYAN}To stop services:${NC}"
echo -e "${WHITE}  ./stop-services.sh${NC}"