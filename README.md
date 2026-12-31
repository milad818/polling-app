⚠️ **Note:** This project is currently under active development and is not yet complete. Features are being added incrementally.

# 📊 Polling App

A full-stack polling application where users can register, create and manage polls, vote, save polls, and maintain a personal profile. Built with a Spring Boot REST API and an Angular SPA.

## 🎬 Demo

![Login Demo](pollingapp-client/public/login-demo.gif)

## Tech Stack

### Backend
| | |
|---|---|
| **Java 17** | Programming language |
| **Spring Boot 4.0.2** | Application framework |
| **Spring Security** | Authentication & authorisation |
| **Spring Data JPA / Hibernate** | ORM and data access |
| **MySQL 8** | Relational database |
| **JWT (jjwt)** | Stateless token-based auth |
| **Lombok** | Boilerplate reduction |
| **JUnit 5 / Mockito** | Unit testing |

### Frontend
| | |
|---|---|
| **Angular 21** | SPA framework |
| **TypeScript 5.9** | Type-safe language |
| **RxJS 7.8** | Reactive HTTP and state |
| **Angular Forms** | Template-driven forms with validation |
| **Vitest 4** | Unit test runner |
| **ESLint v9** | Linting (flat config, `@angular-eslint`, `typescript-eslint`) |
| **Prettier 3** | Code formatting |
| **Husky + lint-staged** | Pre-commit quality gates |
| **Custom CSS** | Fully hand-crafted responsive styles |

## Project Structure

```
polling-app/
├── pollingapp/                         # Spring Boot backend
│   └── src/
│       ├── main/java/.../
│       │   ├── controller/             # REST controllers (Auth, Poll, User)
│       │   ├── model/                  # JPA entities (User, Poll, VoteRecord, SavedPoll)
│       │   ├── repositories/           # Spring Data repositories
│       │   ├── services/               # Business logic
│       │   ├── security/               # JWT filter, SecurityConfig
│       │   ├── request/                # Request DTOs
│       │   └── response/               # Response DTOs
│       └── test/                       # Unit tests
│
└── pollingapp-client/                  # Angular frontend
    ├── src/app/
    │   ├── pages/
    │   │   ├── login/                  # Sign-in / sign-up page
    │   │   ├── home/                   # Authenticated home page
    │   │   └── profile-page/           # Profile editing page
    │   ├── components/
    │   │   ├── poll/                   # Poll list, create, vote, save, delete
    │   │   └── profile/                # Profile view and edit modal
    │   ├── services/                   # AuthService, PollService, UserService
    │   ├── guards/                     # AuthGuard (route protection)
    │   └── models/                     # TypeScript interfaces
    ├── eslint.config.mjs               # ESLint flat config
    ├── .husky/pre-commit               # Pre-commit hook
    └── .prettierignore
```

## ✅ Implemented

### Authentication & Security
- JWT-based stateless authentication (register / login)
- Password hashing with BCrypt
- `AuthGuard` protecting all routes behind login
- HTTP interceptor attaching the `Bearer` token to non-authentication requests
- Frontend password validation (length, upper/lower, number, special char)
- Immediate inline error feedback (duplicate email, wrong credentials)

### Poll Management
- Create polls with 2–4 custom options
- View all polls with vote percentages and counts
- Vote on any poll; change vote (previous option decremented automatically)
- Save and unsave polls to an authenticated user's account
- Filter polls by ownership, saved status, or search text
- Delete own polls — associated vote and saved-poll records are removed before the poll
- Confirmation modal with keyboard (Escape) and backdrop-click dismissal
- Poll ownership: only the creator sees and can use the delete button

### User Profiles
- View profile (username, email, bio, avatar, member-since date)
- Edit profile details via the profile page or modal
- Select and preview an avatar image
- Instant feedback on save success / failure

### Developer Tooling
- **ESLint** — `@angular-eslint`, `typescript-eslint` recommended + stylistic, Prettier integration
- **Prettier** — consistent formatting enforced on save and commit
- **Husky pre-commit hook** — runs `lint-staged` (lint + format changed files) then `tsc --noEmit`
- **Frontend tests** covering services, guards, the interceptor, and components
- **Backend tests** covering authentication, poll ownership, voting, saved polls, and user services

## 🚧 In Progress / Planned

- Advanced poll options (deadlines, multiple-choice, anonymous voting)
- Dashboard with personal poll statistics
- Real-time vote updates via WebSocket
- Pagination / infinite scroll for large poll lists
- Production deployment and CI/CD

## Development Setup

### Prerequisites
- Java 17 or later
- Node.js 20.19+, 22.12+, or 24+ and npm
- MySQL 8
- Maven Wrapper (included with the backend)

### Backend Setup
Create a local MySQL database named `polling-app`, then set the `DB_PASSWORD` and `JWT_SECRET` environment variables in your shell. `JWT_SECRET` must be at least 32 bytes. Optionally set `DB_USERNAME` if your MySQL user is not `root`. Keep these values private and do not commit them.

```bash
cd pollingapp
./mvnw spring-boot:run
# API available at http://localhost:8080
```

On Windows PowerShell, use `./mvnw.cmd` instead of `./mvnw`.

Run backend tests:

```bash
./mvnw test
```

The Spring context test uses an in-memory H2 database and test-only configuration; it does not require the local MySQL credentials.

### Frontend

```bash
cd pollingapp-client
ng serve
OR
npm install
npm start
# App available at http://localhost:4200
```

Run frontend tests:

```bash
ng test --watch=false
OR
npm test -- --watch=false
```

Lint and type-check:

```bash
npm run lint
npm run type-check
```

## License

MIT — see [LICENSE](LICENSE)
