# ========== 阶段一：构建后端 ==========
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build
COPY backend/pom.xml .
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
RUN mvn -B -q clean package -DskipTests

# ========== 阶段二：运行 ==========
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /build/target/gongkao-backend.jar app.jar
EXPOSE 8080
ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
