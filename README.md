
# Funds Transfer Service

A simplified Internet Banking backend with JWT authentication, account retrieval, and funds transfer logic. Includes a minimal React frontend for demo and testing.

----------

## Features

**Backend (Spring Boot)**

-   JWT login (`/auth/login`)
    
-   CUSTOMER / ADMIN role-based access
    
-   Get accounts for a user (`/accounts/{userId}`)
    
-   Fund transfers (`/transfers`) with some validation:
    
    -   Sufficient balance check to ensure user has more than transfer amount
        
    -   Prevents transfer to own account
        
    -   Daily limit (50,000,000 IDR)
        
    -   PENDING / SUCCESS / FAILED states
        
-   Global exception handling
    
-   Swagger UI documentation
    
-   H2 in-memory DB for demo
    
-   Unit tests for core logic
    

**Frontend (React)**

-   Login page
    
-   View accounts and balances
    
-   Perform transfers
    
-   Shows success or error responses
    

----------

## Running the Backend

### **Prerequisites**

-   Java 21
    
-   Maven
    

### **Run locally**

**IMPORTANT**: 
Create a `secrets.properties` file at root and save a Key-Value pair as:
`JWT_SECRET= < your secret >`
The secret key MUST be at least 256-bits

Then run:
`./mvnw clean spring-boot:run` 

Backend runs at:

`http://localhost:8080` 

### **Swagger UI**

`http://localhost:8080/swagger-ui/index.html` 

### **H2 Console**

`http://localhost:8080/h2-console`
JDBC URL: jdbc:h2:mem:fundsdb 

----------

## Run Tests

`./mvnw test` 

Includes tests for:

-   Transfer success/failure cases
    
-   RBAC access in AccountService
    

----------

## Running the Frontend
### **Prerequisites**

-   Node v22.18.0

Inside the `./ReactApp/funds-transfer-frontend/` folder:

`npm install`
`npm run dev` 

Frontend runs at:

`http://localhost:5173` 

Backend must be running first.  
CORS is enabled for `http://localhost:5173`.

----------

## Preloaded Demo Users 

| Username | Password  | Role     |
| -------- | --------- | -------- |
| user1    | password1 | CUSTOMER |
| user2    | password2 | CUSTOMER |
| admin1    | adminpassword1 | ADMIN    |


----------

## Example API Calls

### Login

`curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password1"}'` 

### Get Accounts

`curl http://localhost:8080/accounts/1 \
  -H "Authorization: Bearer <token>"` 

### Transfer Funds

`curl -X POST http://localhost:8080/transfers \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "sourceAccountNumber":"ACC-1001",
    "destinationAccountNumber":"ACC-2001",
    "amount":1000000,
    "currency":"IDR"
  }'` 
  
  Note: the token from Login step needs to be saved and used in the `curl` call

----------