# Security Configuration Guide

This document provides comprehensive security configuration for the Personal Finance Backend application.

## 🔒 Security Overview

The application implements a multi-layered security approach with the following components:

### 1. Authentication & Authorization
- **JWT-based Authentication**: Secure token-based authentication system
- **Password Security**: BCrypt hashing with salt
- **Session Management**: Stateless JWT tokens with configurable expiration
- **Role-based Access Control**: Extensible for admin/user roles

### 2. Input Validation & Sanitization
- **Custom Validation Annotations**: Comprehensive input validation
- **SQL Injection Prevention**: Parameterized queries and input sanitization
- **XSS Protection**: HTML escaping and input sanitization
- **Path Traversal Prevention**: File path validation

### 3. API Security
- **Rate Limiting**: Protection against API abuse
- **CORS Configuration**: Controlled cross-origin requests
- **CSRF Protection**: Disabled for stateless JWT authentication
- **HTTPS Enforcement**: Production-ready SSL/TLS configuration

### 4. Performance & Monitoring
- **Rate Limiting**: API request throttling
- **Performance Monitoring**: Real-time metrics collection
- **Security Event Logging**: Comprehensive audit trails

## 📋 Security Configuration

### Application Properties

Create or update `src/main/resources/application.properties` with the following security configurations:

```properties
# JWT Configuration
jwt.secret=your-super-secret-jwt-key-change-this-in-production
jwt.expiration=86400000
jwt.refresh-expiration=604800000

# Security Settings
security.password.min-length=8
security.password.require-uppercase=true
security.password.require-lowercase=true
security.password.require-numbers=true
security.password.require-special=true

# Rate Limiting
security.rate-limit.enabled=true
security.rate-limit.requests-per-minute=60
security.rate-limit.window-seconds=60

# CORS Configuration
security.cors.allowed-origins=https://your-frontend-domain.com,https://your-mobile-app.com
security.cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS
security.cors.allowed-headers=Authorization,Content-Type,X-Requested-With,Accept,Origin
security.cors.allow-credentials=true

# Performance Monitoring
security.monitoring.enabled=true
security.monitoring.slow-query-threshold=1000
security.monitoring.slow-operation-threshold=500

# Database Security
spring.datasource.hikari.connectionTimeout=30000
spring.datasource.hikari.idleTimeout=600000
spring.datasource.hikari.maxLifetime=1800000
spring.datasource.hikari.maximumPoolSize=20
spring.datasource.hikari.minimumIdle=5

# Logging Security
logging.level.com.personalfinance.security=DEBUG
logging.level.com.personalfinance.security.InputSanitizer=INFO
logging.level.com.personalfinance.security.SecurityUtils=INFO
```

### Production Security Configuration

For production environments, add these additional configurations:

```properties
# Production JWT Security
jwt.secret=${JWT_SECRET:your-production-jwt-secret-from-env}
jwt.expiration=3600000
jwt.refresh-expiration=86400000

# HTTPS Enforcement
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${KEYSTORE_PASSWORD}
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat

# Security Headers
security.headers.enabled=true
security.headers.xss-protection=1; mode=block
security.headers.strict-transport-security=max-age=31536000; includeSubDomains
security.headers.x-frame-options=DENY
security.headers.x-content-type-options=nosniff

# Database Security
spring.datasource.url=jdbc:mysql://localhost:3306/personal_finance?useSSL=true&requireSSL=true
spring.datasource.hikari.data-source-properties.sslMode=REQUIRED

# Audit Logging
logging.level.org.springframework.security=INFO
logging.level.com.personalfinance.audit=AUDIT
```

## 🔐 JWT Configuration

### JWT Secret Key Generation

Generate a secure JWT secret key:

```bash
# Generate a 256-bit (32 bytes) base64 encoded secret
openssl rand -base64 32
```

### JWT Token Structure

The application uses the following JWT structure:

```json
{
  "sub": "user@example.com",
  "iat": 1640995200,
  "exp": 1640998800,
  "roles": ["USER"],
  "userId": 123
}
```

### JWT Claims

- **sub**: Subject (user email)
- **iat**: Issued at timestamp
- **exp**: Expiration timestamp
- **roles**: User roles array
- **userId**: Internal user ID

## 🛡️ Input Validation Configuration

### Custom Validation Annotations

The application provides custom validation annotations:

```java
// Email validation
@ValidEmail(message = "Invalid email format")

// Password validation
@ValidPassword(message = "Password must be at least 8 characters with uppercase, lowercase, number, and special character")

// Amount validation
@ValidAmount(min = 0.01, max = 999999.99, message = "Amount must be between 0.01 and 999999.99")

// Description validation
@ValidDescription(message = "Description must not be empty and contain valid content")

// Category name validation
@ValidCategoryName(message = "Category name must be valid and contain at least one letter")
```

### Input Sanitization Rules

The `InputSanitizer` class applies the following rules:

1. **SQL Injection Prevention**:
   - Blocks SQL keywords (UNION, SELECT, INSERT, etc.)
   - Escapes dangerous characters
   - Validates input patterns

2. **XSS Prevention**:
   - Escapes HTML characters (`<`, `>`, `&`, `"`, `'`)
   - Blocks script tags
   - Sanitizes user input

3. **Path Traversal Prevention**:
   - Blocks directory traversal patterns (`../`)
   - Validates file paths
   - Removes dangerous characters

## 🚫 Rate Limiting Configuration

### Rate Limiting Implementation

The application implements rate limiting at the IP address level:

```java
// Rate limiting configuration
private static final int MAX_REQUESTS_PER_MINUTE = 60;
private static final long RATE_LIMIT_WINDOW_MS = 60000; // 1 minute
```

### Rate Limiting Endpoints

Rate limiting is applied to the following endpoints:

- **Authentication endpoints**: `/api/auth/**`
- **Registration endpoints**: High rate limit for registration attempts
- **Password reset**: Limited attempts per IP
- **General API endpoints**: Standard rate limiting

### Custom Rate Limiting

For specific endpoints, you can implement custom rate limiting:

```java
@GetMapping("/api/expenses")
@RateLimited(maxRequests = 100, timeWindow = 60)
public ResponseEntity<Page<ExpenseDto>> getExpenses(
    @PageableDefault(size = 50) Pageable pageable) {
    // Endpoint implementation
}
```

## 🔒 CORS Configuration

### CORS Security Settings

The application configures CORS with the following security measures:

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    
    // Allow specific origins (replace with your frontend URL in production)
    configuration.setAllowedOriginPatterns(Arrays.asList("*"));
    
    // Allow specific methods
    configuration.setAllowedMethods(Arrays.asList(
        "GET", "POST", "PUT", "DELETE", "OPTIONS"
    ));
    
    // Allow specific headers
    configuration.setAllowedHeaders(Arrays.asList(
        "Authorization",
        "Content-Type",
        "X-Requested-With",
        "Accept",
        "Origin"
    ));
    
    // Allow credentials
    configuration.setAllowCredentials(true);
    
    // Set exposed headers
    configuration.setExposedHeaders(Arrays.asList("Authorization"));
    
    // Set max age (1 day)
    configuration.setMaxAge(86400L);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

### Production CORS Configuration

For production, restrict CORS to specific domains:

```java
// Production CORS configuration
configuration.setAllowedOriginPatterns(
    Arrays.asList("https://your-frontend.com", "https://your-mobile-app.com")
);
```

## 📊 Security Monitoring

### Performance Monitoring

The application includes comprehensive performance monitoring:

```java
// Performance monitoring configuration
@Scheduled(fixedRate = 3600000) // 1 hour
public void cleanupOldMetrics() {
    // Cleanup old performance metrics
}

// Slow query detection
if (executionTime > SLOW_QUERY_THRESHOLD_MS) {
    recordSlowQuery(queryName, executionTime, queryDetails);
}
```

### Security Event Logging

Security events are logged with the following information:

- **Authentication attempts**: Success/failure, timestamp, IP address
- **Authorization failures**: Endpoint, user, reason
- **Input validation failures**: Field, value, validation rule
- **Rate limiting events**: IP address, endpoint, request count

### Audit Trail Configuration

Enable audit logging in `application.properties`:

```properties
# Audit logging configuration
logging.level.com.personalfinance.audit=AUDIT
logging.pattern.audit=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
logging.file.name=logs/audit.log
```

## 🔧 Security Best Practices

### 1. Environment Variables

Store sensitive configuration in environment variables:

```bash
# Set environment variables
export JWT_SECRET="your-production-jwt-secret"
export DB_PASSWORD="your-database-password"
export AI_API_KEY="your-ai-provider-api-key"
```

### 2. Database Security

Implement database security measures:

```sql
-- Create dedicated database user with minimal privileges
CREATE USER 'finance_app'@'localhost' IDENTIFIED BY 'secure_password';

-- Grant minimal required privileges
GRANT SELECT, INSERT, UPDATE, DELETE ON personal_finance.* TO 'finance_app'@'localhost';

-- Revoke unnecessary privileges
REVOKE CREATE, DROP, ALTER, INDEX ON personal_finance.* FROM 'finance_app'@'localhost';
```

### 3. SSL/TLS Configuration

Enable SSL/TLS for production:

```properties
# SSL/TLS configuration
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${KEYSTORE_PASSWORD}
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat

# Force HTTPS
security.require-ssl=true
```

### 4. Security Headers

Add security headers in production:

```java
@Configuration
public class SecurityHeadersConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .headers(headers -> headers
                .xssProtection(xss -> xss.headerValue("1; mode=block"))
                .contentTypeOptions(contentType -> contentType)
                .strictTransportSecurity(sts -> sts
                    .maxAgeInSeconds(31536000)
                    .includeSubdomains(true))
                .frameOptions(frame -> frame.deny())
            );
        
        return http.build();
    }
}
```

## 🚨 Security Incident Response

### 1. Security Monitoring

Monitor for security incidents:

- **Failed authentication attempts**: Multiple failed logins from same IP
- **Suspicious input patterns**: SQL injection or XSS attempts
- **Rate limiting violations**: Excessive API requests
- **Performance anomalies**: Unusual slow queries or operations

### 2. Incident Response Plan

1. **Detection**: Monitor logs and security events
2. **Assessment**: Evaluate severity and impact
3. **Containment**: Block malicious IPs or disable compromised accounts
4. **Investigation**: Analyze logs and determine root cause
5. **Recovery**: Implement fixes and restore normal operations
6. **Post-incident**: Document lessons learned and improve security

### 3. Emergency Procedures

For security emergencies:

1. **Change JWT secret**: Immediately rotate JWT signing keys
2. **Block IPs**: Temporarily block suspicious IP addresses
3. **Disable accounts**: Temporarily disable compromised user accounts
4. **Database backup**: Ensure recent backups are available
5. **Notify stakeholders**: Inform relevant teams of security incidents

## 📋 Security Checklist

### Development Environment
- [ ] JWT secret is not hardcoded
- [ ] Database credentials are not in source code
- [ ] Input validation is implemented for all endpoints
- [ ] CORS is properly configured
- [ ] Rate limiting is enabled

### Testing Environment
- [ ] Security tests are passing
- [ ] Penetration testing has been performed
- [ ] Input validation tests cover edge cases
- [ ] Authentication and authorization tests pass
- [ ] Performance tests include security scenarios

### Production Environment
- [ ] SSL/TLS is enabled and configured
- [ ] Security headers are implemented
- [ ] Audit logging is enabled
- [ ] Monitoring and alerting is configured
- [ ] Incident response plan is documented
- [ ] Regular security assessments are scheduled

## 🔗 Additional Resources

- [OWASP Top 10 Security Risks](https://owasp.org/Top10/)
- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [JWT Security Best Practices](https://auth0.com/docs/secure/tokens/json-web-tokens)
- [MySQL Security Guidelines](https://dev.mysql.com/doc/refman/8.0/en/security.html)

---

**Note**: This security configuration guide should be reviewed and updated regularly to address new security threats and best practices.