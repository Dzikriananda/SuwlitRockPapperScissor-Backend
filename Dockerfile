# Start with a base image containing Java runtime
FROM eclipse-temurin:21-jdk-alpine

# Add Maintainer Info
LABEL maintainer="your.email@example.com"

RUN apk update && apk add --no-cache iputils busybox-extras


# Add a volume pointing to /tmp
VOLUME /tmp

# Make port 8080 available to the world outside this container
EXPOSE 8080

# The application's jar file
ARG JAR_FILE=target/app.jar

# Add the application's jar to the container
ADD ${JAR_FILE} app.jar

CMD ["echo", "Hello"]
CMD ["echo", "World"]

# Run the jar file
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app.jar"]