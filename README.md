# Blog Management API

A RESTful API for managing blog articles and comments built with Spring Boot, following clean architecture principles and SOLID design patterns.

## 🚀 Features

- **Article Management**: Create, read, update, and delete blog articles
- **Comment System**: Add and manage comments on articles
- **Search Functionality**: Search articles by keywords in title or content
- **Comprehensive Documentation**: OpenAPI/Swagger documentation
- **Robust Testing**: Unit and integration tests with high coverage
- **Clean Architecture**: Following SOLID principles with proper separation of concerns

## 🛠 Technology Stack

- **Java 21**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **PostgreSQL** (Production)
- **H2** (Testing)
- **Lombok**
- **OpenAPI/Swagger**
- **JUnit 5**
- **Mockito**
- **TestContainers**

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.6+
- PostgreSQL 12+ (for production)
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## 🔧 Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd BlogManagement
```

### 2. Database Setup
Create a PostgreSQL database:
```sql
CREATE DATABASE blog_management_db;
```

### 3. Configure Database Connection
Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/blog_management_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 4. Build and Run
```bash
# Build the project
mvn clean compile

# Run tests
mvn test

# Start the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📚 API Documentation

### Swagger UI
Access the interactive API documentation at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

### API Endpoints

#### Articles
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/articles` | Create a new article |
| GET | `/api/articles` | Get all articles |
| GET | `/api/articles/{id}` | Get article by ID |
| PUT | `/api/articles/{id}` | Update an article |
| DELETE | `/api/articles/{id}` | Delete an article |
| GET | `/api/articles/search?keyword={keyword}` | Search articles |

#### Comments
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/articles/{articleId}/comments` | Add comment to article |
| GET | `/api/articles/{articleId}/comments` | Get comments for article |
| GET | `/api/comments/{commentId}` | Get comment by ID |
| DELETE | `/api/comments/{commentId}` | Delete a comment |

## 🧪 Testing the API

### Using Swagger UI
1. Navigate to http://localhost:8080/swagger-ui.html
2. Explore and test endpoints interactively

### Using cURL

#### Create an Article
```bash
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Introduction to Spring Boot",
    "content": "Spring Boot is a powerful framework that simplifies Java development..."
  }'
```

#### Get All Articles
```bash
curl -X GET http://localhost:8080/api/articles
```

#### Add a Comment
```bash
curl -X POST http://localhost:8080/api/articles/1/comments \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Great article! Very informative.",
    "authorName": "John Doe"
  }'
```

#### Search Articles
```bash
curl -X GET "http://localhost:8080/api/articles/search?keyword=Spring"
```

## 📊 Data Models

### Article
```json
{
  "id": 1,
  "title": "Article Title",
  "content": "Article content...",
  "publicationDate": "2023-10-03T10:30:00",
  "updatedAt": "2023-10-03T11:00:00",
  "commentCount": 5,
  "comments": [...]
}
```

### Comment
```json
{
  "id": 1,
  "content": "Comment content...",
  "authorName": "John Doe",
  "createdAt": "2023-10-03T10:45:00",
  "articleId": 1
}
```

## 🧪 Running Tests

### Unit Tests
```bash
mvn test -Dtest="*Test"
```

### Integration Tests
```bash
mvn test -Dtest="*IntegrationTest"
```

### All Tests
```bash
mvn test
```

### Test Coverage
```bash
mvn jacoco:report
```
View coverage report at `target/site/jacoco/index.html`

## 🏗 Architecture

The project follows clean architecture principles:

```
src/main/java/com/project/blogmanagement/
├── controller/          # REST controllers
├── service/            # Business logic interfaces
│   └── impl/          # Service implementations
├── repository/         # Data access layer
├── entity/            # JPA entities
├── dto/               # Data transfer objects
├── mapper/            # Entity-DTO mappers
└── exception/         # Custom exceptions and handlers
```

### Key Design Patterns
- **Repository Pattern**: Data access abstraction
- **Service Layer Pattern**: Business logic separation
- **DTO Pattern**: Data transfer and validation
- **Dependency Injection**: Loose coupling
- **Exception Handling**: Centralized error management

## 🔒 Validation

The API includes comprehensive validation:
- **Article Title**: Required, max 255 characters
- **Article Content**: Required
- **Comment Content**: Required, max 1000 characters
- **Author Name**: Optional, max 100 characters

## 📝 Error Handling

The API provides consistent error responses:

```json
{
  "timestamp": "2023-10-03T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Article not found with ID: 1",
  "path": "/api/articles/1"
}
```

## 🚀 Production Deployment

### Environment Variables
Set the following environment variables for production:
```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/blog_management
export SPRING_DATASOURCE_USERNAME=your_username
export SPRING_DATASOURCE_PASSWORD=your_password
export SPRING_PROFILES_ACTIVE=prod
```

### Docker Deployment
```dockerfile
FROM openjdk:21-jre-slim
COPY target/BlogManagement-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team

## 🔄 API Versioning

Current API version: `v1`
All endpoints are prefixed with `/api/`

## 📈 Performance Considerations

- Database indexes on frequently queried fields
- Lazy loading for entity relationships
- Pagination support (can be added for large datasets)
- Caching strategies (can be implemented with Redis)

## 🔐 Security Notes

For production deployment, consider:
- Authentication and authorization (JWT, OAuth2)
- Rate limiting
- Input sanitization
- HTTPS enforcement
- Database connection security
