FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /workspace/backend
ARG MODULE=product-service
COPY . .
RUN mvn -pl ${MODULE} -am -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
ARG MODULE=product-service
COPY --from=builder /workspace/backend/${MODULE}/target/*.jar /app/app.jar
EXPOSE 8082
ENV JAVA_OPTS=""
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
