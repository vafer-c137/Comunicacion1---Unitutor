# UNITUTOR:
UniTutor is a tutoring management system designed to help students manage academic support activities. The platform allows students to enroll in individual and group tutoring sessions, filter subjects, select available schedules, manage tutoring calendars, and cancel scheduled sessions. The system aims to simplify tutoring management and improve access to academic assistance.

## TEAM MEMBERS:

- Erick Vargas Ferrufino
- Jesus Barreto
- William Alejandro Mamani Tapia
- Agustin Casco

## TECHNOLOGIES:

- Java 17
- MySQL 8.0.33
- Git 2.53.0
- Maven 4.0.0
- IntelliJ IDEA 2025.3 Community Edition
    
## REQUIREMENTS:

- Java 17
- Maven 4.0.0
- MySQL 8.0.33
- Git 2.53.0
    
## INSTALLATION

1. Clone the repository

```bash
git clone git@gitlab.com:jala-university1/cohort-7/ES.CSSD-113.GA.T1.26.M3/SD/teams/devcore-team/unitutor.git
```

2. Enter the project directory

```bash
cd unitutor
```

3. Configure the database connection in:

```text
src/main/java/org/example/config/DatabaseConnection.java
```

```java
return DriverManager.getConnection("url", "user", "password");
```

4. Execute the database script:

```text
src/main/resources/database.sql
```

5. Install dependencies

```bash
mvn clean install
```

6. Open the project in IntelliJ IDEA and run the Main class.
    
## CONFIGURATION:
        
CONFIGURE THE DATABASE CONNECTION IN:

src/main/java/org/example/config/DatabaseConnection.java
        
return DriverManager.getConnection("url", "user", "password")
    
## FEATURES

### Individual Tutoring Enrollment
Allows students to register for one-on-one tutoring sessions.

### Group Tutoring Enrollment
Allows students to join tutoring sessions shared with multiple students.

### Subject Filtering
Allows students to search and filter available tutoring subjects.

### Schedule Selection
Allows students to choose available tutoring schedules.

### Calendar Management
Allows students to view and organize upcoming tutoring sessions.

### Tutoring Cancellation
Allows students to cancel previously scheduled tutoring sessions.

## PROJECT STRUCTURE

```text
unitutor/
├── src/
│   └── main/
│       ├── java/
│       │   └── org.example/
│       │       ├── config/
│       │       ├── models/
│       │       ├── repositories/
│       │       └── view/
│       └── resources/
│           └── database.sql
```

## Directory Description

- config/: Application and database configuration classes.
- models/: Domain entities and business models.
- repositories/: Data access layer and database operations.
- view/: User interface and interaction components.
- resources/: Project resources, including database scripts.
- database.sql: Database creation and initialization script.

## EXAMPLES

### Enroll in an Individual Tutoring Session

1. Select a subject.
2. Select an available tutor.
3. Choose a schedule.
4. Confirm enrollment.

Result:

Student successfully enrolled in the tutoring session.

### Cancel a Tutoring Session

1. Open the tutoring calendar.
2. Select a tutoring session.
3. Confirm cancellation.

Result:

Tutoring session successfully cancelled.
    
## CONVENTIONS:
    
### GIT CONVENTIONS:

BRANCH NAMING:
- feature/REQX
- bugfix/FIXX
- hotfix/FIXX
                
COMMIT CONVENTION:
- feat: new feature
- fix: bug correction
                
### JAVA CONVENTIONS:
- Classes: PascalCase
- Methods: camelCase
- Variables: camelCase

        
        
    


