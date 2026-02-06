# dockerfile for user Services
#Use eclipse temurin JRE17  as the  base image
FROM eclipse-temurin:17-jdk
#set the  working directory inside  the container
WORKDIR /app

#copy the build JAr file from  target  directory to the container
COPY target/*.jar /app/product-service-dev.jar
#Expose port 8081 for the user Service
EXPOSE 8081

#Delete the command  to run  the user Service
CMD ["java", "-jar", "/app/product-service-dev.jar"]