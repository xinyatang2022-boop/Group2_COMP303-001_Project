
# Online Marketplace Management System

## 1. Project Information

- Course: COMP303-001 - Enterprise Application Development
- Group: Group 2
- Submission Date: December 9, 2026

### Team Members

- Mikias Gifiom
- Troy Simpson
- Xinya Tang
- Reinaldo Pang Wei Zhu

## 2. Project Overview

The Online Marketplace Management System is a microservice-based application designed to manage sellers, products, customers, and orders.

The system supports marketplace administration through both React and Thymeleaf interfaces. It provides reactive REST APIs, database integration, authentication, role-based access control, inventory management, and order processing.

## 3. System Architecture

```mermaid
flowchart TD
    R[React Frontend - 5173] --> G[API Gateway - 8082]
    G --> M[Marketplace Service - 8081]
    M --> D[(MongoDB - 27017)]
    T[Thymeleaf Interface] --> M
    G -. Service Registration .-> E[Eureka Server - 8761]
    M -. Service Registration .-> E
```

### Project Components

| Component | Port | Responsibility |
|---|---|---|
| Eureka Server | 8761 | Service registration and discovery |
| Marketplace Service | 8081 | Business logic, reactive APIs, MongoDB and Thymeleaf |
| API Gateway | 8082 | REST API integration using WebClient |
| React Frontend | 5173 | Marketplace management interface |
| MongoDB | 27017 | Persistent data storage |

The React application communicates with the API Gateway. The Gateway forwards requests to the Marketplace Service, which manages the MongoDB database.

## 4. Technologies Used

- Java 17 / Java 21
- Spring Boot
- Spring WebFlux
- Project Reactor: Flux and Mono
- Spring Cloud Netflix Eureka
- Spring WebClient
- Spring Security
- Reactive MongoDB
- Thymeleaf
- React
- JavaScript, HTML and CSS
- Vite
- Docker and Docker Compose
- Maven
- JUnit and Mockito
- Postman
- Git and GitHub

## 5. Main Features

### Seller Management

- Create, view, update and delete sellers.
- Manage seller contact information and business status.
- View products associated with sellers.

### Product Management

- Create, view, update and delete products.
- Search products by name.
- Filter products by category and seller.
- Manage prices, quantities and availability.
- Display low-stock warnings.

### Customer Management

- Register customers.
- View and update customer information.
- Delete eligible customer records.
- View customer order history.

### Order Management

- Create orders containing multiple products.
- Automatically calculate order totals.
- Validate available inventory.
- Reduce inventory when an order is placed.
- Restore inventory when an eligible order is cancelled.
- Update order status and shipping information.
- Display order details and customer order history.

### User Authentication

- Administrator access with management permissions.
- Viewer access with read-only permissions.
- Backend authorization and validation.
- React login persistence during browser refresh.

### Additional Features

- Dashboard summary cards.
- Low-stock inventory alerts.
- Color-coded status indicators.
- Structured record details.
- Consistent React and Thymeleaf interfaces.
- User-friendly success and error messages.

## 6. Project Structure

```text
Group2_COMP303-001_Project/
├── api-gateway/
├── docs/
│   └── DEMO.md
├── eureka-server/
├── marketplace-service/
├── postman/
│   └── Marketplace.postman_collection.json
├── react-frontend/
├── sample-data/
│   ├── sellers.json
│   ├── products.json
│   ├── customers.json
│   └── orders.json
├── scripts/
│   ├── init-mongo.ps1
│   ├── import-mongo.ps1
│   ├── export-mongo.ps1
│   └── smoke_test.py
├── .gitignore
├── compose.yaml
└── README.md
```

## 7. Prerequisites

Install the following software before running the application:

- Java JDK 17 or 21
- Apache Maven 3.9 or later
- Node.js 20 or later
- npm
- Docker Desktop with Docker Compose
- Git

Optional development and testing tools:

- Eclipse IDE
- Visual Studio Code
- Postman
- Python 3

Verify the development environment:

```powershell
java -version
mvn -version
node -v
npm -v
docker --version
docker compose version
```

## 8. Application Setup and Startup

Open PowerShell in the project root directory.

### Step 1: Start MongoDB

Start Docker Desktop and execute:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\init-mongo.ps1
```

Wait until the following message appears:

```text
MongoDB replica set ready.
```

MongoDB uses a replica set to support transactional order placement and cancellation.

### Step 2: Import Sample Data

From the project root, execute:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\import-mongo.ps1
```

This script imports the four sample collections into the marketplace database.

The script uses upsert mode. Existing records with matching IDs may be replaced by the sample records. Import the sample data before creating new demonstration records.

### Step 3: Start Eureka Server

Open a new terminal in the project root:

```powershell
cd eureka-server
mvn spring-boot:run
```

Eureka Dashboard:

http://localhost:8761

### Step 4: Start Marketplace Service

Open another terminal in the project root:

```powershell
cd marketplace-service
mvn spring-boot:run
```

Marketplace Service:

http://localhost:8081

### Step 5: Start API Gateway

Open another terminal in the project root:

```powershell
cd api-gateway
mvn spring-boot:run
```

API Gateway:

http://localhost:8082

Verify that MARKETPLACE-SERVICE and API-GATEWAY are registered with Eureka.

### Step 6: Start React Frontend

Open another terminal in the project root:

```powershell
cd react-frontend
npm ci
npm run dev
```

React application:

http://localhost:5173

### Alternative Java Startup Method

The three Spring Boot projects can also be imported into Eclipse as existing Maven projects and started using Run As > Spring Boot App.

Start the projects in the same order:

1. Eureka Server
2. Marketplace Service
3. API Gateway

## 9. Application URLs

| Application | URL |
|---|---|
| Eureka Dashboard | http://localhost:8761 |
| React Frontend | http://localhost:5173 |
| Thymeleaf Products | http://localhost:8081/manage/products |
| Thymeleaf Sellers | http://localhost:8081/manage/sellers |
| Thymeleaf Customers | http://localhost:8081/manage/customers |
| Thymeleaf Orders | http://localhost:8081/manage/orders |
| Gateway Product API | http://localhost:8082/api/products |

## 10. Demonstration Accounts

| Role | Username | Password |
|---|---|---|
| Administrator | admin | admin-demo-303 |
| Viewer | viewer | viewer-demo-303 |

Administrators can manage marketplace records. Viewers have read-only access.

These credentials are intended only for local classroom demonstrations.

Environment variables ADMIN_PASSWORD, VIEWER_PASSWORD and SERVICE_PASSWORD can override the default passwords. The internal service password must match between the two Java microservices.

## 11. REST API Endpoints

Base URL:

```text
http://localhost:8082/api
```

### General CRUD Operations

The following operations are available for sellers, products, customers and orders, subject to the applicable business rules.

| Method | Endpoint | Description |
|---|---|---|
| GET | /{resource} | Retrieve records |
| GET | /{resource}/{id} | Retrieve record details |
| POST | /{resource} | Create a record |
| PUT | /{resource}/{id} | Update a record |
| DELETE | /{resource}/{id} | Delete an eligible record |

Supported resources:

- sellers
- products
- customers
- orders

### Additional Operations

| Method | Endpoint | Description |
|---|---|---|
| GET | /products?name=Mouse | Search products |
| GET | /products?category=Electronics | Filter by category |
| GET | /products?sellerId={id} | Filter by seller |
| GET | /orders?customerId={id} | Customer order history |
| PATCH | /orders/{id}/status | Update order status |

## 12. Business Rules

- The backend calculates the final order amount.
- Product prices and order quantities must be valid.
- Orders cannot exceed available inventory.
- Successful order placement reduces product stock.
- Eligible order cancellation restores product stock.
- Orders follow the supported status transitions.
- Invalid status transitions are rejected.
- Existing order items cannot be arbitrarily rewritten.
- Records with protected references cannot be deleted.
- Backend validation and authorization are authoritative.

### Order Lifecycle

```mermaid
flowchart LR
    A[Placed] --> B[Processing]
    B --> C[Shipped]
    C --> D[Delivered]
    A --> E[Cancelled]
    B --> E
```

## 13. MongoDB Sample Data

Database name: marketplace

| Collection | Sample Records |
|---|---:|
| sellers | 2 |
| products | 3 |
| customers | 2 |
| orders | 3 |
| Total | 10 |

The sample JSON files preserve MongoDB ObjectId and date information using Extended JSON.

All four sample collections were successfully imported into an independent test database, with 10 records imported and no failed records.

### Inspect Database

```powershell
docker compose exec mongo mongosh marketplace
```

Example MongoDB commands:

```javascript
show collections
db.sellers.find()
db.products.find()
db.customers.find()
db.orders.find()
```

### Export Data

From the project root:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\export-mongo.ps1
```

The exported JSON files are stored in the sample-data directory.

## 14. Testing

### Backend Unit Tests

```powershell
cd marketplace-service
mvn test
```

JUnit and Mockito are used to test marketplace and order service logic.

### Frontend Unit Test and Build

```powershell
cd react-frontend
npm test
npm run build
npm audit
```

### Postman Testing

Import the following collection into Postman:

```text
postman/Marketplace.postman_collection.json
```

Run the collection after starting all application services.

The collection creates demonstration records, so running it may change the contents of the database.

### Optional Smoke Test

From the project root:

```powershell
python scripts/smoke_test.py
```

The smoke test creates additional demonstration records while checking API operations.

### Verified Test Results

| Test | Result |
|---|---|
| Backend JUnit and Mockito | 3/3 passed |
| React calculation unit test | 1/1 passed |
| Postman collection | 12/12 passed |
| React production build | Passed |
| npm security audit | 0 vulnerabilities at last check |
| Seller, product, customer and order CRUD | Passed |
| Product search and filtering | Passed |
| Customer order history | Passed |
| Order total calculation | Passed |
| Inventory reduction and restoration | Passed |
| Administrator and viewer authorization | Passed |
| React login persistence | Passed |
| React and Thymeleaf data synchronization | Passed |
| MongoDB sample data restoration | 10/10 records |
| Service recovery after restart | Passed |

### HTTP Error Handling

| HTTP Status | Scenario |
|---|---|
| 400 Bad Request | Invalid data or status transition |
| 401 Unauthorized | Invalid authentication |
| 403 Forbidden | Unauthorized write operation |
| 404 Not Found | Nonexistent record |
| 409 Conflict | Insufficient inventory or business conflict |
| 503 Service Unavailable | Marketplace Service unavailable |

These error scenarios were verified during local application testing.

## 15. Troubleshooting

### MongoDB Is Not Ready

Ensure Docker Desktop is running and execute:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\init-mongo.ps1
```

Check the replica set:

```powershell
docker compose exec mongo mongosh --quiet --eval "rs.status()"
```

The MongoDB member should have PRIMARY status.

### API Gateway Returns HTTP 503

- Confirm that Marketplace Service is running.
- Confirm that Eureka Server is running.
- Verify both services are registered.
- Retry the API request after service registration.

### React Cannot Connect to the API

- Confirm that API Gateway is running on port 8082.
- Confirm that React is running on port 5173.
- Check the Vite proxy configuration.
- Verify the login credentials.

### Sample Import Reports Zero Imported Records

When importing into an existing database, inspect the collection contents and record counts before assuming that the import failed.

The provided sample JSON files were verified by importing them into a separate empty database.

## 16. Stopping the Application

Stop the React and Spring Boot applications using Ctrl+C in their terminals or the Stop button in Eclipse.

From the project root:

```powershell
docker compose stop
```

This stops MongoDB without intentionally deleting the stored data.

Do not use docker compose down -v unless you intend to remove the database volume.

## 17. Known Limitations

- The application is configured for local classroom demonstration.
- Cloud deployment has not been performed.
- Demonstration credentials are not production credentials.
- React uses sessionStorage for Basic Authentication persistence.
- The authentication design should be replaced with a more secure production session mechanism before public deployment.
- CSRF protection is disabled for the local demonstration.
- The automated frontend test focuses on order total calculation. Other interface behavior was tested manually.
- The backend enforces authorization even when an unavailable action is visible in the interface.

## 18. Conclusion

The Online Marketplace Management System demonstrates a reactive microservice architecture with service discovery, REST API integration, MongoDB persistence, authentication, inventory management, order processing, and two management interfaces.

The application has been developed and verified in a local environment for the COMP303 group project.
