# AI Bookshelf

**AI Bookshelf is a personal AI tool management platform.** Every user has an independent bookshelf to add, organize, search, update, and remove the AI tools they personally use.

The same AI product can appear in multiple users' bookshelves, but each saved tool is a separate record. One user's changes must never affect another user's copy.

> **Status: Backend foundation and personal-ownership redesign implemented. Authentication and comprehensive isolation verification remain pending.**

## Product concept

| User | Personal bookshelf |
|---|---|
| User A | ChatGPT, Claude, Gemini |
| User B | ChatGPT, Cursor, Perplexity |
| User C | Gemini, Notion AI, Claude |

### Core design rules

- Every tool belongs to exactly one user.
- Different users may save the same tool name and website URL.
- Duplicate names and URLs are prevented within one user's bookshelf.
- Categories are global shared reference data.
- All tool operations must be scoped to the owning user.
- The current API accepts `userId` as a temporary development parameter. This is **not authentication**; production endpoints must derive the owner from the authenticated principal.

## Tech stack

| Technology | Purpose |
|---|---|
| Java 25 | Backend language |
| Spring Boot 4.1.1 | Application framework |
| Spring Web MVC | REST APIs |
| Spring Data JPA / Hibernate | ORM and persistence |
| MySQL | Relational database |
| Maven | Build and dependency management |
| Jakarta Bean Validation | Request validation |
| Lombok / ModelMapper | Boilerplate and mapping |
| JUnit 5 / Spring Boot Test | Test foundation |
| Postman | API testing |

This repository currently contains the Spring Boot backend; a frontend is not present in the source tree.

## Database design

```text
USERS                         CATEGORIES
-----                         ----------
id (PK)                       id (PK)
name                          name (UNIQUE)
email (UNIQUE)                    |
password                          | 1
   |                              |
   | 1                            | many
   |                              |
   | many                         |
TOOLS <---------------------------+
-----
id (PK)
user_id (FK, NOT NULL)
category_id (FK, NOT NULL)
name
description
website_url
pricing
logo_url
```

### Relationships and constraints

- **User → Tools: one-to-many.** A user owns many tools; each tool has one mandatory owner.
- **Category → Tools: one-to-many.** A shared category classifies many tool records; each tool has one mandatory category.
- User email is globally unique.
- Category name is globally unique.
- Tool name is unique per user via `(user_id, name)`.
- Tool website URL is unique per user via `(user_id, website_url)`.
- The `idx_tool_user_category` index supports user/category lookups.

Two users can therefore save ChatGPT independently while referencing the same shared AI category.

## Implemented backend functionality

- Spring Boot project and MySQL configuration using environment variables.
- Tool, category, and user entities.
- Controller, service, repository, DTO, configuration, and exception layers.
- Tool create, read, update, and delete operations.
- Jakarta request validation and centralized exception handling.
- Category lookup/reuse and creation.
- Duplicate checks scoped to an individual user's bookshelf.
- Pagination and sorting with Spring Data `Pageable`.
- Category filtering within a user's bookshelf.
- Case-insensitive keyword search across tool name, description, and category.
- Interface-based, DTO/class-based, and dynamic JPA projections.
- Ownership-aware repository queries for listing, lookup, duplicate checks, search, filtering, and summaries.

**Security limitation:** controllers currently accept a caller-supplied `userId`. Although the service scopes tool queries to that ID, a caller can supply another user's ID. Authentication and authorization are not implemented, so this is not yet a secure multi-user boundary.

## API reference

Base URL: `http://localhost:8080`. Current tool endpoints require a `userId` query parameter.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tools?userId={id}` | Add a tool |
| GET | `/api/tools?userId={id}` | List user's tools |
| GET | `/api/tools?userId={id}&category={name}` | Filter by category |
| GET | `/api/tools/search?userId={id}&keyword={text}` | Search user's tools |
| GET | `/api/tools/{toolId}?userId={id}` | Get owned tool |
| PUT | `/api/tools/{toolId}?userId={id}` | Update owned tool |
| DELETE | `/api/tools/{toolId}?userId={id}` | Delete owned tool |
| GET | `/api/tools/summaries?userId={id}` | Interface projection |
| GET | `/api/tools/summaries/dto?userId={id}` | DTO projection |
| GET | `/api/tools/dynamic-summary?userId={id}&keyword={text}` | Dynamic projection search |

### Create a tool

**POST** `/api/tools?userId=1`

```json
{
  "name": "ChatGPT",
  "description": "AI-powered assistant",
  "category": "AI",
  "websiteUrl": "https://chatgpt.com",
  "pricing": "Freemium"
}
```

### Pagination, filtering, and search

```http
GET /api/tools?userId=1&page=0&size=5&sort=name,asc
GET /api/tools?userId=1&page=0&size=5&category=AI
GET /api/tools/search?userId=1&keyword=assistant&page=0&size=5
```

Search is partial and case-insensitive across tool name, description, and category name.

| HTTP status | Meaning |
|---|---|
| 200 | Successful request |
| 400 | Invalid request or validation failure |
| 404 | Tool not found for supplied owner and tool ID |
| 409 | Duplicate name or URL in the same bookshelf |
| 500 | Unexpected server error |

## Project structure

```text
src/main/java/com/Organise/AI_Bookshelf/
├── config/
├── controller/
├── dto/
├── entity/
│   ├── UserEntity.java
│   ├── ToolEntity.java
│   └── CategoryEntity.java
├── exception/
├── projection/
├── repository/
├── service/
└── AiBookshelfApplication.java

src/main/resources/
├── application.properties
├── application-dev.properties
└── application-prod.properties
```

## Run locally

### Prerequisites
- JDK 25
- MySQL
- Git
- IntelliJ IDEA or another Java IDE
- Postman (for API testing)

### 1. Clone the repository

```bash
git clone https://github.com/Shifa-Abida/AI_Bookshelf.git
cd AI_Bookshelf
```

### 2. Create the database

```sql
CREATE DATABASE ai_bookshelf;
```

### 3. Configure environment variables

```text
DB_URL=jdbc:mysql://localhost:3306/ai_bookshelf
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
```

Never commit real credentials.

### 4. Run

Windows:
```bash
mvnw.cmd spring-boot:run
```

macOS/Linux:
```bash
./mvnw spring-boot:run
```

The application uses the `dev` profile by default. Development currently enables Hibernate schema auto-update; production uses schema validation. Add controlled database migrations before production deployment.

## Development status

| Area | Status | Notes |
|---|---|---|
| Spring Boot and MySQL setup | Implemented | Environment-based DB configuration |
| Tool CRUD | Implemented | Current endpoints accept `userId` |
| Validation and exception handling | Implemented | Centralized handler |
| Category relationship | Implemented | Shared category reference |
| User entity and ownership mapping | Implemented in entities | Mandatory tool owner |
| Per-user duplicate constraints | Implemented in entity mapping | Composite unique constraints |
| User-scoped repository queries | Implemented | CRUD lookup, listing, search, filtering, projections |
| User-aware service/controller flow | Implemented | Uses supplied `userId` |
| Pagination, sorting, filtering | Implemented | User-scoped |
| Search and projections | Implemented | User-scoped |
| Registration/login APIs | Not implemented | UserRepository exists; no auth flow |
| Spring Security / JWT | Not implemented | Needed before production |
| Authenticated ownership enforcement | Pending | Replace request `userId` with principal |
| Cross-user isolation integration tests | Pending | Test overlapping tools across two users |
| Comprehensive automated tests | Pending | Current test source only has a context-load test |
| Database migrations | Pending | No migration scripts/tool in repository |
| Frontend | Not present | Backend repository only |
| Deployment / production hardening | Pending | |

## Next milestones

1. **Verify personal bookshelf isolation:** create two users with the same tool name and URL; prove list, search, filtering, update, and delete remain independent.
2. Add repository, service, controller, and integration tests, including cross-user access attempts.
3. Implement registration and login with secure password hashing.
4. Add Spring Security and JWT (or an equivalent secure authentication strategy).
5. Remove client-controlled `userId` from normal tool endpoints; derive ownership from the authenticated principal.
6. Add database migrations and production-safe schema management.
7. Document the API with OpenAPI/Swagger and maintain a complete Postman collection.
8. Build the frontend and deploy the secured application.

## Learning roadmap

Core Spring Boot and Spring Data JPA work completed so far includes CRUD, entity relationships, validation, exception handling, pagination, sorting, filtering, search, and projections. Continue with Hibernate persistence-context and advanced JPA topics alongside the personal-user architecture.

## Developer

**Shifa Abida**

- GitHub: [Shifa-Abida](https://github.com/Shifa-Abida)
- Repository: [AI_Bookshelf](https://github.com/Shifa-Abida/AI_Bookshelf)

---
AI Bookshelf is an ongoing backend project focused on clean architecture, relational database design, and secure user-specific data ownership.
