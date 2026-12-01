# Étape 1 : compiler
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# 1a. D'abord seulement le pom.xml : on télécharge les dépendances.
COPY pom.xml .

# 1b. Puis le code, et on fabrique le .jar
COPY src ./src
RUN mvn -q package -DskipTests

# Étape 2 : exécuter
FROM eclipse-temurin:17-jre
WORKDIR /app

# On ne garde que le .jar fabriqué à l'étape 1
COPY --from=build /app/target/*.jar app.jar

EXPOSE 3002
CMD ["java", "-jar", "app.jar"]