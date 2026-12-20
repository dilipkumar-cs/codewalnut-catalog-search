# Catalog product search

A product search app: a Spring Boot API with MongoDB, and a React page.

## What's in the app

- **Search page:** type the start of a product name (for example `alpha`) and optionally pick a category
  (Tools, Office, Electronics). Results show name, category, price and ID, 20 per page, with
  Previous/Next buttons.
- **Search API:** `GET /api/products/search?q=alpha&category=TOOLS&page=0&size=20`
- **Sample data:** 50,007 products, loaded automatically on first start.

## How to run

You need Java 21+, Node 20+, and MongoDB running on `localhost:27017`.

**1. Start the API** (http://localhost:8080)

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

**2. Start the UI** (http://localhost:5173)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

## Run the tests

```bash
cd backend && ./mvnw verify   # needs Docker, or set TEST_MONGODB_URI=mongodb://localhost:27017/catalog_test
cd frontend && npm test
```
