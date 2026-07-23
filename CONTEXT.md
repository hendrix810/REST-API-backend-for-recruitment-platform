# Backend Context & Architecture

## Kiến trúc tổng quan

```
┌──────────────────────────────────────────────────────────────────┐
│                     BackendApplication.java                       │
│                     (@SpringBootApplication)                      │
└──────────────────────────┬───────────────────────────────────────┘
                           │ component-scan
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│                        SERVICES LAYER                            │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐ │
│  │ Auth     │ │ Candidate│ │ Company  │ │ Job      │ │ App    │ │
│  │ Service  │ │ Service  │ │ Service  │ │ Service  │ │Service │ │
│  └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘ └───┬────┘ │
│       └─────────────┴──────┬─────┴────────────┴───────────┘      │
│                            │                                      │
│  ┌──────────┐ ┌──────────┐ │ ┌──────────┐ ┌──────────────────┐   │
│  │ User     │ │Category  │ │ │ SavedJob │ │ (Spring Security│   │
│  │ Service  │ │ Service  │ │ │ Service  │ │  + BCrypt + JWT) │   │
│  └──────────┘ └──────────┘ │ └──────────┘ └──────────────────┘   │
└─────────────────────────────┼────────────────────────────────────┘
                              │ injects
                              ▼
┌──────────────────────────────────────────────────────────────────┐
│                      REPOSITORY LAYER (JPA)                      │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐ │
│  │UserJPA   │ │Candidate │ │ Company  │ │ JobJPA   │ │ AppJpa │ │
│  │Repo      │ │JpaRepo   │ │JpaRepo   │ │Repo      │ │Repo    │ │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └────────┘ │
│  ┌──────────┐ ┌────────__┐                                       │
│  │Category  │ │ SavedJob │                                       │
│  │JpaRepo   │ │JpaRepo   │                                       │
│  └──────────┘ └────────__┘                                       │
└─────────────────────────────┬────────────────────────────────────┘
                              │ uses
                              ▼
┌──────────────────────────────────────────────────────────────────┐
│                       JPA ENTITIES (Entities/JPA/)                │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐ │
│  │ UserJPA  │ │Candidate │ │ Company  │ │ JobJPA   │ │ AppJpa │ │
│  │(users)   │ │Jpa       │ │Jpa       │ │(jobs)    │ │(apps)  │ │
│  └──────────┘ │(cand.)   │ │(comp.)   │ └──────────┘ └────────┘ │
│               └──────────┘ └──────────┘                           │
│  ┌────────__┐ ┌────────__┐                                       │
│  │Category  │ │ SavedJob │                                       │
│  │Jpa(cat)  │ │Jpa(sv_j) │                                       │
│  └──────────┘ └────────__┘                                       │
└─────────────────────────────┬────────────────────────────────────┘
                              │ mapped by
                              ▼
┌──────────────────────────────────────────────────────────────────┐
│                    MAPPER LAYER (Utilities/)                      │
│  ┌──────────┐ ┌────────__┐ ┌────────__┐ ┌────────__┐ ┌────────┐ │
│  │   User   │ │ Candidate│ │ Company  │ │   Job    │ │  App   │ │
│  │  Mapper  │ │  Mapper  │ │  Mapper  │ │  Mapper  │ │Mapper  │ │
│  └──────────┘ └────────__┘ └────────__┘ └────────__┘ └────────┘ │
│  (toJpa / toDomain / merge)                                       │
└─────────────────────────────┬────────────────────────────────────┘
                              │ converts to/from
                              ▼
┌──────────────────────────────────────────────────────────────────┐
│                    DOMAIN ENTITIES (Entities/Domain/)              │
│  ┌────────__┐ ┌────────__┐ ┌────────__┐ ┌────────__┐ ┌────────┐ │
│  │   User   │ │ Candidate│ │ Company  │ │   Job    │ │  App   │ │
│  │          │ │extends   │ │extends   │ │          │ │        │ │
│  │          │ │  User    │ │  User    │ │          │ │        │ │
│  └──────────┘ └────────__┘ └────────__┘ └────────__┘ └────────┘ │
│  (Plain POJOs — Lombok @Getter/@Setter, NO JPA annotations)      │
└──────────────────────────────────────────────────────────────────┘
```

---

## Cấu trúc thư mục đầy đủ

```
src/main/java/com/backend/
├── BackendApplication.java                    # Entry point
├── Config/
│   └── SecurityConfig.java                    # BCrypt, stateless session
├── Controllers/                               # REST Controllers
├── Entities/
│   ├── Domain/                                # Domain POJOs (KHÔNG JPA)
│   │   ├── User.java                          # Base user (userId, email, password, role, status)
│   │   ├── Candidate.java                     # extends User (fullname, phone, skills, cvUrl...)
│   │   ├── Company.java                       # extends User (companyName, taxCode, logoUrl...)
│   │   ├── Job.java                           # (id, company_id, category, title, salary...)
│   │   └── Application.java                   # (id, jobId, candidateId, status...)
│   ├── DTO/                                   # Request/Response DTOs
│   │   ├── LoginRequest.java                  # record(email, password)
│   │   ├── RegisterRequest.java               # record(email, password, fullName, role)
│   │   └── AuthResponse.java                  # record(token, user)
│   └── JPA/                                   # JPA entities (map trực tiếp DB)
│       ├── UserJPA.java                       # @Table("users"), @Id, timestamps
│       ├── CandidateJPA.java                  # @Table("candidates"), userId → UserJPA
│       ├── CompanyJPA.java                    # @Table("companies"), userId → UserJPA
│       ├── JobJPA.java                        # @Table("jobs"), @ManyToOne → CategoryJPA
│       ├── ApplicationJPA.java                # @Table("applications")
│       ├── CategoryJPA.java                   # @Table("categories")
│       └── SavedJobJPA.java                   # @Table("saved_jobs"), unique(candidate, job)
├── Enums/
│   ├── UserRole.java                          # admin, company, candidate
│   ├── UserStatus.java                        # active, pending, banned
│   ├── CandidateGender.java                   # male, female, other
│   ├── CompanyStatus.java                     # pending, approved, rejected
│   ├── CompanyRole.java                       # (rỗng)
│   ├── JobType.java                           # full_time, past_time, internship, remote
│   ├── JobStatus.java                         # active, closed, expired
│   └── ApplicationStatus.java                 # pending, reviewing, interview, accepted, rejected
├── Exceptions/
│   ├── BusinessException.java                 # Base exception with statusCode, isLogged, location
│   ├── BadRequest.java                        # Generic 400
│   ├── NoPermission.java                      # Generic 403
│   ├── AuthController/
│   │   ├── ExitedEmail.java                   # 400 - email already exists
│   │   ├── AccountBanned.java                 # 401 - account banned
│   │   ├── AccountNotExited.java              # 401 - account not found
│   │   └── InvalidCredential.java             # 401 - invalid credentials
│   ├── CandidateController/
│   │   ├── InvalidRequest.java                # 400 - invalid request body
│   │   ├── NoPermission.java                  # 403 - not a candidate
│   │   └── NoFileToUpload.java                # 400 - no file provided
│   ├── CompanyController/
│   │   ├── NotCompany.java                    # 403 - not a company
│   │   ├── NotApproved.java                   # 403 - company pending approval
│   │   ├── Rejected.java                      # 403 - company rejected
│   │   ├── CompanyNotFound.java               # 404 - company not found
│   │   ├── AlreadyRejected.java               # 400 - already rejected
│   │   └── AlreadyApproved.java               # 400 - already approved
│   ├── JobController/
│   │   ├── TitleRequired.java                 # 400 - job title required
│   │   ├── DescriptionRequired.java           # 400 - job description required
│   │   ├── InvalidCategory.java               # 400 - invalid category
│   │   ├── InvalidJobType.java                # 400 - invalid job type
│   │   ├── JobNotFound.java                   # 404 - job not found
│   │   └── NotJobOwner.java                   # 403 - not job owner
│   ├── ApplicationController/
│   │   ├── JobNotFound.java                   # 404 - job not found
│   │   ├── JobClosed.java                     # 400 - job closed
│   │   ├── JobExpired.java                    # 400 - job expired
│   │   ├── AlreadyApplied.java                # 400 - already applied
│   │   └── NoCV.java                          # 400 - no CV available
│   ├── CandidateService/
│   │   ├── CandidateNotFound.java             # 404 - candidate not found
│   │   ├── AlreadySaved.java                  # 400 - already saved
│   │   ├── NotCandidate.java                  # 403 - not a candidate
│   │   └── NotSavedAnyJob.java                # 400 - no saved jobs
│   ├── CompanyService/
│   │   ├── CompanyNotFound.java               # 404 - company not found
│   │   └── NotCompany.java                    # 403 - not a company
│   ├── JobService/
│   │   ├── JobNotFound.java                   # 404 - job not found
│   │   └── NotJobOwner.java                   # 403 - not job owner
│   ├── AdminService/
│   │   ├── CompanyAlreadyApproved.java        # 400 - already approved
│   │   ├── CompanyAlreadyRejected.java        # 400 - already rejected
│   │   ├── AdminCannotUpdateStatus.java       # 400 - admin cannot update status
│   │   ├── CannotChangeToPending.java         # 400 - cannot set to pending
│   │   └── CompanyNotFound.java               # 404 - company not found
│   └── PaymentService/
│       └── PackageNotFound.java               # 404 - package not found
├── Repositories/
│   ├── JDBC/                                  # (trống)
│   └── JPA/                                   # Spring Data JPA interfaces
│       ├── UserJPARepository.java             # findByEmail, existsByEmail
│       ├── CandidateJPARepository.java        # findByUser_UserId
│       ├── CompanyJPARepository.java          # findByUser_UserId
│       ├── JobJPARepository.java              # findByCompanyId, findByIsFeaturedTrue
│       ├── ApplicationJPARepository.java      # findByJobId, findByCandidateId, existsByJobIdAndCandidateId
│       ├── CategoryJPARepository.java         # findBySlug
│       └── SavedJobJPARepository.java         # findByCandidateId, deleteByCandidateIdAndJobId
├── Services/
│   ├── AuthService.java                       # login/signup/logout (UserJPARepository + BCrypt + JWT)
│   ├── UserService.java                       # CreateUser, ReadUser, UpdateUser, DeleteUser
│   ├── CandidateService.java                  # CreateCandidate (email, password, fullName), Read, Update, Delete
│   ├── CompanyService.java                    # CreateCompany (email, password, companyName, taxCode, address), Read, Update, Delete
│   ├── JobService.java                        # CreateJob (companyId, categoryId, title, ...), Read, Update, Delete
│   ├── ApplicationService.java                # CreateApplication (jobId, candidateId, cv, cover), Read, UpdateStatus, Delete
│   ├── CategoryService.java                   # CRUD cho categories (trả về CategoryJPA)
│   └── SavedJobService.java                   # CRUD + IsSaved cho saved_jobs (trả về SavedJobJPA)
└── Utilities/
    ├── UserMapper.java                        # toJpa / toDomain / merge
    ├── CandidateMapper.java                   # toUserJPA / toJPA / toDomain(userJpa, candidateJpa) / mergeCandidateJPA
    ├── CompanyMapper.java                     # toUserJPA / toJPA / toDomain(userJpa, companyJpa) / mergeCompanyJPA
    ├── JobMapper.java                         # toJpa(domain, categoryJpa) / toDomain
    ├── ApplicationMapper.java                 # toJpa / toDomain / merge
    └── JwtUtil.java                           # generateToken / validateToken / getUserIdFromToken (Nimbus)
```

---

## Chi tiết các Service CRUD

### AuthService
| Method | Input | Output | Ghi chú |
|--------|-------|--------|---------|
| `login` | `LoginRequest(email, password)` | `AuthResponse(token, user)` | Dùng UserJPARepository, BCrypt verify |
| `signup` | `RegisterRequest(email, password, fullName, role)` | `AuthResponse` | Generic — role = "candidate" hoặc "company" |
| `signupCandidate` | `email, password, fullName` | `AuthResponse` | Chuyên biệt cho candidate |
| `signupCompany` | `email, password, companyName, taxCode, address` | `AuthResponse` | Chuyên biệt cho company |
| `logout` | — | void | Stateless JWT, no-op |

### CandidateService
| Method | Parameters (từ system_flow.md) |
|--------|-------------------------------|
| `CreateCandidate` | `email, password, fullName` |
| `ReadCandidate` | `id` |
| `ReadCandidateByUserId` | `userId` |
| `ReadAllCandidates` | — |
| `UpdateCandidate` | `userId, fullName, phone, address, birthDate, gender, skills, experience, education, cvUrl, avatarUrl` |
| `DeleteCandidate` | `id` |

### CompanyService
| Method | Parameters (từ system_flow.md) |
|--------|-------------------------------|
| `CreateCompany` | `email, password, companyName, taxCode, address` |
| `ReadCompany` | `userId` |
| `ReadCompanyById` | `id` |
| `ReadAllCompanies` | — |
| `UpdateCompany` | `userId, companyName, taxCode, description, logoUrl, website, address, scale` |
| `DeleteCompany` | `userId` |

### JobService
| Method | Parameters (từ system_flow.md) |
|--------|-------------------------------|
| `CreateJob` | `companyId, categoryId, title, description, requirements, benefits, salaryMin, salaryMax, salaryNegotiable, location, type, experienceLevel, vacancies, deadline, isVip` |
| `ReadJob` | `id` |
| `ReadJobsByCompany` | `companyId` |
| `ReadAllJobs` | — |
| `UpdateJob` | `id, categoryId, title, description, requirements, benefits, salaryMin, salaryMax, salaryNegotiable, location, type, experienceLevel, vacancies, deadline, isVip` |
| `DeleteJob` | `id` |

### ApplicationService
| Method | Parameters (từ system_flow.md) |
|--------|-------------------------------|
| `CreateApplication` | `jobId, candidateId, cvUrl, coverLetter` |
| `ReadApplication` | `id` |
| `ReadApplicationsByJob` | `jobId` |
| `ReadApplicationsByCandidate` | `candidateId` |
| `ReadAllApplications` | — |
| `UpdateApplicationStatus` | `id, status` |
| `DeleteApplication` | `id` |

---

## Exception Handling Pattern

All controllers follow a standardized try/catch pattern:

```java
try {
    // Business logic
    return ResponseEntity.ok(result);
} catch (BusinessException e) {
    if (!e.isLogged) log.error("Request from {} failed due to {}, location: {}", 
        request.getRemoteAddr(), e.getMessage(), e.getLocation());
    return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(e.getStatusCode()));
} catch (Exception e) {
    log.error("Request from {} failed due to {}, Stacktrace: ", 
        request.getRemoteAddr(), e.getMessage(), e);
    return new ResponseEntity<>("Lỗi server", HttpStatusCode.valueOf(500));
}
```

**Key points:**
- `BusinessException` extends `Exception` (checked exception) with `statusCode`, `isLogged`, and `location()` methods
- Controllers catch `BusinessException` first, then generic `Exception`
- Services throw specific exception subclasses (e.g., `JobNotFound`, `InvalidCredential`) which extend `BusinessException`
- Services **do not** catch and rethrow generic exceptions — they let exceptions propagate to controllers
- Services only catch and rethrow when adding context or converting exception types

### Exception Hierarchy
```
BusinessException (base, checked)
├── AuthController: ExitedEmail, AccountBanned, AccountNotExited, InvalidCredential
├── CandidateController: InvalidRequest, NoPermission, NoFileToUpload
├── CompanyController: NotCompany, NotApproved, Rejected, CompanyNotFound, AlreadyRejected, AlreadyApproved
├── JobController: TitleRequired, DescriptionRequired, InvalidCategory, InvalidJobType, JobNotFound, NotJobOwner
├── ApplicationController: JobNotFound, JobClosed, JobExpired, AlreadyApplied, NoCV
├── CandidateService: CandidateNotFound, AlreadySaved, NotCandidate, NotSavedAnyJob
├── CompanyService: CompanyNotFound, NotCompany
├── JobService: JobNotFound, NotJobOwner
├── AdminService: CompanyAlreadyApproved, CompanyAlreadyRejected, AdminCannotUpdateStatus, CannotChangeToPending, CompanyNotFound
└── PaymentService: PackageNotFound
```

### Service Exception Handling
- Services throw specific BusinessException subclasses directly
- Services **do not** wrap exceptions in try/catch unless:
  - Converting one exception type to another
  - Adding contextual logging before rethrowing
- Controllers handle all BusinessException catching and logging

---

## DB Tables → JPA Mapping

| Table | JPA Entity | PK | FK |
|-------|-----------|----|-----|
| `users` | `UserJPA` | `id` | — |
| `candidates` | `CandidateJPA` | `id` | `user_id` → users.id |
| `companies` | `CompanyJPA` | `id` | `user_id` → users.id |
| `jobs` | `JobJPA` | `id` | `company_id` → companies.id, `category_id` → categories.id |
| `applications` | `ApplicationJPA` | `id` | `job_id` → jobs.id, `candidate_id` → candidates.id |
| `categories` | `CategoryJPA` | `id` | — |
| `saved_jobs` | `SavedJobJPA` | `id` | `candidate_id` → candidates.id, `job_id` → jobs.id |

---

## Domain Inheritance (Domain entities only)

```
User (userId, email, password, role, status, createdAt, updatedAt)
├── Candidate (id, fullname, phone, address, birthDate, gender, skills, ...)
└── Company (id, companyName, taxCode, description, logoUrl, website, ...)
```

**Lưu ý:** JPA entities KHÔNG dùng inheritance. `CandidateJPA` và `CompanyJPA` là các entity độc lập, liên kết với `UserJPA` qua `user_id` (theo đúng DB schema). Mappers chịu trách nhiệm ghép UserJPA + CandidateJPA → Candidate domain.

---

## Entity missing (có trong system_flow.md nhưng chưa có code)

- **Package** (`packages` table) — domain + JPA + service đều chưa có
- **Payment** (`payments` table) — domain + JPA + service đều chưa có
- **CompanySubscription** (`company_subscriptions` table) — domain + JPA + service đều chưa có

Các entity này cần được implement thủ công.