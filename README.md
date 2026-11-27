<p align="center">
  <img src="images/logo.png" alt="WorkTrack Logo" width="180"/>
</p>

# WorkTrack

[![Java CI with Gradle](https://github.com/Timer2334/work-track/actions/workflows/ci.yml/badge.svg)](https://github.com/Timer2334/work-track/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-blue.svg?logo=openjdk)
![Spring Boot 4.2.0](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F.svg?logo=springboot)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-4169E1.svg?logo=postgresql)
![Testcontainers 2.0.5](https://img.shields.io/badge/Testcontainers-2.0.5-orange.svg?logo=docker)
![Gradle 9.9.2](https://img.shields.io/badge/Gradle-9.9.2-02303A.svg?logo=gradle)

Web-based corporate equipment maintenance management system and service ticket workflow orchestrator.

Built with Java 21, Spring Boot 4.2.0, PostgreSQL, and Thymeleaf — provides full ticket lifecycle tracking, role-based access control, optimistic concurrency control via `@Version`, comprehensive audit trails, and interactive OpenAPI documentation.

| | Employee Portal | Management Console | Engineer Workspace |
|---|---|---|---|
| **Primary Actor** | `EMPLOYEE` | `MANAGER`, `ADMIN` | `ENGINEER` |
| **Ticket Scope** | Personal & department equipment incidents | System-wide ticket queue & assignments | Assigned maintenance tasks |
| **Allowed Actions** | Create tickets, comment, confirm & close resolved | Assign engineers, manage users & inventory | Transition statuses, add technical notes |
| **Status Controls** | `NEW` (create) → `CLOSED` (approve) or reopen | Reassign, override status, review audit | `ASSIGNED` → `IN_PROGRESS` ↔ `WAITING_FOR_PARTS` → `RESOLVED` |
| **Audit Visibility** | Incident progress & public resolution summary | Full chronological audit log with diffs | Full audit log & internal engineer notes |

**In summary:**
* Use the **Employee View** to report hardware or peripheral failures and confirm repair quality upon resolution.
* Use the **Management Console** to balance workload across the engineering team, register new assets, and track SLA indicators.
* Use the **Engineer Workspace** to accept work, request replacement parts, record diagnostic findings, and submit repair summaries.

---

### Prerequisites
* **JDK 21+**
* **Docker & Docker Compose** (or local PostgreSQL 16)

### Build and Run

Clone the repository:
```bash
git clone https://github.com/Timer2334/work-track.git
cd work-track
```

#### Launch with Docker Compose (Recommended)
Starts PostgreSQL 16 and the Spring Boot application container with pre-populated dev data:
```bash
docker compose up --build
```

#### Launch locally with Gradle Wrapper
Ensure PostgreSQL is running on `localhost:5432` (`worktrack/worktrack`), then run:

On **Linux / macOS**:
```bash
./gradlew bootRun
```

On **Windows (PowerShell / CMD)**:
```powershell
.\gradlew.bat bootRun
```

Once started, open:
* **Web UI:** [http://localhost:8080](http://localhost:8080)
* **Swagger OpenAPI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
* **Health Endpoint:** [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

---

## Detailed Guide
1. [Interactive Workflow & Screenshots](#interactive-workflow--screenshots)
2. [Workflow Specification](#workflow-specification)
3. [Concurrency & Security Model](#concurrency--security-model)
4. [Architecture](#architecture)
5. [CI & Build Verification](#ci--build-verification)
6. [Demo Accounts](#demo-accounts)
7. [License](#license)

---

## Interactive Workflow & Screenshots

### Dashboard
Real-time dashboard displaying active incidents, equipment currently undergoing maintenance, status breakdown, and individual engineer workload metrics:

![Dashboard](images/dashboard.png)

### Maintenance Tickets Registry
Filterable ticket catalog supporting search queries across ticket numbers, titles, and inventory IDs, with multi-criteria status and priority filters:

![Tickets Registry](images/tickets.png)

### System-Wide Audit Log
Chronological event stream capturing actor identities, timestamps, modified fields, and before/after value transitions:

![Audit Log](images/audit.png)

### User Administration
Role-based user management interface for system administrators to provision accounts, configure roles, and toggle access:

![User Management](images/users.png)

---

## Workflow Specification

Ticket lifecycle transitions are strictly governed by `TicketWorkflowEngine`:

```
NEW ───> ASSIGNED ───> IN_PROGRESS <───> WAITING_FOR_PARTS
                             │
                             ▼
                          RESOLVED <───> IN_PROGRESS
                             │
                             ▼
                           CLOSED
```

* **`NEW → ASSIGNED`**: Automatically triggered when a Manager or Admin assigns an active engineer.
* **`ASSIGNED → IN_PROGRESS`**: Executed by the assigned engineer upon beginning diagnostics.
* **`IN_PROGRESS ↔ WAITING_FOR_PARTS`**: Used by the engineer when awaiting replacement components.
* **`IN_PROGRESS → RESOLVED`**: Requires the engineer to provide a detailed resolution summary.
* **`RESOLVED → CLOSED`**: Restricted to the original ticket reporter (`EMPLOYEE`) or a Manager/Admin after verification.
* **`RESOLVED → IN_PROGRESS`**: Enables the reporter to reject the repair if the issue persists.

---

## Concurrency & Security Model

### Optimistic Locking (`@Version`)
* All mutable entities (`Ticket`, `Equipment`, `User`) declare `@Version private Long version`.
* Prevents silent overwrites when two managers or engineers edit the same record concurrently.
* Conflicts automatically throw `ObjectOptimisticLockingFailureException`, returning HTTP 409 Conflict with localized user feedback.

### Role-Based Access Control (RBAC)
* Secured with Spring Security and `@EnableMethodSecurity`.
* REST API endpoints require HTTP Basic or Session authentication, with unauthorized API requests receiving HTTP 401.
* Unauthorized administrative routes yield HTTP 403 Forbidden.

---

## Architecture
The codebase separates web controllers, REST endpoints, transaction boundaries, and domain models into focused packages under `src/main/java/org/timer2334/worktrack`:

| Package | Responsibility |
|---|---|
| `controller.api` | REST controllers (`/api/tickets`, `/api/equipment`, `/api/users`, `/api/audit`, `/api/dashboard`) |
| `controller.web` | Spring MVC controllers serving responsive Thymeleaf views |
| `service` | `@Transactional` service layer, status validation, and audit recording |
| `model.entity` | JPA entities with lifecycle hooks, foreign key constraints, and `@Version` fields |
| `repository` | Spring Data JPA repositories with `@EntityGraph` fetch joins preventing N+1 queries |
| `dto` | Immutable Java `record` request and response models |
| `security` | `CustomUserDetails`, `UserDetailsService`, and `CurrentUserService` |
| `config` | Spring Security filter chain, cookie-based i18n resolver (RU/EN), and OpenAPI metadata |

---

## CI & Build Verification
Continuous integration is configured via GitHub Actions (`.github/workflows/ci.yml`) and verifies the build on every push and pull request targeting `main`:

```bash
./gradlew check --no-daemon
```

Integration tests leverage **Testcontainers 2.0.5** with real PostgreSQL 16:
* Validates Flyway database schema migrations (`V1__init_schema.sql`).
* Executes full ticket lifecycle integration tests with concurrent version validation.

---

## Demo Accounts

When running under the `dev` profile, the following accounts are provisioned automatically:

| Username | Password | Role | Full Name |
|---|---|---|---|
| `admin` | `admin123` | `ADMIN` | Рзаев Тамерлан |
| `manager` | `manager123` | `MANAGER` | Елена Волкова |
| `engineer1` | `engineer123` | `ENGINEER` | Дмитрий Соколов |
| `engineer2` | `engineer123` | `ENGINEER` | Игорь Петров |
| `employee1` | `employee123` | `EMPLOYEE` | Мария Кузнецова |
| `employee2` | `employee123` | `EMPLOYEE` | Сергей Орлов |

---

## License
This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
