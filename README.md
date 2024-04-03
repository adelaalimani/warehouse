# Warehouse Management System

This project is a Warehouse Management System developed using Spring Boot. <br>
It provides functionalities for managing inventory, orders, 
deliveries, and user roles.
## Technologies Used

- **Java:** Version 17
- **Spring Boot:** Version 3
- **PostgreSQL:** Database system, running as a Docker container
- **Spring Security:** Implementing JWT for authentication
- **Maven:** Dependency management and build tool
- **Swagger:** API documentation
- **Log4j:** Logging framework

### Setup Requirements
1. **Install Docker, Java 17, and Maven.**
2. **Run PostgreSQL as a Docker container:**
   ```bash
   docker run --name postgresql-db -e POSTGRES_USERNAME=adela POSTGRES_PASSWORD=adela -d -p 5432:5432 postgres
   ```
3. **Clone the repository and navigate to the project directory.** <br>
  https://github.com/adelaalimani/warehouse
4. **Build and run the application:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
5. **API documentation is available via Swagger. Access the Swagger UI by navigating to:**<br>
   [SWAGGER](http://localhost:8080/swagger-ui.html)

