#!/bin/bash

# E-Commerce Microservices Test Script for WSL/Linux

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
WHITE='\033[1;37m'
GRAY='\033[0;37m'
NC='\033[0m' # No Color

echo -e "${GREEN}=== E-Commerce Microservices Demo ===${NC}"
echo ""

# Base URLs
USER_SERVICE="http://localhost:8081"
PRODUCT_SERVICE="http://localhost:8082"
ORDER_SERVICE="http://localhost:8083"

# Function to make HTTP requests
make_api_call() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4
    
    echo -e "${CYAN}📡 $description${NC}"
    echo -e "${GRAY}   $method $url${NC}"
    
    if [ -n "$data" ]; then
        echo -e "${GRAY}   Body: $data${NC}"
        response=$(curl -s -X "$method" -H "Content-Type: application/json" -d "$data" "$url" 2>/dev/null)
    else
        response=$(curl -s -X "$method" "$url" 2>/dev/null)
    fi
    
    if [ $? -eq 0 ] && [ -n "$response" ]; then
        echo -e "${GREEN}   ✅ Success${NC}"
        echo -e "${YELLOW}   Response: $response${NC}"
        echo "$response"
    else
        echo -e "${RED}   ❌ Error: Failed to connect or empty response${NC}"
        echo ""
        return 1
    fi
    
    echo ""
}

# Wait for services to be ready
echo -e "${YELLOW}🔄 Waiting for services to start...${NC}"
sleep 5

# Test service health
echo -e "${BLUE}🏥 Checking service health...${NC}"
make_api_call "GET" "$USER_SERVICE/api/users/health" "" "User Service Health Check"
make_api_call "GET" "$PRODUCT_SERVICE/api/products/health" "" "Product Service Health Check"
make_api_call "GET" "$ORDER_SERVICE/api/orders/health" "" "Order Service Health Check"

echo ""
echo -e "${BLUE}👥 Creating Users...${NC}"

# Create users
user1_data='{
    "username": "john_doe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "password": "password123"
}'

user2_data='{
    "username": "jane_smith",
    "email": "jane@example.com",
    "firstName": "Jane",
    "lastName": "Smith",
    "password": "password456"
}'

user1_response=$(make_api_call "POST" "$USER_SERVICE/api/users" "$user1_data" "Create User 1 (John Doe)")
user2_response=$(make_api_call "POST" "$USER_SERVICE/api/users" "$user2_data" "Create User 2 (Jane Smith)")

# Extract user IDs
user1_id=$(echo "$user1_response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
user2_id=$(echo "$user2_response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)

echo ""
echo -e "${BLUE}📦 Creating Products...${NC}"

# Create products
product1_data='{
    "name": "Laptop Pro 15",
    "description": "High-performance laptop for professionals",
    "price": 1299.99,
    "stockQuantity": 50,
    "category": "Electronics",
    "sku": "LAPTOP-PRO-15"
}'

product2_data='{
    "name": "Wireless Mouse",
    "description": "Ergonomic wireless mouse with precision tracking",
    "price": 29.99,
    "stockQuantity": 100,
    "category": "Electronics",
    "sku": "MOUSE-WIRELESS-01"
}'

product3_data='{
    "name": "Coffee Mug",
    "description": "Ceramic coffee mug - 12oz",
    "price": 12.99,
    "stockQuantity": 25,
    "category": "Kitchen",
    "sku": "MUG-COFFEE-12OZ"
}'

product1_response=$(make_api_call "POST" "$PRODUCT_SERVICE/api/products" "$product1_data" "Create Product 1 (Laptop)")
product2_response=$(make_api_call "POST" "$PRODUCT_SERVICE/api/products" "$product2_data" "Create Product 2 (Mouse)")
product3_response=$(make_api_call "POST" "$PRODUCT_SERVICE/api/products" "$product3_data" "Create Product 3 (Coffee Mug)")

# Extract product IDs
product1_id=$(echo "$product1_response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
product2_id=$(echo "$product2_response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
product3_id=$(echo "$product3_response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)

echo ""
echo -e "${BLUE}📋 Listing Available Products...${NC}"
make_api_call "GET" "$PRODUCT_SERVICE/api/products/available" "" "Get Available Products"

echo ""
echo -e "${BLUE}🛒 Creating Orders...${NC}"

if [ -n "$user1_id" ] && [ -n "$product1_id" ] && [ -n "$product2_id" ]; then
    # Create order for user 1
    order1_data="{
        \"userId\": \"$user1_id\",
        \"shippingAddress\": \"123 Main St, Anytown, USA 12345\",
        \"paymentMethod\": \"Credit Card\",
        \"items\": [
            {
                \"productId\": \"$product1_id\",
                \"quantity\": 1
            },
            {
                \"productId\": \"$product2_id\",
                \"quantity\": 2
            }
        ]
    }"
    
    order1_response=$(make_api_call "POST" "$ORDER_SERVICE/api/orders" "$order1_data" "Create Order 1 (Laptop + 2 Mice)")
    order1_id=$(echo "$order1_response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
fi

if [ -n "$user2_id" ] && [ -n "$product3_id" ]; then
    # Create order for user 2
    order2_data="{
        \"userId\": \"$user2_id\",
        \"shippingAddress\": \"456 Oak Ave, Another City, USA 67890\",
        \"paymentMethod\": \"PayPal\",
        \"items\": [
            {
                \"productId\": \"$product3_id\",
                \"quantity\": 3
            }
        ]
    }"
    
    order2_response=$(make_api_call "POST" "$ORDER_SERVICE/api/orders" "$order2_data" "Create Order 2 (3 Coffee Mugs)")
    order2_id=$(echo "$order2_response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
fi

echo ""
echo -e "${BLUE}📊 Checking Updated Stock Levels...${NC}"
if [ -n "$product1_id" ]; then
    make_api_call "GET" "$PRODUCT_SERVICE/api/products/$product1_id" "" "Check Laptop Stock After Order"
fi
if [ -n "$product2_id" ]; then
    make_api_call "GET" "$PRODUCT_SERVICE/api/products/$product2_id" "" "Check Mouse Stock After Order"
fi
if [ -n "$product3_id" ]; then
    make_api_call "GET" "$PRODUCT_SERVICE/api/products/$product3_id" "" "Check Coffee Mug Stock After Order"
fi

echo ""
echo -e "${BLUE}📋 Listing All Orders...${NC}"
make_api_call "GET" "$ORDER_SERVICE/api/orders" "" "Get All Orders"

echo ""
echo -e "${BLUE}✅ Order Management Demo...${NC}"

if [ -n "$order1_id" ]; then
    # Confirm order
    make_api_call "PUT" "$ORDER_SERVICE/api/orders/$order1_id/confirm" "" "Confirm Order 1"
    
    # Ship order
    make_api_call "PUT" "$ORDER_SERVICE/api/orders/$order1_id/ship" "" "Ship Order 1"
    
    # Deliver order
    make_api_call "PUT" "$ORDER_SERVICE/api/orders/$order1_id/deliver" "" "Deliver Order 1"
fi

if [ -n "$order2_id" ]; then
    # Cancel order (this will release stock)
    make_api_call "PUT" "$ORDER_SERVICE/api/orders/$order2_id/cancel" "" "Cancel Order 2"
fi

echo ""
echo -e "${BLUE}📊 Final Stock Check...${NC}"
if [ -n "$product3_id" ]; then
    make_api_call "GET" "$PRODUCT_SERVICE/api/products/$product3_id" "" "Check Coffee Mug Stock After Cancellation"
fi

echo ""
echo -e "${GREEN}🎉 Demo Complete!${NC}"
echo ""
echo -e "${YELLOW}Summary of what was demonstrated:${NC}"
echo -e "${WHITE}✅ Domain-driven microservices (User, Product, Order)${NC}"
echo -e "${WHITE}✅ REST API communication between services${NC}"
echo -e "${WHITE}✅ Stock reservation and release${NC}"
echo -e "${WHITE}✅ Order state management${NC}"
echo -e "${WHITE}✅ Cross-service data validation${NC}"
echo -e "${WHITE}✅ Event-driven architecture with RabbitMQ${NC}"
echo ""
echo -e "${CYAN}Check RabbitMQ Management UI at: http://localhost:15672 (guest/guest)${NC}"