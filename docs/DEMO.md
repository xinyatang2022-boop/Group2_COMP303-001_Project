# Demo and acceptance checklist

1. Show Eureka with two registered services and explain WebClient discovery.
2. Sign into React as admin; create seller, product and customer, edit and search products.
3. Place a multi-product order and verify calculated total and decreased stock in MongoDB. Try excessive quantity, invalid email and negative price; verify errors and unchanged stock. Test invalid order status, then valid progression. Cancel a separate order and verify stock restored.
4. Show Thymeleaf management screens and repeat a CRUD action.
5. Sign into React as viewer; demonstrate read-only access and HTTP 403 for write using Postman. Test missing record HTTP 404. Stop marketplace-service and verify gateway returns HTTP 503, then restart it.
6. Show Maven JUnit/Mockito results, React unit test and build, Postman results, smoke script and MongoDB collections. Export sample collections for submission if needed.
7. Explain actual Git commits and personal contribution. Complete the instructor's reflection template honestly with evidence before the presentation.

## Limitations and remaining verification
- Java compilation, browser rendering, Eureka and transactional MongoDB operations need local testing. No actual MongoDB export or runtime screenshots are included yet.
- Local demo credentials and disabled CSRF are not production security. Cloud deployment is optional according to the Week 13 announcement; do not claim deployment unless completed.
- UI offers a generic form and table per entity; order item selection and totals are supported, and backend controls final amount. Browser/component interaction needs manual verification; automated frontend test currently covers calculation only.
- This is a solo-friendly implementation structure, not permission to bypass the instructor's 3–4 person requirement. Confirm approval and AI-use rules.
