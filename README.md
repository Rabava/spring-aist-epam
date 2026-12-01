## Database configuration

The application uses MySQL.

1. Create a MySQL database:

```sql
CREATE DATABASE testphones;
```

2. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`.

3. Configure the following environment variables:

| Variable | Description |
|---|---|
| `DB_URL` | JDBC URL of the MySQL database |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |

Example for a local environment:

```bash
export DB_URL=jdbc:mysql://localhost:3306/testphones
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

Do not commit real database credentials to the repository.

1) Go to 
https://start.spring.io/

2)
Настройте метаданные проекта:

Project: Выберите Maven (или Gradle, если предпочитаете).

Language: Java.

Spring Boot: Выберите стабильную версию (обычно последнюю без пометки SNAPSHOT).

Group: com.example (или ваш домен).

Artifact: demo (или название проекта).

Java: Выберите вашу версию JDK (например, 17 или 21).


3) ADD DEPENDENCIES 

Spring Web — для REST и MVC.

Spring Security — для безопасности.

Spring Data JPA — для Hibernate.

MySQL Driver — драйвер базы данных.

Spring Batch — для пакетной обработки (этого не было в вашем списке, но нужно по заданию).

Validation — для @Valid и проверки данных (рекомендуется).

Thymeleaf — если используете шаблонизатор (у вас был в списке).

Spring Boot Actuator — опционально, для мониторинга.