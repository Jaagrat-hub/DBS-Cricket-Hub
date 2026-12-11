
# DBS Cricket Hub
## Cricket Club Management System

### Project Overview
DBS Cricket Hub is a web-based Cricket Club Management System developed using Java Spring Boot. It provides a central platform for managing players, teams, matches and player performances.

### Technologies Used
- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- PostgreSQL
- Thymeleaf
- HTML and CSS
- Maven
- Git and GitHub

### Main Features

#### Authentication and User Management
- Role-based access for Admin, Coach and Player.
- Secure login using Spring Security.
- Password hashing using BCrypt.
- Player registration and administrative approval.
- Player profile linking and account management.

#### Player Management
- Create, view, update and delete player records.
- Manage player information.
- Assign player accounts to player profiles.

#### Team Management
- Create and manage teams.
- Assign players to teams.
- Manage team information.

#### Match Management
- Schedule matches.
- Manage match information and results.

#### Performance Management
- Record player performances.
- View player statistics and leaderboards.
- Display relevant statistics on player dashboards.

### Application Architecture
The application follows a layered Spring Boot architecture, separating responsibilities across:
- Controllers
- Services
- Repositories
- Entities
- Templates and static resources

### Database
The application uses PostgreSQL as its relational database.

Database name: `dbs_cricket_hub`

Hibernate/JPA is used for database persistence and entity management.

### Prerequisites
- Java JDK 21
- PostgreSQL
- Maven (or the included Maven Wrapper)

### Configuration
Configure the following environment variables before starting the application:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Example database URL:

`jdbc:postgresql://localhost:5432/dbs_cricket_hub`

Do not commit real database passwords or credentials to version control.

### Running the Application

1. Clone or download the project.
2. Create the PostgreSQL database `dbs_cricket_hub`.
3. Configure the database environment variables.
4. Open a terminal in the project directory.
5. Run:

`.\mvnw.cmd clean test`

6. Package the application:

`.\mvnw.cmd clean package`

7. Run the generated JAR from the target directory:

`java -jar target/cricket-club-management-0.0.1-SNAPSHOT.jar`

8. Open:

`http://localhost:8080`

### Testing
The project includes automated tests executed using Maven.

Run tests with:

`.\mvnw.cmd clean test`

### Version Control
The project is maintained using Git and hosted in a private GitHub repository.

### Deployment Configuration
Database connection details are supplied through environment variables rather than hardcoded credentials, allowing configuration outside the development environment.

---

**Project:** DBS Cricket Hub  
**Type:** Web Application Project  
**Backend:** Java Spring Boot  
**Database:** PostgreSQL
