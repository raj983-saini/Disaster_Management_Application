# User Service Microservice

A Spring Boot microservice application for user authentication, management, and NGO verification with OAuth2 integration.

## 🏗️ Architecture

This project follows a microservices architecture with:

- **user-service**: Main application handling authentication and user management
- **shared-lib**: Common library with utilities, DTOs, and base entities

## 🚀 Features

### Authentication & Authorization
- **OAuth2 Integration**: Google and GitHub login
- **JWT Token Management**: Secure token-based authentication
- **Multi-channel Authentication**: Email and SMS verification
- **Role-based Access Control**: User roles and permissions

### User Management
- User registration and profile management
- Email verification system
- Password management
- User deletion and blacklisting
- Profile picture support

### NGO Verification
- NGO registration and verification process
- NGO-specific user roles
- Verification status tracking

### Security Features
- CORS configuration for cross-origin requests
- Spring Security integration
- Token-based authentication
- Secure password handling

## 🛠️ Technology Stack

### Backend
- **Java 21**
- **Spring Boot 3.5.3**
- **Spring Security 6.x**
- **Spring Data JPA**
- **Spring OAuth2 Client**
- **JWT (JSON Web Tokens)**

### Database
- **MySQL** (Production)
- **H2** (Development/Testing)

### Build Tool
- **Maven 3.x**

### Additional Libraries
- **Lombok**: Reduce boilerplate code
- **Jackson**: JSON processing
- **JavaMail**: Email functionality
- **libphonenumber**: Phone number validation

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.6+
- MySQL 8.0+ (for production)
- Gmail account (for email service)

## ⚙️ Configuration

### Environment Variables
Create a `.env` file or set the following environment variables:

```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=3306
DB_NAME=userservice
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password

# OAuth2 Configuration
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret

# JWT Configuration
JWT_SECRET=your_jwt_secret_key

# Email Configuration
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password
```

### Application Properties
Update `user-service/src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=5000
spring.application.name=UserService

# Database Configuration
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:userservice}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# OAuth2 Configuration
google.client.id=${GOOGLE_CLIENT_ID}
google.client.secret=${GOOGLE_CLIENT_SECRET}
google.login.redirect_uri=http://localhost:5173/login/oauth2/code/google

spring.security.oauth2.client.registration.github.client-id=${GITHUB_CLIENT_ID}
spring.security.oauth2.client.registration.github.client-secret=${GITHUB_CLIENT_SECRET}
spring.security.oauth2.client.registration.github.redirect-uri=http://localhost:5000/login/oauth2/code/github

# JWT Configuration
jwt.secret=${JWT_SECRET}

# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

## 🚀 Getting Started

### 1. Clone the Repository
```bash
git clone <repository-url>
cd auth-service-project
```

### 2. Build Shared Library
```bash
cd shared-lib
mvn clean install
```

### 3. Build and Run User Service
```bash
cd ../auth-service
mvn clean install
mvn spring-boot:run
```

### 4. Access the Application
- **Base URL**: `http://localhost:5000`
- **Health Check**: `http://localhost:5000/actuator/health` (if actuator is enabled)

## 📚 API Documentation

### Authentication Endpoints

#### Google OAuth2
```http
GET /api/auth/google-url
POST /api/auth/google/callback
```

#### User Authentication
```http
POST /api/auth/create          # Create user intent
POST /api/auth/verify/otp      # Verify OTP
GET /api/auth/profile          # Get user profile
POST /api/auth/update          # Update user profile
```

### NGO Endpoints
```http
POST /api/ngo/save             # Save NGO details
```

### Request/Response Examples

#### Create User Intent
```json
POST /api/auth/create
{
  "email": "auth@example.com",
  "mobile": "+1234567890",
  "channel": "EMAIL"
}
```

#### Verify OTP
```json
POST /api/auth/verify/otp
{
  "code": "123456",
  "internalToken": "token_here"
}
```

## 🗄️ Database Schema

### Key Entities

#### Users Table
- `id`: Primary key
- `email`: User email
- `mobile`: Phone number
- `name`: Full name
- `password`: Encrypted password
- `role`: User role ID
- `is_ngo`: NGO flag
- `is_deleted`: Soft delete flag
- `is_blacklisted`: Blacklist flag
- `profile_url`: Profile picture URL
- `created_at`, `updated_at`: Audit fields

#### User Auth Table
- `user_id`: Foreign key to users
- `code`: OTP/verification code
- `internal_token`: Session token
- `channel`: Verification channel (EMAIL/SMS)
- `status`: Verification status
- `expired_at`: Token expiration

## 🔧 Development

### Project Structure
```
├── shared-lib/                 # Common library
│   ├── src/main/java/
│   │   └── com/example/shared_lib/
│   │       ├── constants/      # Error constants
│   │       ├── dtos/          # Data Transfer Objects
│   │       ├── exceptions/    # Custom exceptions
│   │       └── utils/         # Utility classes
│   └── pom.xml
├── user-service/              # Main application
│   ├── src/main/java/
│   │   └── com/example/userservice/
│   │       ├── config/        # Configuration classes
│   │       ├── controller/    # REST controllers
│   │       ├── daos/         # Data Access Objects
│   │       ├── dtos/         # Request/Response DTOs
│   │       ├── entity/       # JPA entities
│   │       ├── enums/        # Enumerations
│   │       ├── handle/       # Business handlers
│   │       ├── manager/      # Business managers
│   │       ├── process/      # Authentication processors
│   │       ├── service/      # Business services
│   │       └── utils/        # Utility classes
│   └── pom.xml
└── README.md
```

### Code Style Guidelines
- Use **Lombok** annotations to reduce boilerplate
- Follow **Spring Boot** best practices
- Implement proper **error handling**
- Use **meaningful variable names**
- Add **comprehensive logging**

## 🧪 Testing

### Run Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run with coverage
mvn test jacoco:report
```

### Test Structure
- **Unit Tests**: Service layer testing
- **Integration Tests**: Controller and repository testing
- **Security Tests**: Authentication and authorization testing

## 🚀 Deployment

### Production Checklist
- [ ] Set up environment variables
- [ ] Configure production database
- [ ] Enable HTTPS
- [ ] Set up monitoring and logging
- [ ] Configure proper CORS origins
- [ ] Set up backup strategies

### Docker Deployment
```dockerfile
# Dockerfile example
FROM openjdk:21-jre-slim
COPY target/user-service-*.jar app.jar
EXPOSE 5000
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🔒 Security Considerations

### Current Security Features
- JWT token authentication
- OAuth2 integration
- CORS configuration
- Input validation
- Password encryption

### Security Best Practices
- Never commit secrets to version control
- Use environment variables for sensitive data
- Implement rate limiting
- Add request validation
- Enable HTTPS in production
- Regular security audits

## 🐛 Known Issues

1. **CORS Configuration**: Dual CORS setup may cause conflicts
2. **Deprecated Methods**: Some Spring Security methods are deprecated
3. **Missing Validation**: API endpoints need input validation
4. **Error Handling**: Inconsistent error response format

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## 🔄 Version History

- **v0.0.1-SNAPSHOT**: Initial development version
  - Basic authentication system
  - OAuth2 integration
  - User management features
  - NGO verification system

---

**Note**: This is a development version. Please ensure proper security configurations before deploying to production.