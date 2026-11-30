spring.datasource.password=Root123456!

git diff 8ffc259 HEAD

lsof -i :8080
kill -9 15996

hw2/java-code-review-agent
main

git remote add origin https://github.com/Rabava/spring-aist-epam.git
git remote set-url origin https://github.com/Rabava/spring-aist-epam.git
git remote -v
git status


git switch -c hw2/java-code-review-agent
git restore --staged .

git add \
  src/main/java/com/codekitchen/SpringAistApplication.java \
  src/main/java/com/codekitchen/config \
  src/main/java/com/codekitchen/controller \
  src/main/java/com/codekitchen/entity \
  src/main/java/com/codekitchen/repository \
  src/main/java/com/codekitchen/service \
  src/main/resources/static \
  src/main/resources/templates \
  src/test/java/com/codekitchen/SpringAistApplicationTests.java

git commit -m "AIST-2: Add codebase for HW2 code review agent"

  git status --short --branch
  git diff --cached --stat


git config user.name
git config user.email


git commit -m "AIST-1: initial commit of spring-aist-epam project"
git push -u origin main
git push -u origin hw2/java-code-review-agent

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