FROM node:22-bookworm-slim AS frontend
WORKDIR /src/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /src/backend
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=frontend /src/frontend/dist /src/frontend/dist
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends python3 \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system learngap && useradd --system --gid learngap learngap
WORKDIR /app
COPY --from=backend /src/backend/target/learngap-api-1.0.0.jar ./learngap-api.jar
COPY ia/ ./ia/
COPY chatbot/dataset/ ./chatbot/dataset/
COPY backend/src/main/resources/data/catalogue.json ./backend/src/main/resources/data/catalogue.json
RUN mkdir donnees-locales && chown learngap:learngap donnees-locales
USER learngap
ENV SERVER_ADDRESS=0.0.0.0 PYTHONUNBUFFERED=1 JAVA_TOOL_OPTIONS="-Xms48m -Xmx256m -XX:ActiveProcessorCount=2"
EXPOSE 8080
CMD ["python3", "ia/lancer.py"]
