# COMP303-001 Online Marketplace Management System

Four independent projects in one Git repository: Eureka (8761), marketplace-service (8081), api-gateway (8082), React (5173). React → Gateway → Marketplace → MongoDB. Both services register with Eureka. Thymeleaf is served by Marketplace.

## Requirements
Java 17 or 21, Maven 3.9+, Node.js 20+, Docker Desktop with Compose, optionally Python 3 and Postman. All applications bind to localhost for classroom use. Internet is needed to download dependencies. MongoDB must be a replica set because order placement and cancellation are transactional.

## Run on Windows
From repository root in PowerShell, start Docker Desktop, then:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\init-mongo.ps1
```

Open four separate PowerShell terminals in the repository root. Start each in order, checking for successful startup:

```powershell
cd eureka-server
mvn spring-boot:run
```
```powershell
cd marketplace-service
mvn spring-boot:run
```
```powershell
cd api-gateway
mvn spring-boot:run
```
```powershell
cd react-frontend
npm install
npm run dev
```

Eureka: http://localhost:8761 (wait for MARKETPLACE-SERVICE and API-GATEWAY to register). React: http://localhost:5173. Thymeleaf: http://localhost:8081/manage/products. API Gateway: http://localhost:8082/api/products.

Demo credentials: admin / admin-demo-303 (read and write); viewer / viewer-demo-303 (read only). Gateway uses a separate internal service account. Environment variables ADMIN_PASSWORD, VIEWER_PASSWORD and SERVICE_PASSWORD override defaults; use matching SERVICE_PASSWORD in both Java applications. These are local demonstration credentials, not production secrets. CSRF is disabled for the local demonstration; do not deploy as-is. No cloud deployment is claimed.

## Sample records and verification
From the root after registration:

```powershell
python scripts/smoke_test.py
```

This runs HTTP checks and leaves example records in MongoDB. Import `postman/Marketplace.postman_collection.json` and run the collection in order to generate another sample data set. The database collections are sellers, products, customers and orders. To export actual data after testing, run `powershell -ExecutionPolicy Bypass -File .\scripts\export-mongo.ps1` from the root (or use MongoDB Compass). To inspect: `docker compose exec mongo mongosh marketplace` and `db.products.find()`.

Unit tests: `mvn test` in marketplace-service; `npm test` and `npm run build` in react-frontend. Run `mvn test` in the other Java projects to compile them. Do not report tests as passing until you see actual results.

## Business rules
Server determines order prices and quantities; rejects insufficient stock; cancels only Placed or Processing and restores stock. Order status: Placed → Processing → Shipped → Delivered. Order updates allow shipping address/status, not rewriting purchased items. Delete order after cancellation; preserve historical customer/product references. Sellers with products cannot be deleted. Backend validation is authoritative. Innovative feature: low-stock dashboard count.

## Submission checklist
Replace all TODO header placeholders with actual student name(s), ID(s) and date; add actual group number to folder name per instructor. Record your actual commits, screenshots, test results and demo. One team member submits the project ZIP; every member submits their own reflection before presentation. Obtain instructor permission if working alone. Do not commit real credentials, generated target/node_modules, or private data.

This code is a generated implementation draft. Maven dependencies and a MongoDB runtime were unavailable in the generation environment; run the above checks before submission. See docs/DEMO.md for coverage and limitations.

