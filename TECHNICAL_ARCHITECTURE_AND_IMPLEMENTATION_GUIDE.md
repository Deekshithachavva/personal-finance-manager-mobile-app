# Technical Architecture And Implementation Guide

This file explains the application from a more technical point of view.

It is meant for developers who want to understand:

- the tech stack
- the architecture
- authentication and JWT flow
- frontend and backend responsibilities
- database structure
- key business rules
- major API flows
- local development/runtime details

---

## 1. System Overview

This project is a **full-stack personal finance application** built with:

- a **Flutter frontend**
- a **Spring Boot backend**
- a **MySQL database**

At runtime, the system works like this:

1. Flutter renders the UI and collects user input
2. Flutter sends HTTP requests to the backend
3. Spring Security validates the JWT token for protected APIs
4. controllers receive the request
5. services apply business rules
6. repositories query or update MySQL through JPA/Hibernate
7. the backend returns JSON
8. Flutter parses JSON into models and updates the UI

---

## 2. Tech Stack

### Frontend

- **Flutter**
- **Dart**
- **Provider** for state management
- **http** package for REST API calls
- **shared_preferences** for local persistence
- **intl** for formatting dates/currency
- **fl_chart** for analytics charts

Configured in:

- [pubspec.yaml](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/pubspec.yaml)

### Backend

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Web**
- **Spring Data JPA**
- **Spring Security**
- **Hibernate**
- **MySQL**
- **JWT** via `jjwt`
- **Jakarta Validation**

Configured in:

- [pom.xml](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/pom.xml)
- [application.properties](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/resources/application.properties)

### Database

- **MySQL**
- schema represented by JPA entities
- startup SQL seed file also exists

Relevant files:

- [schema.sql](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/resources/schema.sql)
- [User.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/User.java)
- [Category.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Category.java)
- [Expense.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Expense.java)
- [Budget.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Budget.java)
- [Income.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Income.java)

---

## 3. Repository Structure

### Frontend structure

- `lib/main.dart` = app entry point and route setup
- `lib/screens/` = UI screens
- `lib/providers/` = app-level state
- `lib/services/` = HTTP client layer
- `lib/models/` = request/response data models
- `lib/utils/` = theme and shared utilities
- `lib/widgets/` = reusable UI building blocks

### Backend structure

- `controllers/` = REST endpoints
- `services/impl/` = business logic implementation
- `repositories/` = database access
- `entities/` = ORM entity mappings
- `dto/` = API transport objects
- `security/` = JWT auth and security configuration
- `config/` = app startup/config behavior

This is a classic layered backend architecture:

`Controller -> Service -> Repository -> Database`

and a classic mobile client architecture:

`Screen -> Provider / ApiService -> REST API`

---

## 4. Frontend Architecture

### App startup

Entry file:

- [main.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/main.dart)

Main responsibilities:

- create `ThemeProvider`
- create `AuthProvider`
- configure routes
- decide whether to show login or dashboard through `AuthWrapper`

### State management

Two core providers exist:

- [auth_provider.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/providers/auth_provider.dart)
- [theme_provider.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/providers/theme_provider.dart)

`AuthProvider` handles:

- auth token presence
- current logged-in user
- login/register/logout flow
- startup auth restoration

`ThemeProvider` handles:

- dark mode toggle
- persistence of theme selection in local storage

### API client layer

Main file:

- [api_service.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/services/api_service.dart)

Responsibilities:

- choose API base URL by platform
- build HTTP requests
- attach auth header
- parse JSON
- map data into Dart models
- normalize error messages

Important Android emulator detail:

- Android emulator uses `10.0.2.2` instead of `localhost`

That logic is implemented in `ApiService.baseUrl`.

### UI screens

Key screens:

- [login_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/login_screen.dart)
- [register_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/register_screen.dart)
- [dashboard_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/dashboard_screen.dart)
- [add_expense_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/add_expense_screen.dart)
- [budgets_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/budgets_screen.dart)
- [analytics_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/analytics_screen.dart)

Each screen usually:

1. loads data in `initState`
2. calls `ApiService`
3. stores local UI state with `setState`
4. renders widgets from model data

The frontend is mostly **stateful-screen driven**, not heavily abstracted into separate controller/viewmodel layers.

---

## 5. Backend Architecture

### Controllers

Controllers expose REST APIs and convert HTTP input into service calls.

Main controllers:

- [AuthController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/AuthController.java)
- [UserController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/UserController.java)
- [ExpenseController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/ExpenseController.java)
- [BudgetController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/BudgetController.java)
- [CategoryController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/CategoryController.java)
- [AnalyticsController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/AnalyticsController.java)
- [AiInsightsController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/AiInsightsController.java)

Controllers are intentionally thin. Most rules live in services.

### Services

Service implementations:

- [UserServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/UserServiceImpl.java)
- [ExpenseServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/ExpenseServiceImpl.java)
- [BudgetServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/BudgetServiceImpl.java)
- [AnalyticsServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/AnalyticsServiceImpl.java)
- [IncomeServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/IncomeServiceImpl.java)
- [AiInsightsServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/AiInsightsServiceImpl.java)

Services contain business logic like:

- validation
- ownership checks
- date-range normalization
- duplicate prevention
- budget overlap prevention
- DTO/entity conversion
- aggregation logic

### Repositories

Repositories use Spring Data JPA and custom queries.

Main repository files:

- [UserRepository.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/repositories/UserRepository.java)
- [CategoryRepository.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/repositories/CategoryRepository.java)
- [ExpenseRepository.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/repositories/ExpenseRepository.java)
- [BudgetRepository.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/repositories/BudgetRepository.java)
- [IncomeRepository.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/repositories/IncomeRepository.java)

These repositories provide:

- CRUD operations
- pagination
- custom date-range queries
- aggregates like SUM, COUNT, AVG, MIN, MAX
- ownership-aware lookups

---

## 6. Authentication And JWT Implementation

This is one of the most important technical parts of the app.

### Relevant files

- [SecurityConfig.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/security/SecurityConfig.java)
- [JwtAuthFilter.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/security/JwtAuthFilter.java)
- [JwtUtil.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/security/JwtUtil.java)
- [UserDetailsServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/security/UserDetailsServiceImpl.java)
- [AuthController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/AuthController.java)

### Security configuration

`SecurityConfig` defines:

- which endpoints are public
- which endpoints require authentication
- that the app is stateless
- JWT filter registration
- password encoder bean
- authentication provider
- CORS policy

Current access model:

- `/api/auth/**` is public
- most business endpoints require authentication
- JWT is checked on each request

### Password handling

Passwords are **not stored as plain text**.

They are hashed using:

- `BCryptPasswordEncoder`

Registration flow:

1. user submits register request
2. `UserServiceImpl.registerUser()` validates uniqueness
3. password is hashed
4. user is saved
5. JWT token is returned

### JWT request flow

Protected request flow:

1. Flutter sends `Authorization: Bearer <token>`
2. `JwtAuthFilter` extracts the token
3. `JwtUtil` validates the token
4. username is extracted from token
5. `UserDetailsServiceImpl` loads user details
6. Spring Security context is populated
7. controller methods can trust authentication state

### Why both JWT and user lookup are used

The JWT proves identity, but the backend still loads the user record so that:

- current roles/authorities are available
- user existence is confirmed
- downstream code can access the authenticated principal safely

### Frontend auth handling

Flutter auth flow lives mainly in:

- [auth_provider.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/providers/auth_provider.dart)
- [api_service.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/services/api_service.dart)

Frontend stores token in `SharedPreferences` using key:

- `auth_token`

Startup restore logic:

1. read token from local storage
2. if token exists, call `/api/users/profile`
3. if profile loads, user stays authenticated
4. otherwise token is removed

This prevents stale invalid tokens from keeping the app in a broken logged-in state.

---

## 7. Database Model And Relationships

### Users

Table purpose:

- identity and account settings

Entity:

- [User.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/User.java)

Relationships:

- one user has many expenses
- one user has many budgets
- one user can have many custom categories
- one user can have many income entries

### Categories

Entity:

- [Category.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Category.java)

Fields:

- name
- type: `EXPENSE` or `INCOME`
- color
- icon
- `isDefault`
- optional `user`

Meaning:

- if `user == null`, it is a global default category
- if `user != null`, it is a user-created category

### Expenses

Entity:

- [Expense.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Expense.java)

Fields:

- amount
- description
- category
- user
- date
- recurring flags

### Budgets

Entity:

- [Budget.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Budget.java)

Fields:

- category
- user
- amount
- period
- start date
- end date

Unique constraint:

- user + category + period + start date

This helps prevent duplicate budget periods.

### Income

Entity:

- [Income.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/entities/Income.java)

Used mainly for:

- income storage
- analytics and AI-oriented financial calculations

---

## 8. DTO Strategy

DTOs are used to separate:

- internal entity structure
- API request/response structure

Examples:

- [UserDto.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/dto/UserDto.java)
- [ExpenseDto.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/dto/ExpenseDto.java)
- [BudgetDto.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/dto/BudgetDto.java)
- [CategoryDto.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/dto/CategoryDto.java)
- [AnalyticsDto.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/dto/AnalyticsDto.java)

Why DTOs are useful:

- avoid exposing entity internals directly
- shape API payloads for frontend needs
- allow validation rules at API boundary
- keep serialization safer and cleaner

---

## 9. Expense Management Logic

### Main backend flow

Files:

- [ExpenseController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/ExpenseController.java)
- [ExpenseServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/ExpenseServiceImpl.java)

### Core rules implemented

- amount must be positive
- category must exist
- category must belong to the user or be a default category
- date range filters must be valid
- ownership is checked before update/delete

### Notable implementation detail

The service allows:

- default categories
- user-created categories

but blocks:

- another user’s private category

This is a critical multi-user data isolation rule.

### Frontend expense flow

Main screen:

- [add_expense_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/add_expense_screen.dart)

Frontend logic:

- load categories on start
- validate form
- send JSON to backend
- show snackbar on success/failure

---

## 10. Budget Management Logic

### Main backend flow

Files:

- [BudgetController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/BudgetController.java)
- [BudgetServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/BudgetServiceImpl.java)

### Core business rules

- budget amount must be positive
- category must be accessible by the user
- month and year must be valid
- start date cannot be after end date
- same category/month budget cannot be duplicated
- overlapping budget windows are prevented

### Why overlap detection exists

If overlapping budgets were allowed, analytics and dashboard comparisons could become ambiguous.

Example problem:

- one Groceries budget from March 1 to March 31
- another Groceries budget from March 10 to March 31

The app would not know which one is the real reference budget.

### Frontend budget flow

Main screen:

- [budgets_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/budgets_screen.dart)

Recent implementation details:

- if categories exist, user selects one in a dropdown
- if categories do not exist, user is guided to create one
- user can create a custom category inline from the budget dialog

This makes budget creation resilient even for fresh databases.

---

## 11. Category Management Logic

### Files

- [CategoryController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/CategoryController.java)
- [CategoryRepository.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/repositories/CategoryRepository.java)

### Key logic

The backend now guarantees starter categories at runtime.

Why this was needed:

- relying only on `schema.sql` is not enough for old local databases
- existing DBs may already exist without having seeded default categories

Current solution:

1. `GET /api/categories` calls `ensureDefaultCategories(type)`
2. backend checks whether each expected default category exists
3. missing ones are created automatically
4. response returns both:
   - global defaults
   - user-specific categories

### Query behavior

`findByUserOrDefault()` returns categories filtered by:

- correct type
- either current user category or global default category

This avoids mixing irrelevant categories into the dropdown list.

---

## 12. Analytics Implementation

### Main backend files

- [AnalyticsController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/AnalyticsController.java)
- [AnalyticsServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/AnalyticsServiceImpl.java)

### Main frontend file

- [analytics_screen.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/screens/analytics_screen.dart)

### Backend analytics endpoints currently used by UI

- `/api/analytics/expense-summary`
- `/api/analytics/category-breakdown`
- `/api/analytics/monthly-trends`
- `/api/analytics/spending-insights`

### Expense summary logic

`AnalyticsServiceImpl.getExpenseSummary()` computes:

- total expenses
- average daily expense
- expense count
- minimum expense
- maximum expense
- median expense

This data comes from repository aggregation methods plus some service-side math.

### Category breakdown logic

`getCategoryBreakdown()`:

1. loads categories for the user
2. calculates total amount spent in each category for a date range
3. removes zero-spend categories
4. computes percentages
5. sorts descending by amount

### Frontend chart logic

The frontend does additional chart shaping:

- build date buckets
- map expenses into those buckets
- map budgets into overlapping periods
- create comparison points for charts

Important design detail:

- backend provides the financial source data
- frontend transforms it into visual chart series

This avoids overly specialized chart-only endpoints.

---

## 13. AI Insights Module

### Files

- [AiInsightsController.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/controllers/AiInsightsController.java)
- [AiInsightsServiceImpl.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/services/impl/AiInsightsServiceImpl.java)

### Scope

This module is more advanced than the standard analytics module.

It exposes endpoints for:

- spending pattern analysis
- category trends
- recurring expense analysis
- savings rate
- year-over-year comparison
- budget recommendations
- anomaly detection
- spending forecast
- savings opportunities
- spending frequency analysis

### Architectural note

This is implemented as a separate service/controller pair rather than being mixed into the standard analytics controller.

That separation is good because:

- normal analytics stays simpler
- AI-like analysis can evolve independently
- future UI integration can consume these endpoints when ready

---

## 14. Error Handling And Validation

### Validation

The backend uses:

- Jakarta Bean Validation
- custom service-level validation
- domain-specific checks in service classes

Examples:

- duplicate username/email checks
- positive amount checks
- date range validation
- category ownership validation
- duplicate budget prevention

### Exceptions

Relevant files:

- [GlobalExceptionHandler.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/exceptions/GlobalExceptionHandler.java)
- [ValidationException.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/exceptions/ValidationException.java)
- [ResourceNotFoundException.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/exceptions/ResourceNotFoundException.java)

Frontend also has lightweight validation before sending requests, but the backend is the final authority.

---

## 15. Local Persistence On Frontend

### SharedPreferences usage

Used for:

- auth token
- dark mode preference

Files:

- [auth_provider.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/providers/auth_provider.dart)
- [theme_provider.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/providers/theme_provider.dart)

Stored values include:

- `auth_token`
- `dark_mode`

This is local device persistence, not backend persistence.

---

## 16. Networking And API Design

### API style

The backend follows a typical JSON REST style:

- `POST` for create/login/register
- `GET` for fetch/list
- `PUT` for update
- `DELETE` for removal

### Pagination

Expense and budget APIs use pageable endpoints.

Why:

- protects performance
- keeps responses smaller
- works better for long history data

### Token-based auth on API calls

Most frontend methods in `ApiService`:

1. read token from `SharedPreferences`
2. add `Authorization` header
3. send request

This keeps auth handling centralized.

---

## 17. Theme And UI System

### Files

- [theme.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/utils/theme.dart)
- [theme_provider.dart](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/lib/providers/theme_provider.dart)

### Implementation

The app defines:

- a full light theme
- a full dark theme
- color tokens
- typography settings
- input decoration styles
- button themes

This is cleaner than styling each widget manually.

### Benefit

When you change theme tokens in one place, the entire app updates consistently.

---

## 18. Demo Data And Seeding

### Files

- [DemoDataSeeder.java](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/java/com/personalfinance/backend/config/DemoDataSeeder.java)
- [seed_demo_data.cmd](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/seed_demo_data.cmd)

### Purpose

The demo seeder creates realistic data for showcasing the app.

Current seed behavior:

- creates/updates a dedicated demo user
- ensures default categories exist
- creates custom categories
- inserts budgets, expenses, and income across a defined date range
- avoids endlessly duplicating data by rebuilding demo user data

This is intentionally implemented as an optional startup runner gated by property:

- `app.demo-data.seed=true`

That means demo data is not inserted on every normal app run unless explicitly requested.

---

## 19. Local Development And Runtime Details

### Backend runtime

Default config:

- port `8080`
- MySQL database `personal_finance_db`
- username `root`
- password `root`

Configured in:

- [application.properties](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/src/main/resources/application.properties)

### JPA mode

Current setting:

- `spring.jpa.hibernate.ddl-auto=update`

Meaning:

- Hibernate updates schema based on entities
- but one-time SQL seed assumptions may not always be enough

That is why runtime category seeding was necessary.

### Emulator/dev tooling

Relevant repo files:

- [prepare_android_emulator.cmd](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/prepare_android_emulator.cmd)
- [.vscode/launch.json](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/.vscode/launch.json)
- [.vscode/tasks.json](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/.vscode/tasks.json)

These support:

- waking/unlocking emulator before launch
- smoother VS Code launch behavior

### Backend run helper

- [run_backend.cmd](c:/Users/ASUS/Desktop/git/personal-finance-manager-mobile-app/run_backend.cmd)

This was adapted to use local Maven from `.tools/maven/` if needed.

---

## 20. Important Business Rules Implemented

These rules are especially important to understand because they protect data correctness.

### Auth rules

- only public auth endpoints are open
- business endpoints require a valid JWT

### User rules

- username must be unique
- email must be unique
- password is stored hashed, never plain

### Category rules

- categories are typed as `EXPENSE` or `INCOME`
- default categories are shared
- custom categories belong to one user
- user cannot use another user’s private category

### Expense rules

- amount must be positive
- date ranges must be valid
- category ownership is validated

### Budget rules

- amount must be positive
- duplicate budget month/category combinations are blocked
- overlapping budget windows are blocked

### Analytics rules

- date ranges are validated
- totals are built from expense repository aggregates

---

## 21. Full Example Request Flow

Example: creating a budget

### Frontend

1. user opens budgets screen
2. user selects category and amount
3. Flutter builds a `Budget` model
4. `ApiService.createBudget()` sends POST request

### Backend security

1. JWT token is extracted by `JwtAuthFilter`
2. token is validated
3. security context is set

### Backend application layer

1. `BudgetController.createBudget()` receives DTO
2. controller normalizes missing defaults
3. `BudgetServiceImpl.createBudget()` validates:
   - user
   - category ownership
   - amount
   - dates
   - duplicates
   - overlap
4. entity is saved through `BudgetRepository`

### Response

1. budget is converted to DTO
2. JSON response is sent back
3. Flutter reloads budgets and updates the UI

This exact pattern is repeated in most features with different DTOs and services.

---

## 22. Strengths Of Current Architecture

- clear separation between UI, API, business logic, and persistence
- stateless JWT-based backend
- reusable API service layer on Flutter side
- good use of DTOs
- ownership validation for user data safety
- analytics kept separate from CRUD services
- expandable AI/insights layer
- demo seeding support for testing and presentations

---

## 23. Current Technical Caveats

A few practical realities of the current codebase:

- some older docs in the repo are broader than the exact current implementation
- frontend does more chart shaping locally instead of requesting prebuilt chart data
- income exists mainly on the backend/data side and is less exposed in current mobile screens
- the app depends on local MySQL credentials from `application.properties`
- Windows local Flutter workflows may require `--no-pub` depending on symlink/developer-mode setup

These are not necessarily bugs, but they are important implementation realities.

---

## 24. Short Technical Summary

If you want one compact mental model, use this:

- **Flutter** handles UI, local state, and API calls
- **Spring Boot** handles security, validation, business logic, and JSON APIs
- **MySQL** stores users, categories, expenses, budgets, and income
- **JWT** secures protected requests without server-side sessions
- **JPA repositories** abstract most database access
- **services** enforce real business rules
- **analytics** combines repository aggregates and frontend chart shaping to produce dashboards and reports

That is the technical core of the application.

