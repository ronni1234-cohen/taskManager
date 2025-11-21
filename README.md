# Taskmanager
Simple Spring Boot REST API for managing projects and tasks with JWT protection via AWS Cognito.

## Requirements
- Java 17
- Maven 3.9+
- AWS Cognito User Pool (issuer) and an app client (public client recommended)

## Configuration
Set the Cognito values in `src/main/resources/application.properties`:
```
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://cognito-idp.<region>.amazonaws.com/<user-pool-id>
cognito.client-id=<app-client-id>
```

## Run
```
mvn spring-boot:run
```
App starts on `http://localhost:8080`.

## API (protected)
- `POST /projects` - create project
- `GET /projects?page=0&size=10` - list projects
- `POST /projects/{id}` - update project
- `DELETE /projects/{id}` - delete project
- `POST /tasks/{projectId}` - create task under project
- `GET /tasks?page=0&size=10` - list tasks
- `GET /tasks/project/{projectId}?page=0&size=10` - list tasks for a project
- `PUT /tasks/{id}` - update task
- `DELETE /tasks/{id}` - delete task

Send bearer tokens: `Authorization: Bearer <access_token>`.

### Sample Postman calls (with bearer token)
- Create project:
  - Request: `POST http://localhost:8080/projects`
  - Body: `{"name":"First Project","description":"some desc"}`
  - Response: `{"id":1,"name":"First Project","description":"some desc"}`
- List projects:
  - Request: `GET http://localhost:8080/projects?page=0&size=10`
  - Response: `{"content":[{"id":1,"name":"First Project","description":"some desc"}],"pageable":{"pageNumber":0,"pageSize":10,"sort":{"empty":true,"sorted":false,"unsorted":true},"offset":0,"paged":true,"unpaged":false},"last":true,"totalPages":1,"totalElements":1,"size":10,"number":0,"sort":{"empty":true,"sorted":false,"unsorted":true},"first":true,"numberOfElements":1,"empty":false}`
- Delete missing project:
  - Request: `DELETE http://localhost:8080/projects/2`
  - Response: 404 (not found)
- Update project:
  - Request: `POST http://localhost:8080/projects/1`
  - Body: `{"name":"first Project","description":"some updates"}`
  - Response: `{"id":1,"name":"first Project","description":"some updates"}`
- Create task under project 1:
  - Request: `POST http://localhost:8080/tasks/1`
  - Body: `{"title":"Buy groceries","description":"milk, eggs, bread","status":"TODO"}`
  - Response: `{"id":1,"title":"Buy groceries","description":"milk, eggs, bread","status":"TODO","project":{"id":1,"name":"first Project","description":"some updates"}}`
- List tasks for project 1 (paged):
  - Request: `GET http://localhost:8080/tasks/project/1?page=0&size=10`
  - Response: `{"content":[{"id":1,"title":"Buy groceries","description":"milk, eggs, bread",
    "status":"TODO","project":{"id":1,"name":"first Project","description":"some updates"},}],
    "pageable":{"pageNumber":0,"pageSize":10,"sort":{"empty":true,"sorted":false,"unsorted":true},"offset":0,"paged":true,"unpaged":false},"last":true,"totalPages":1 "totalElements":1,"size":10,"number":0,"sort":{"empty":true,"sorted":false,"unsorted":true},
    "first":true,"numberOfElements":1,"empty":false}`

## Testing with Postman (Auth Code + PKCE)
- Auth URL: `https://<domain>.auth.<region>.amazoncognito.com/oauth2/authorize`
- Token URL: `https://<domain>.auth.<region>.amazoncognito.com/oauth2/token`
- Client ID: your public app client ID
- Client secret: leave blank (for public client)
- Callback: `https://oauth.pstmn.io/v1/callback` (add to allowed callbacks)
- Scope: `openid` (and others if defined)

## Run tests
```
mvn test
```
Tests include:
- `ProjectTaskIntegrationTests` (JWT-protected flow with MockMvc)
- `ProjectServiceTest` and `TaskServiceTest` (service-level CRUD basics)

## Notes
- Security is stateless; CSRF is disabled; audience validation checks `aud` or `client_id`.
- H2 in-memory database is enabled by default; data resets on restart.
