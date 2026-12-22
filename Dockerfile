
# Build the Java web application
FROM eclipse-temurin:17-jdk-jammy AS build

WORKDIR /app

# Install Ant
RUN apt-get update && apt-get install -y ant \
    && rm -rf /var/lib/apt/lists/*

# Copy project files
COPY . .

# Build the WAR file
RUN ant clean dist

# Run the application using Tomcat
FROM tomcat:9.0-jdk17-temurin

# Copy the generated WAR file into Tomcat
COPY --from=build /app/dist/*.war /usr/local/tomcat/webapps/ROOT.war

# Configure Tomcat to use Render's port
ENV PORT=10000
EXPOSE 10000

CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT}\\\"/\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]
