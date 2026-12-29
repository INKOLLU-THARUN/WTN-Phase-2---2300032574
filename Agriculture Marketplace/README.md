# AgriBharat — AI-Powered Multilingual Agriculture Marketplace

A full-stack microservices web application connecting Indian farmers directly with **Customers**, **Retailers**, and **Wholesalers** across Indian states.

## Architecture

### Backend (Java 21 + Spring Boot 3.4 + Spring Cloud + Kafka + MySQL)
- **Discovery Server (`8761`)**: Netflix Eureka service registry (`backend/discovery-server`).
- **API Gateway (`8080`)**: Spring Cloud Gateway with JWT validation filter & CORS (`backend/api-gateway`).
- **AuthService (`8081`, `agri_auth_db`)**: JWT login/refresh/logout, password reset, RBAC, and secured admin login (`backend/auth-service`).
- **UserService (`8082`, `agri_user_db`)**: Farmer/Buyer/Customer profiles, Indian addresses, and 22 scheduled Indian languages (`backend/user-service`).
- **ProductService (`8083`, `agri_product_db`)**: Agricultural catalog, farmer-confirmed listings, image uploads, manual translations (`backend/product-service`).
- **InventoryService (`8084`, `agri_inventory_db`)**: Pessimistic row-locked stock reservation, confirmation on payment success, release on failure/expiry (`backend/inventory-service`).
- **PricingService (`8085`, `agri_pricing_db`)**: Farmer-controlled Customer/Retailer/Wholesaler prices, MOQ, bulk discounts, net profit calculation, and AGMARKNET/eNAM benchmark records (`backend/pricing-service`).
- **OrderService (`8086`, `agri_order_db`)**: Cart and order orchestration across product, pricing, inventory, logistics, and Kafka events (`backend/order-service`).
- **LogisticsService (`8087`, `agri_logistics_db`)**: Conventional Spring Boot microservice calculating interstate distance, partner rate-card quotes, bookings, and shipment tracking (`backend/logistics-service`).
- **PaymentService (`8088`, `agri_payment_db`)**: Razorpay Route / Cashfree Easy Split sandbox mode, HMAC-SHA256 webhook verification, idempotency, split settlements, and refunds (`backend/payment-service`).
- **NotificationService (`8089`, `agri_notification_db`)**: Pre-prepared multilingual notification templates across India's 22 scheduled languages + English (`backend/notification-service`).
- **AIAgentService (`8090`, `agri_ai_db`)**: Advisory listing suggestions, market price analysis, listing error detection for Admin review, and domain support chat (`backend/ai-agent-service`).

### Frontend (Angular 19 + Tailwind CSS + Angular Material)
- Located in `frontend/`
- **Design System**: Modern Minimal UI with subtle glassmorphism and selective spatial cards (`#245C38` Forest Green, `#78A85B` Leaf Green, `#F6F8F1` Soft Cream, `#E7B85B` Harvest Gold, `#25332A` Dark Text).
- **4 Role-Based Dashboards**: Farmer, Wholesaler/Retailer, Customer, and Admin.
- **22 Scheduled Indian Languages**: Built-in instant language selector & persistent profile preference.

## Running Locally

### Option A: Docker Compose (Recommended Full Stack)
```bash
docker compose up --build
```
- Frontend: `http://localhost:4200`
- API Gateway: `http://localhost:8080`
- Eureka Dashboard: `http://localhost:8761`
- Swagger UI (per service): `http://localhost:<service-port>/swagger-ui.html`

### Option B: Frontend Only (Interactive Sandbox Preview)
```bash
cd frontend
npm install
npm start
```

### Option C: Backend Tests & Build (requires Java 21 & Maven)
```bash
cd backend
mvn clean test package
```

### Kafka Connectivity (Windows & Docker)
Kafka in `docker-compose.yml` runs in KRaft mode with dual client listeners (port `29092` is internal to Docker only):
- **Windows-hosted Spring Boot services:** `localhost:9092` (default in every service's `application.yml`)
- **Docker-hosted Spring Boot services:** `kafka:29092` (set via `SPRING_KAFKA_BOOTSTRAP_SERVERS` in `docker-compose.yml`)

Quick validation (after `docker compose up -d kafka`):
```bash
# List topics via external listener (Windows host perspective)
docker exec agri-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list

# List topics via internal listener (Docker network perspective)
docker exec agri-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --list

# Inspect active consumer groups
docker exec agri-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --list
```

## Seeded Demo Accounts
| Role | Email | Password |
|---|---|---|
| Admin (secured `/admin-login`) | `admin@agrimarket.in` | `Admin@Agri2026` |
| Farmer | `ramesh.farmer@agrimarket.in` | `Farmer@2026` |
| Wholesaler | `vikram.wholesale@agrimarket.in` | `Buyer@2026` |
| Retailer | `anita.retail@agrimarket.in` | `Buyer@2026` |
| Customer | `priya.customer@agrimarket.in` | `Customer@2026` |
