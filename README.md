# Personal Finance Backend

A comprehensive, production-ready Spring Boot backend for a personal finance management application with AI-powered insights, robust security, and high performance.

## 🚀 Features

### Core Functionality
- **User Management**: Secure registration, authentication, and profile management
- **Expense Tracking**: Full CRUD operations for expenses with categorization
- **Budget Management**: Create, track, and manage monthly budgets
- **Analytics & Reporting**: Comprehensive spending analytics and visualizations
- **AI-Powered Insights**: Advanced AI-driven financial insights and recommendations

### Security & Performance
- **JWT Authentication**: Secure token-based authentication
- **Input Validation**: Comprehensive input sanitization and validation
- **SQL Injection Prevention**: Built-in protection against SQL injection attacks
- **Rate Limiting**: API rate limiting to prevent abuse
- **Performance Monitoring**: Real-time performance metrics and monitoring
- **Caching**: Intelligent caching for improved response times
- **Pagination**: Efficient pagination for large datasets

### AI Insights
- **Spending Analysis**: Categorize and analyze spending patterns
- **Trend Detection**: Identify spending trends over time
- **Recurring Expenses**: Automatic detection of recurring expenses
- **Savings Rate**: Calculate and track savings rate
- **Year-over-Year Comparison**: Compare financial data across years
- **Budget Optimization**: AI-driven budget recommendations

## 🛠️ Tech Stack

### Backend
- **Java 17+** - Modern Java with latest features
- **Spring Boot 3.x** - Enterprise-grade application framework
- **Spring Security** - Comprehensive security framework
- **Spring Data JPA** - Data access and ORM
- **MySQL** - Relational database
- **JWT** - JSON Web Token authentication
- **Hibernate** - ORM framework

### Frontend (Flutter)
- **Flutter 3.x** - Cross-platform mobile development
- **Dart** - Modern programming language
- **Provider** - State management
- **HTTP** - API communication
- **Charts Flutter** - Data visualization

### AI Integration
- **Modular AI Service** - Pluggable AI provider architecture
- **OpenAI Compatible** - Support for OpenAI and compatible APIs
- **Custom AI Models** - Extensible for custom AI implementations

## 📁 Project Structure

```
src/main/java/com/personalfinance/backend/
├── config/              # Configuration classes
│   ├── PaginationConfig.java
│   └── PerformanceConfig.java
├── controllers/         # REST API controllers
│   ├── AiInsightsController.java
│   ├── AnalyticsController.java
│   ├── AuthController.java
│   ├── BudgetController.java
│   ├── CategoryController.java
│   ├── ExpenseController.java
│   ├── TestController.java
│   └── UserController.java
├── dto/                 # Data Transfer Objects
│   ├── AnalyticsDto.java
│   ├── AuthRequest.java
│   ├── AuthResponse.java
│   ├── BudgetDto.java
│   ├── CategoryDto.java
│   ├── ExpenseDto.java
│   ├── RegisterRequest.java
│   ├── UserDto.java
│   └── validations/     # Custom validation annotations
├── entities/            # JPA entities
│   ├── Budget.java
│   ├── Category.java
│   ├── Expense.java
│   ├── Income.java
│   └── User.java
├── exceptions/          # Custom exceptions
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── ValidationException.java
├── models/ai/           # AI models and responses
│   ├── CategoryBreakdown.java
│   ├── CategoryTrendAnalysis.java
│   ├── RecurringExpenseAnalysis.java
│   ├── SavingsRate.java
│   ├── SpendingInsights.java
│   └── YearOverYearComparison.java
├── repositories/        # JPA repositories
│   ├── BudgetRepository.java
│   ├── CategoryRepository.java
│   ├── ExpenseRepository.java
│   ├── IncomeRepository.java
│   └── UserRepository.java
├── security/            # Security configuration
│   ├── JwtAuthEntryPoint.java
│   ├── JwtAuthFilter.java
│   ├── JwtUtil.java
│   ├── SecurityConfig.java
│   ├── SecurityUtils.java
│   ├── UserDetailsImpl.java
│   ├── UserDetailsServiceImpl.java
│   └── InputSanitizer.java
├── services/            # Business logic services
│   ├── AiInsightsService.java
│   ├── AnalyticsService.java
│   ├── BudgetService.java
│   ├── ExpenseService.java
│   ├── UserService.java
│   └── impl/            # Service implementations
├── util/                # Utility classes
│   └── PerformanceMonitor.java
└── PersonalFinanceBackendApplication.java

src/main/resources/
├── application.properties  # Application configuration
├── schema.sql             # Database schema
└── data.sql              # Sample data

lib/                      # Flutter frontend
├── main.dart
├── models/               # Data models
├── providers/            # State management
├── screens/              # UI screens
├── services/             # API services
└── utils/                # Utility classes
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- MySQL 8.0+
- Maven 3.6+
- Flutter 3.x (for frontend)

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd personal-finance-backend
```

2. **Database Setup**
```sql
-- Create database
CREATE DATABASE personal_finance;

-- Run schema.sql to create tables
mysql -u username -p personal_finance < src/main/resources/schema.sql
```

3. **Configure Application**
Edit `src/main/resources/application.properties`:
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/personal_finance
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT
jwt.secret=your_jwt_secret_key
jwt.expiration=86400000

# AI Configuration
ai.provider=openai
ai.api.key=your_openai_api_key
ai.api.endpoint=https://api.openai.com/v1/chat/completions
```

4. **Build and Run**
```bash
# Build the application
mvn clean install

# Run the application
mvn spring-boot:run
```

5. **Frontend Setup**
```bash
cd lib
flutter pub get
flutter run
```

## 🔧 API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Token refresh

### Users
- `GET /api/users/profile` - Get user profile
- `PUT /api/users/profile` - Update user profile
- `DELETE /api/users/profile` - Delete user account

### Expenses
- `GET /api/expenses` - Get expenses with pagination
- `POST /api/expenses` - Create new expense
- `GET /api/expenses/{id}` - Get expense by ID
- `PUT /api/expenses/{id}` - Update expense
- `DELETE /api/expenses/{id}` - Delete expense
- `GET /api/expenses/export` - Export expenses

### Categories
- `GET /api/categories` - Get all categories
- `POST /api/categories` - Create new category
- `PUT /api/categories/{id}` - Update category
- `DELETE /api/categories/{id}` - Delete category

### Budgets
- `GET /api/budgets` - Get budgets with pagination
- `POST /api/budgets` - Create new budget
- `GET /api/budgets/{id}` - Get budget by ID
- `PUT /api/budgets/{id}` - Update budget
- `DELETE /api/budgets/{id}` - Delete budget

### Analytics
- `GET /api/analytics/summary` - Get spending summary
- `GET /api/analytics/categories` - Get category breakdown
- `GET /api/analytics/trends` - Get spending trends
- `GET /api/analytics/comparison` - Get year-over-year comparison

### AI Insights
- `GET /api/ai/insights` - Get AI-powered insights
- `GET /api/ai/spending-analysis` - Get spending analysis
- `GET /api/ai/budget-recommendations` - Get budget recommendations
- `GET /api/ai/savings-tips` - Get savings tips

## 🔒 Security Features

### Authentication & Authorization
- JWT-based authentication with secure token generation
- Password hashing with BCrypt
- Role-based access control (extensible for admin roles)
- Secure session management

### Input Validation & Sanitization
- Comprehensive input validation using custom annotations
- SQL injection prevention with parameterized queries
- XSS protection with input sanitization
- File path traversal prevention
- Email and username validation

### Rate Limiting & Monitoring
- API rate limiting to prevent abuse
- Performance monitoring and metrics collection
- Slow query detection and logging
- Security event logging

## 📊 Performance Optimization

### Caching Strategy
- Multi-level caching for frequently accessed data
- Cache invalidation strategies
- Configurable cache timeouts

### Database Optimization
- Efficient query design with proper indexing
- Pagination for large datasets
- Connection pooling optimization
- Query timeout configuration

### Monitoring & Metrics
- Real-time performance monitoring
- Slow operation detection
- Memory usage tracking
- Database query performance analysis

## 🤖 AI Integration

### Modular Architecture
The AI service is designed with a modular architecture that supports multiple AI providers:

```java
// Example: Switching AI providers
@Configuration
public class AiConfig {
    
    @Bean
    @Profile("openai")
    public AiInsightsService openAiService() {
        return new OpenAiInsightsService();
    }
    
    @Bean
    @Profile("anthropic")
    public AiInsightsService anthropicService() {
        return new AnthropicInsightsService();
    }
}
```

### Supported AI Providers
- **OpenAI**: GPT-3.5, GPT-4 models
- **Anthropic**: Claude models
- **Google**: Gemini models
- **Custom**: Extensible for custom AI implementations

### AI Insights Examples

#### Spending Analysis
```json
{
  "totalSpent": 2500.00,
  "categoryBreakdown": [
    {
      "category": "Food",
      "amount": 800.00,
      "percentage": 32.0
    }
  ],
  "recommendations": [
    "Consider reducing dining out expenses by 20%"
  ]
}
```

#### Budget Optimization
```json
{
  "currentBudget": 3000.00,
  "recommendedBudget": 2800.00,
  "optimizationTips": [
    "Reduce entertainment budget by 15%",
    "Increase savings allocation by 10%"
  ]
}
```

## 🧪 Testing

### Unit Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run tests with coverage
mvn test jacoco:report
```

### Integration Tests
```bash
# Run integration tests
mvn verify

# Run with specific profile
mvn verify -P integration-test
```

### Test Coverage
- **UserService**: User registration, authentication, profile management
- **ExpenseService**: Expense CRUD operations, validation, export
- **BudgetService**: Budget management, validation, alerts
- **AnalyticsService**: Analytics calculations, data aggregation
- **AiInsightsService**: AI integration, response parsing

## 🚀 Deployment

### Docker
```bash
# Build Docker image
docker build -t personal-finance-backend .

# Run container
docker run -p 8080:8080 personal-finance-backend
```

### Kubernetes
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: personal-finance-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: personal-finance-backend
  template:
    metadata:
      labels:
        app: personal-finance-backend
    spec:
      containers:
      - name: backend
        image: personal-finance-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: DB_HOST
          value: "mysql-service"
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: jwt-secret
```

### Environment Variables
```bash
# Database
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/personal_finance
SPRING_DATASOURCE_USERNAME=username
SPRING_DATASOURCE_PASSWORD=password

# JWT
JWT_SECRET=your_jwt_secret
JWT_EXPIRATION=86400000

# AI Configuration
AI_PROVIDER=openai
AI_API_KEY=your_openai_key
AI_API_ENDPOINT=https://api.openai.com/v1/chat/completions

# Performance
CACHE_ENABLED=true
RATE_LIMIT_ENABLED=true
PERFORMANCE_MONITORING_ENABLED=true
```

## 📈 Monitoring & Logging

### Application Metrics
- Request/response times
- Database query performance
- Cache hit/miss ratios
- Error rates and types

### Log Levels
```properties
# Application logs
logging.level.com.personalfinance=INFO
logging.level.com.personalfinance.security=DEBUG
logging.level.com.personalfinance.ai=INFO

# Database logs
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

### Health Checks
```bash
# Application health
GET /actuator/health

# Database health
GET /actuator/health/db

# Metrics
GET /actuator/metrics
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Spring Boot Community
- OpenAI for AI capabilities
- Flutter Team for excellent mobile framework
- MySQL Team for reliable database

## 📞 Support

For support, email support@personalfinance.com or join our Slack channel.

---

**Made with ❤️ for personal finance management**