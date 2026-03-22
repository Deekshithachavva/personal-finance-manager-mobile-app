# Beginner Feature And Logic Guide

This file explains the project in simple language.

The goal is to help a new developer understand:

- what features exist
- why each feature exists
- how the feature works logically
- how the feature is implemented technically
- where to go in the code when changing something

---

## 1. What This Project Is

This project is a **personal finance manager** with:

- a **Flutter mobile app** for the user interface
- a **Spring Boot backend** for business logic and APIs
- a **MySQL database** for persistent storage

In simple words:

1. the user opens the mobile app
2. the app talks to the backend through HTTP APIs
3. the backend validates the request
4. the backend reads or writes data in MySQL
5. the backend sends JSON back to Flutter
6. Flutter shows the result on screen

---

## 2. Big Picture Architecture

### Frontend side

The frontend is inside the `lib/` folder.

Main parts:

- `screens/` = what the user sees
- `providers/` = app state like login state and theme state
- `services/` = code that calls backend APIs
- `models/` = Dart objects for expense, budget, category, user, analytics
- `utils/` = shared UI/theme helpers

The frontend flow is usually:

`Screen -> Provider / ApiService -> Backend API -> JSON response -> Model -> Screen update`

### Backend side

The backend is inside `src/main/java/com/personalfinance/backend/`.

Main parts:

- `controllers/` = API endpoints
- `services/impl/` = business logic
- `repositories/` = database access
- `entities/` = database table mappings
- `dto/` = request/response data objects
- `security/` = JWT auth and Spring Security
- `config/` = startup or infra configuration

The backend flow is usually:

`Controller -> Service -> Repository -> Database`

---

## 3. Project Entry Points

### Flutter app startup

Main file: `lib/main.dart`

What happens:

1. Flutter starts the app
2. `MultiProvider` creates:
   - `ThemeProvider`
   - `AuthProvider`
3. `AuthWrapper` decides which screen to show
4. if the user already has a valid token, show dashboard
5. otherwise show login screen

### Spring Boot startup

Main file: `src/main/java/com/personalfinance/backend/PersonalFinanceBackendApplication.java`

What happens:

1. Spring Boot starts
2. it loads controllers, services, repositories, and security config
3. it connects to MySQL
4. it exposes REST APIs on port `8080`

---

## 4. Core Data Model

The most important database entities are:

### User

Represents the logged-in person.

Stores:

- username
- email
- password hash
- name
- currency

### Category

Represents a label like:

- Groceries
- Transportation
- Food & Dining
- Housing
- Subscriptions

Two kinds of categories exist:

- **default categories** shared by everyone
- **user categories** created by a specific user

### Expense

Represents money going out.

Stores:

- amount
- description
- category
- date
- user

### Budget

Represents planned spending for a category and date range.

Example:

- Groceries budget for March 2026 = `$580`

### Income

Represents money coming in.

Important note:

- the backend supports income
- demo data includes income
- the current mobile UI mainly focuses on expenses, budgets, dashboard, and analytics

---

## 5. Authentication Feature

### What the user sees

- Register screen
- Login screen
- Logout action in dashboard drawer

### Logical flow

The app needs to know who the user is before it can show personal financial data.

So the app:

1. registers or logs in the user
2. receives a JWT token from the backend
3. saves that token locally
4. uses that token in later API calls

### Technical flow

Frontend:

- `lib/screens/login_screen.dart`
- `lib/screens/register_screen.dart`
- `lib/providers/auth_provider.dart`
- `lib/services/api_service.dart`

Backend:

- `controllers/AuthController.java`
- `services/impl/UserServiceImpl.java`
- `security/SecurityConfig.java`
- `security/JwtAuthFilter.java`
- `security/JwtUtil.java`

How login works technically:

1. Flutter calls `ApiService.login()`
2. request goes to `POST /api/auth/login`
3. `AuthController` validates credentials
4. JWT is generated
5. Flutter stores the token in `SharedPreferences`
6. later requests add `Authorization: Bearer <token>`

How auto-login works:

1. `AuthProvider` runs `_checkAuthStatus()`
2. it reads `auth_token` from `SharedPreferences`
3. if token exists, it fetches `/api/users/profile`
4. if that succeeds, user stays logged in
5. if it fails, token is removed

Why this matters:

- the frontend does not trust only local state
- it verifies the saved token by asking the backend for the profile

---

## 6. User Profile Feature

### What the user sees

The app uses profile data mainly for:

- greeting the user on dashboard
- keeping account info attached to the session

### Logical flow

After login, the app needs user details like:

- username
- first name
- last name
- currency

### Technical flow

Frontend:

- `AuthProvider` stores `currentUser`
- `DashboardScreen` reads it through Provider

Backend:

- `UserController`
- `UserServiceImpl`
- `UserRepository`

Important detail:

- `UserController` gets the current user from Spring Security `Authentication`
- this works because `JwtAuthFilter` already validated the token and set authentication in the security context

---

## 7. Category Feature

### What the user sees

Categories are used when:

- adding an expense
- creating a budget
- reading analytics by category

Users now get:

- predefined categories
- the ability to create custom categories in the budget flow

### Logical flow

Categories solve one important problem:

raw expense data is useless without grouping.

Example:

- `$95` means very little by itself
- `$95` under `Groceries` is useful

### Technical flow

Frontend:

- `lib/screens/add_expense_screen.dart`
- `lib/screens/budgets_screen.dart`
- `lib/models/category.dart`
- `lib/services/api_service.dart`

Backend:

- `controllers/CategoryController.java`
- `repositories/CategoryRepository.java`
- `entities/Category.java`

Important implementation logic:

1. when Flutter requests `/api/categories`, backend returns categories for the logged-in user
2. backend also makes sure default categories exist
3. the app uses these categories in dropdowns
4. in the budget screen, the user can also create a custom category inline

Why this was added:

- without categories, users could not add meaningful expenses or budgets
- default categories make the app usable immediately
- custom categories make the app flexible

---

## 8. Add Expense Feature

### What the user sees

The user opens **Add Expense** and enters:

- amount
- category
- date
- optional description

### Logical flow

This feature records spending.

The system needs four main things:

1. who spent the money
2. how much was spent
3. when it was spent
4. what category it belongs to

### Technical flow

Frontend:

- `AddExpenseScreen` loads categories in `initState`
- user fills the form
- Flutter validates amount and selected category
- `ApiService.createExpense()` sends a POST request

Backend:

- `ExpenseController.createExpense()`
- `ExpenseServiceImpl.createExpense()`
- `ExpenseRepository.save()`

Validation rules inside service:

- amount must be positive
- category must exist
- category must belong to that user or be a default category
- blank description is rejected if provided as empty text

What gets saved:

- amount
- description
- category relation
- user relation
- date
- recurrence info if supplied

Why the service validates ownership:

- a user should not be able to submit another user’s category ID

---

## 9. Expense Listing And Filtering Feature

### What the user sees

The dashboard shows recent expenses.

The analytics screen also loads expense data for charts.

### Logical flow

Expense data is reused in multiple places:

- recent activity
- totals
- category breakdown
- time-based charts

### Technical flow

Backend endpoints:

- `GET /api/expenses`
- `GET /api/expenses/category/{categoryId}`
- `GET /api/expenses/date-range`

Repository logic supports:

- pagination
- filtering by category
- filtering by date range
- aggregations like total, min, max, median, average

This is why the analytics feature can exist without writing raw SQL inside the Flutter app.

---

## 10. Budget Feature

### What the user sees

The user can:

- open the Budgets screen
- create a budget for a category
- pick a month
- optionally create a custom category first

### Logical flow

Budgets answer this question:

“How much do I want to spend before I actually spend it?”

Example:

- Groceries budget for March = `$580`
- real grocery expenses later compare against that budget

### Technical flow

Frontend:

- `lib/screens/budgets_screen.dart`
- loads budgets and categories together
- budget dialog collects amount, category, and month
- custom category dialog can create a new category before saving the budget

Backend:

- `BudgetController`
- `BudgetServiceImpl`
- `BudgetRepository`

Important validation logic in `BudgetServiceImpl`:

- budget amount must be positive
- month must be valid
- year must be valid
- start date cannot be after end date
- duplicate budget for same category/month is blocked
- overlapping budget periods are blocked

Why this matters:

- without overlap checks, users could accidentally create conflicting budgets and analytics would become confusing

---

## 11. Dashboard Feature

### What the user sees

Dashboard shows:

- greeting
- monthly spend
- average per day
- monthly budget
- left to spend / over budget
- recent expenses
- quick actions

### Logical flow

This screen is the “summary page”.

It tries to answer:

- how am I doing this month?
- am I within budget?
- what did I spend recently?

### Technical flow

Frontend file:

- `lib/screens/dashboard_screen.dart`

When dashboard loads, Flutter requests:

1. `expense-summary` for current month
2. all budgets
3. the latest expenses

Then Flutter calculates:

- monthly budget total
- monthly spend
- remaining amount
- budget progress bar

Important note:

- some calculations are done by the backend
- some display calculations are done in Flutter

Example:

- backend returns expense summary numbers
- Flutter locally computes how much of the active budget overlaps the current month

This is a common pattern:

- backend does core data work
- frontend does presentation-focused calculations

---

## 12. Analytics Feature

### What the user sees

Analytics screen shows:

- current spending summary
- category breakdown
- budget vs expense charts
- trend charts
- insight cards
- period switching:
  - daily
  - weekly
  - monthly
  - yearly

### Logical flow

Analytics exists to convert stored transactions into useful patterns.

Instead of showing only raw expenses, it answers:

- how much was spent?
- which categories matter most?
- how does spending compare to budget?
- how is spending changing over time?

### Technical flow

Frontend file:

- `lib/screens/analytics_screen.dart`

Backend files:

- `controllers/AnalyticsController.java`
- `services/impl/AnalyticsServiceImpl.java`

How it works:

1. Flutter builds a date window based on selected period
2. Flutter requests:
   - expense summary
   - category breakdown
   - spending insights
   - expenses for chart range
   - budgets
3. Flutter transforms the raw expenses and budgets into comparison points
4. charts are drawn with `fl_chart`

Important detail:

The analytics screen does not ask the backend for every chart-ready bar directly.

Instead:

- backend sends reusable financial data
- frontend groups that data into daily/weekly/monthly/yearly buckets

This is why the analytics screen has helper classes like:

- `_TimeBucket`
- `_ComparisonPoint`
- `_DateRange`

### Backend analytics logic

`AnalyticsServiceImpl` calculates things like:

- total expenses
- average daily expense
- expense count
- min expense
- max expense
- median expense
- category breakdown percentages
- monthly trends
- simple spending insights

The service uses repository aggregation methods, then packages results into DTOs.

---

## 13. AI Insights Feature

### What the user sees

Right now, the mobile app mainly uses the regular analytics endpoints.

The backend also has a more advanced AI-style insights module ready behind separate endpoints.

### Logical flow

This module is for smarter analysis like:

- detecting recurring spending
- forecasting spending
- year-over-year comparison
- savings opportunities
- anomaly detection

### Technical flow

Backend files:

- `controllers/AiInsightsController.java`
- `services/impl/AiInsightsServiceImpl.java`
- `models/ai/`

Important note for beginners:

This is not the same thing as the simpler `AnalyticsController`.

You can think of it like this:

- `AnalyticsController` = current operational analytics used directly by the mobile UI
- `AiInsightsController` = advanced insight APIs that can support future UI features or experiments

---

## 14. Theme Feature

### What the user sees

The user can switch between:

- light mode
- dark mode

### Logical flow

Theme is a user preference, so it should persist between app launches.

### Technical flow

Frontend files:

- `lib/providers/theme_provider.dart`
- `lib/utils/theme.dart`

How it works:

1. `ThemeProvider` loads `dark_mode` from `SharedPreferences`
2. the app reads `themeProvider.isDarkMode`
3. `MaterialApp` switches `themeMode`
4. toggle action saves the new value locally

Important beginner lesson:

This feature is entirely frontend-side.

It does not need the backend because it is a local UI preference.

---

## 15. API Service Layer

### Why this layer exists

You do not want HTTP code spread across every screen.

That would make the project hard to maintain.

### Technical flow

Main file:

- `lib/services/api_service.dart`

Responsibilities:

- build request URLs
- choose the correct base URL
- attach auth token
- send HTTP requests
- parse JSON
- convert JSON into Dart models
- throw readable errors

Important implementation detail:

`ApiService.baseUrl` changes by platform.

For Android emulator:

- it uses `http://10.0.2.2:8080/api`

Why:

- inside the Android emulator, `localhost` means the emulator itself
- `10.0.2.2` is the special bridge to the host machine

This is one of the most important beginner details in Flutter + local backend development.

---

## 16. JWT Security Flow

### Logical flow

Protected APIs should only work for logged-in users.

### Technical flow

Security files:

- `security/SecurityConfig.java`
- `security/JwtAuthFilter.java`
- `security/JwtUtil.java`

Request lifecycle:

1. Flutter sends token in `Authorization` header
2. `JwtAuthFilter` reads the token
3. token is validated
4. username is extracted
5. Spring Security authentication context is set
6. controllers can safely read the current user

Why this is good:

- the backend stays stateless
- the mobile app does not need server-side sessions

---

## 17. Demo Data Feature

### What it is for

Demo data makes the app easier to present, test, and debug.

### Technical flow

Files:

- `src/main/java/com/personalfinance/backend/config/DemoDataSeeder.java`
- `seed_demo_data.cmd`

What it does:

- creates a dedicated demo account
- ensures categories exist
- seeds budgets, expenses, and income
- can also seed selected empty test users
- refreshes demo data without endlessly duplicating it

Why this is useful:

- the UI looks much better with real-looking data
- analytics and charts become meaningful
- demo and QA workflows become faster

---

## 18. End-To-End Example: Add Expense

This is the easiest way to understand the full system.

### Step 1: User action

The user opens **Add Expense** and presses save.

### Step 2: Frontend validation

Flutter checks:

- amount is valid
- category is selected

### Step 3: API call

`ApiService.createExpense()` sends JSON to:

- `POST /api/expenses`

### Step 4: Security

Backend reads the JWT token from the request header.

### Step 5: Controller

`ExpenseController` receives the request and normalizes default values.

### Step 6: Service

`ExpenseServiceImpl`:

- checks the user
- checks category ownership
- checks amount
- converts DTO to entity
- saves the expense

### Step 7: Repository

`ExpenseRepository` writes the row into MySQL.

### Step 8: Response

Saved expense is converted back to DTO and returned as JSON.

### Step 9: Frontend result

Flutter shows success and returns to previous screen.

---

## 19. Where To Edit When You Want To Change Something

### Change app startup or routes

Edit:

- `lib/main.dart`

### Change login or registration behavior

Edit:

- `lib/providers/auth_provider.dart`
- `lib/services/api_service.dart`
- `src/main/java/com/personalfinance/backend/controllers/AuthController.java`
- `src/main/java/com/personalfinance/backend/services/impl/UserServiceImpl.java`

### Change expense form or save logic

Edit:

- `lib/screens/add_expense_screen.dart`
- `lib/services/api_service.dart`
- `src/main/java/com/personalfinance/backend/controllers/ExpenseController.java`
- `src/main/java/com/personalfinance/backend/services/impl/ExpenseServiceImpl.java`

### Change categories

Edit:

- `lib/screens/budgets_screen.dart`
- `src/main/java/com/personalfinance/backend/controllers/CategoryController.java`
- `src/main/java/com/personalfinance/backend/repositories/CategoryRepository.java`

### Change budget rules

Edit:

- `lib/screens/budgets_screen.dart`
- `src/main/java/com/personalfinance/backend/services/impl/BudgetServiceImpl.java`

### Change analytics calculations

Edit:

- `lib/screens/analytics_screen.dart`
- `src/main/java/com/personalfinance/backend/services/impl/AnalyticsServiceImpl.java`

### Change colors, fonts, or theme

Edit:

- `lib/utils/theme.dart`
- `lib/providers/theme_provider.dart`

### Change demo seed data

Edit:

- `src/main/java/com/personalfinance/backend/config/DemoDataSeeder.java`

---

## 20. Important Beginner Lessons From This Project

### Lesson 1

Do not put all logic inside the UI.

The UI should collect input and show output.

### Lesson 2

Do validation in the backend too.

Frontend validation improves UX.
Backend validation protects data integrity.

### Lesson 3

Separate responsibilities.

This project uses clear layers:

- UI
- state
- API client
- controller
- service
- repository
- database

### Lesson 4

Authentication is not just “store a token”.

A real app must also:

- validate it
- attach it to future requests
- handle expired or invalid tokens

### Lesson 5

Analytics often needs both backend and frontend work.

Backend gives raw financial aggregates.
Frontend reshapes them into visual charts.

---

## 21. Short Summary

If you remember only one mental model, remember this:

1. Flutter screen captures user action
2. `ApiService` sends request
3. Spring controller receives request
4. service validates and applies business logic
5. repository talks to database
6. data comes back as DTO/JSON
7. Flutter redraws the UI

That is the core loop of this project.

