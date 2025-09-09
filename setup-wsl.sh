#!/bin/bash

# Setup script for WSL environment

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
WHITE='\033[1;37m'
NC='\033[0m' # No Color

echo -e "${GREEN}🚀 Setting up E-Commerce Microservices for WSL...${NC}"
echo ""

# Make scripts executable
echo -e "${BLUE}📝 Making scripts executable...${NC}"
chmod +x start-services.sh test-microservices.sh stop-services.sh

# Check and install dependencies
echo -e "${BLUE}🔍 Checking dependencies...${NC}"

# Check Java
if ! command -v java &> /dev/null; then
    echo -e "${YELLOW}📦 Installing OpenJDK 17...${NC}"
    sudo apt update
    sudo apt install -y openjdk-17-jdk
else
    echo -e "${GREEN}✅ Java is installed${NC}"
fi

# Check Maven
if ! command -v mvn &> /dev/null; then
    echo -e "${YELLOW}📦 Installing Maven...${NC}"
    sudo apt update
    sudo apt install -y maven
else
    echo -e "${GREEN}✅ Maven is installed${NC}"
fi

# Check Docker
if ! command -v docker &> /dev/null; then
    echo -e "${YELLOW}📦 Installing Docker...${NC}"
    sudo apt update
    sudo apt install -y docker.io
    sudo systemctl start docker
    sudo systemctl enable docker
    sudo usermod -aG docker $USER
    echo -e "${CYAN}⚠️  You may need to log out and back in for Docker permissions to take effect${NC}"
else
    echo -e "${GREEN}✅ Docker is installed${NC}"
fi

# Check curl
if ! command -v curl &> /dev/null; then
    echo -e "${YELLOW}📦 Installing curl...${NC}"
    sudo apt update
    sudo apt install -y curl
else
    echo -e "${GREEN}✅ curl is installed${NC}"
fi

echo ""
echo -e "${GREEN}🎉 Setup complete!${NC}"
echo ""
echo -e "${CYAN}Next steps:${NC}"
echo -e "${WHITE}1. Start services: ./start-services.sh${NC}"
echo -e "${WHITE}2. Test services: ./test-microservices.sh${NC}"
echo -e "${WHITE}3. Stop services: ./stop-services.sh${NC}"
echo ""
echo -e "${YELLOW}Note: If you just installed Docker, you may need to restart your WSL session${NC}"