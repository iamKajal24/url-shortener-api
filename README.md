# URL Shortener API

A REST API that turns long URLs into short links, redirects visitors to the original URL, and tracks clicks. Each user has their own account and can only see and manage their own links. Built with Java and Spring Boot.

## Features

- User registration and login with JWT authentication
- Passwords stored as BCrypt hashes
- Create short links, with an optional expiry date
- Redirect from a short link to the original URL (HTTP 302)
- Click count for every link
- Each user can list, view stats for, and delete only their own links
- Input validation and clear JSON error messages (400, 401, 404, 409, 410)
- Interactive API documentation with Swagger UI
- Unit tests with JUnit and Mockito

## Tech Stack

| Technology                 | Purpose                          |
| -------------------------- | -------------------------------- |
| Java 17                    | Programming language             |
| Spring Boot 4.2            | Backend framework                |
| Spring Web MVC             | REST APIs                        |
| Spring Security            | Authentication and authorization |
| JWT (jjwt)                 | Token-based login                |
| Spring Data JPA, Hibernate | Database access                  |
| MySQL                      | Database                         |
| springdoc-openapi          | Swagger UI and API documentation |
| JUnit 5, Mockito           | Unit testing                     |
| Lombok                     | Less boilerplate code            |
| Maven                      | Build tool                       |

## API Endpoints

| Method | Endpoint                      | Description                  | Login required |
| ------ | ----------------------------- | ---------------------------- | -------------- |
| POST   | `/api/auth/register`          | Create a new account         | No             |
| POST   | `/api/auth/login`             | Login and get a JWT token    | No             |
| POST   | `/api/urls`                   | Create a short URL           | Yes            |
| GET    | `/api/urls`                   | List my short URLs           | Yes            |
| GET    | `/api/urls/{shortCode}/stats` | Click statistics of my link  | Yes            |
| DELETE | `/api/urls/{shortCode}`       | Delete my link               | Yes            |
| GET    | `/{shortCode}`                | Redirect to the original URL | No             |

### Example

Create a short URL:

```json
POST /api/urls
{
  "longUrl": "https://www.geeksforgeeks.org",
  "expiryDays": 7
}
```

Response:

```json
{
  "shortCode": "aB3xYz",
  "shortUrl": "http://localhost:8080/aB3xYz",
  "longUrl": "https://www.geeksforgeeks.org"
}
```

`expiryDays` is optional (1 to 365). After the link expires, it returns `410 Gone`.

## Screenshots

### Register

![Register](screenshots/02-register.png)

### Login

![Login](screenshots/03-login.png)

### Authorize with the JWT token

![Bearer Token](screenshots/04-bearertoken.png)

### Create a Short URL

![Create Short URL](screenshots/05-create-short-url.png)

### Open the Short URL (Redirect)

![Open URL](screenshots/06-open-url.png)

### My Links

![My Links](screenshots/07-mylist.png)
![My Links Response](screenshots/08-mylist.png)

### Details of a Short Code

![Short Code](screenshots/09-shortCode.png)

## Getting Started

### Prerequisites

- Java 17 or higher
- MySQL
- Maven (or use the included Maven Wrapper)

### 1. Clone the repository

```bash
git clone https://github.com/iamKajal24/url-shortener-api.git
cd url-shortener-api
```

### 2. Create the database

```sql
CREATE DATABASE url_shortener_db;
```

### 3. Set environment variables

The application reads its secrets from environment variables, so no password is stored in the code.

| Variable      | Description                                                 |
| ------------- | ----------------------------------------------------------- |
| `DB_USERNAME` | MySQL username                                              |
| `DB_PASSWORD` | MySQL password                                              |
| `JWT_SECRET`  | Secret key used to sign JWT tokens (at least 32 characters) |

For Windows PowerShell:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="use-a-long-random-string-of-at-least-32-characters"
```

### 4. Run the application

```powershell
.\mvnw.cmd spring-boot:run
```

Open Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

### 5. Try it out

1. Register with `POST /api/auth/register`.
2. Login with `POST /api/auth/login` and copy the token.
3. Click **Authorize** in Swagger UI and paste the token.
4. Create a short link with `POST /api/urls`.
5. Open the short link in your browser to be redirected.

## Running the Tests

```powershell
.\mvnw.cmd test -Dtest="UrlServiceImplTest,ShortCodeGeneratorTest"
```

The service tests use Mockito to replace the database, so they run without MySQL. The default `contextLoads` test starts the whole application, so it needs MySQL and the environment variables above.

## Project Structure

```text
src/main/java/com/kajal/URL/ShortnerAPI/
├── config/          Swagger / OpenAPI configuration
├── controller/      AuthController, UrlController
├── dto/             Request and response objects
├── entity/          User, ShortUrl
├── exception/       Custom exceptions and global error handler
├── repository/      Spring Data JPA repositories
├── security/        JWT filter, JWT utility, security configuration
├── service/         Business logic
└── util/            Short code generator

src/test/java/...    Unit tests (JUnit 5, Mockito)
```

## How It Works

1. A user registers and logs in. The server returns a signed JWT token.
2. The client sends the token in the `Authorization: Bearer <token>` header.
3. A security filter checks the token on every request to a protected endpoint.
4. `POST /api/urls` creates a random 6-character code, checks that it is not already used, and saves the link with its owner.
5. `GET /{shortCode}` is public. It checks that the link exists and has not expired, increases the click count, and redirects to the original URL.

## What I Learned

- Building a stateless REST API with JWT authentication in Spring Security.
- Keeping each user's data separate by checking the owner of every link.
- Writing unit tests with JUnit and Mockito.
- Documenting APIs with Swagger / OpenAPI.
- Handling errors with proper HTTP status codes.
