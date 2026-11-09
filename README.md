# Dynamic Data Dashboard Builder

A full-stack **Dashboard as a Service** platform built with Spring Boot 3.x and React.js. Users can connect datasets, define metrics, and dynamically generate visual dashboard widgets (bar charts, line graphs, KPIs).

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2.5, Spring Data JPA, Spring Security |
| Database | PostgreSQL |
| Auth | JWT (stateless, HMAC-SHA256) |
| Cache | Caffeine (Spring Cache) |
| Export | Apache POI (CSV/Excel) |
| API Docs | SpringDoc OpenAPI / Swagger UI |
| Frontend | React 18, Vite, Recharts, react-grid-layout |

## Project Structure

```
dashboard-builder/
├── backend/                          # Spring Boot application
│   ├── pom.xml
│   └── src/main/java/com/axlero/dashboardbuilder/
│       ├── config/                   # Security, CORS, Cache, OpenAPI configs
│       ├── controllers/              # REST controllers (zero business logic)
│       ├── services/                 # Business logic layer
│       ├── repositories/             # Spring Data JPA repositories
│       ├── entities/                 # JPA entities + enums
│       ├── dto/                      # Java Records (auth, dashboard, metric, etc.)
│       ├── exceptions/               # @ControllerAdvice + custom exceptions
│       └── security/                 # JWT provider, filter, UserDetails
└── frontend/                         # React application
    └── src/
        ├── api/                      # Axios config with JWT interceptors
        ├── context/                  # AuthContext (JWT management)
        ├── services/                 # API service modules
        ├── components/               # Navbar, ChartWidget, DashboardGrid, etc.
        └── pages/                    # Login, Register, Workspaces, Dashboards
```

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+
- PostgreSQL 15+

### Database Setup
```sql
CREATE DATABASE dashboard_builder_db;
```

### Backend
```bash
cd backend
mvn spring-boot:run
```
Server starts at `http://localhost:8080`  
Swagger UI at `http://localhost:8080/swagger-ui.html`

### Frontend
```bash
cd frontend
npm install
npm run dev
```
App runs at `http://localhost:5173`

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT |
| GET | `/api/workspaces` | List user workspaces |
| POST | `/api/workspaces` | Create workspace |
| GET | `/api/dashboards/workspace/{id}` | Get dashboards in workspace |
| POST | `/api/dashboards` | Create dashboard |
| GET | `/api/dashboards/{id}` | Get dashboard with widgets |
| POST | `/api/widgets/dashboard/{id}` | Add widget to dashboard |
| POST | `/api/metrics/execute` | Execute dynamic metric query |
| POST | `/api/export/csv` | Export data as CSV |
| POST | `/api/export/excel` | Export data as Excel |

## Key Features

- **JWT Authentication**: Stateless auth with role-based access control
- **Dynamic Query Engine**: JPA native queries with SQL injection prevention (table whitelist + column regex validation)
- **Caffeine Caching**: Sub-100ms API responses on cached metric queries
- **Drag & Drop Dashboards**: react-grid-layout for widget positioning
- **6 Chart Types**: Bar, Line, Pie, Area, Doughnut, KPI via Recharts
- **Data Export**: CSV and Excel (Apache POI) download

