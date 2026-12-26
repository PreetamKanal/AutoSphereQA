# ---- Stage 1: build the test classes and fetch dependencies ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
COPY testng.xml .
RUN mvn -B -q package -DskipTests dependency:copy-dependencies

# ---- Stage 2: runtime image with Chrome, runs the suite as a non-root user ----
FROM eclipse-temurin:17-jre AS runtime
RUN apt-get update -qq \
 && apt-get install -y -qq wget gnupg \
 && wget -q -O- https://dl.google.com/linux/linux_signing_key.pub \
      | gpg --dearmor -o /usr/share/keyrings/google-chrome.gpg \
 && echo "deb [signed-by=/usr/share/keyrings/google-chrome.gpg] https://dl.google.com/linux/chrome/deb stable main" \
      > /etc/apt/sources.list.d/google-chrome.list \
 && apt-get update -qq && apt-get install -y -qq google-chrome-stable \
 && rm -rf /var/lib/apt/lists/*

RUN useradd --create-home --uid 10001 selenium
WORKDIR /workspace
COPY --from=build /app/target/classes target/classes
COPY --from=build /app/target/test-classes target/test-classes
COPY --from=build /app/target/dependency target/dependency
COPY --from=build /app/testng.xml testng.xml
RUN chown -R selenium:selenium /workspace
USER selenium

CMD ["java", "-Dheadless=true", \
     "-cp", "target/classes:target/test-classes:target/dependency/*", \
     "org.testng.TestNG", "testng.xml"]
