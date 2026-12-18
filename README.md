# Launch application
docker compose up -d --build

# Basic api interaction
curl http://localhost:8080/actuator/health

curl.exe -i -X POST http://localhost:8080/api/users `
-H "Content-Type: application/json" `
-d '{\"name\":\"ValidName\",\"email\":\"valid@email.com\",\"age\":20}'

curl http://localhost:8080/api/users

curl.exe http://localhost:8080/api/users/1

curl.exe -i -X PUT http://localhost:8080/api/users/1 `
-H "Content-Type: application/json" `
-d '{\"name\":\"ValidNameUpdate\",\"email\":\"valid@email.com\",\"age\":31}'

curl.exe -i -X DELETE http://localhost:8080/api/users/1

curl.exe -i -X POST http://localhost:8081/api/notifications/send `
-H "Content-Type: application/json" `
-d '{\"operation\":\"CREATED\",\"email\":\"valid@email.com\"}'

http://localhost:8025 to see sent emails

http://localhost:8080/swagger-ui/index.html - Swagger UI for users
http://localhost:8081/swagger-ui/index.html - Swagger UI for notifications

# Shut down application
docker compose down
docker compose down -v

# Tests
mvn verify