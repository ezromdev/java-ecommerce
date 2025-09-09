# E-Commerce Microservices Demo

This project demonstrates breaking down a monolithic e-commerce application into microservices using:

- **Domain-Driven Design (DDD)** principles
- **Spring Boot** for REST APIs
- **RabbitMQ** for async messaging
- **Docker** for containerization
- **Maven** for dependency management

## Services Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   User Service  │    │ Product Service │    │  Order Service  │
│   Port: 8081    │    │   Port: 8082    │    │   Port: 8083    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │    RabbitMQ     │
                    │   Port: 5672    │
                    └─────────────────┘
```

## Domain Services

1. **User Service**: Manages user registration, authentication, profiles
2. **Product Service**: Handles product catalog, inventory management
3. **Order Service**: Processes orders, coordinates with other services

## Running the Application

### For WSL/Linux:

1. **Make scripts executable:**
   ```bash
   chmod +x start-services.sh test-microservices.sh stop-services.sh
   ```

2. **Start all services:**
   ```bash
   ./start-services.sh
   ```

3. **Test the microservices:**
   ```bash
   ./test-microservices.sh
   ```

4. **Stop all services:**
   ```bash
   ./stop-services.sh
   ```

### For Windows PowerShell:

1. **Start all services:**
   ```powershell
   .\start-services.ps1
   ```

2. **Test the microservices:**
   ```powershell
   .\test-microservices.ps1
   ```

### Manual Setup:

1. Start RabbitMQ: `docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management`
2. Run each service: `mvn spring-boot:run` in each service directory
3. Access RabbitMQ Management: http://localhost:15672 (guest/guest)

## API Endpoints

- User Service: http://localhost:8081/api/users
- Product Service: http://localhost:8082/api/products  
- Order Service: http://localhost:8083/api/orders