# System Flow - API Endpoints Documentation

**Project:** JobLink Recruitment Platform  
**Base URL:** `/api`  
**Auth:** JWT Bearer Token (except public endpoints)  
**Roles:** `candidate`, `company`, `admin`  

> Chú thích: `✅` = bắt buộc đăng nhập (`Authorization: Bearer <token>`).
> Mọi endpoint trả về lỗi chung:
> - `401` — thiếu / sai / hết hạn token
> - `403` — role không được phép
> - `500` — `{ "message": "Lỗi máy chủ, vui lòng thử lại sau." }`

---

## 1. Authentication & Authorization (`/api/auth`)

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| POST | `/register/candidate` | ❌ | - | Register candidate account |
| POST | `/register/company` | ❌ | - | Register company account |
| POST | `/login` | ❌ | - | Login (all roles) |
| POST | `/forgot-password` | ❌ | - | Request password reset email |
| POST | `/reset-password` | ❌ | - | Reset password with token |
| GET | `/me` | ✅ | All | Get current user profile + role-specific profile |

### POST `/api/auth/register/candidate`
**Input (JSON body):**
```json
{ "email": "...", "password": "...", "full_name": "...", "terms_accepted": true }
```
**Success `201`:**
```json
{ "message": "...", "token": "<JWT>", "user": { "id": 1, "email": "...", "role": "candidate" } }
```
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Thiếu email/password/full_name | `"Vui lòng nhập đầy đủ email, mật khẩu và họ tên."` |
| 400 | Email sai định dạng | `"Email không hợp lệ."` |
| 400 | full_name > 150 ký tự | `"Họ và tên không được vượt quá 150 ký tự."` |
| 400 | Password < 8 ký tự / thiếu chữ hoa, chữ thường, chữ số | message tương ứng |
| 400 | `terms_accepted !== true` | `"Bạn cần đồng ý với Điều khoản sử dụng..."` |
| 409 | Email đã tồn tại | `"Email này đã được sử dụng."` |
| 500 | Lỗi server | |

### POST `/api/auth/register/company`
**Input (JSON body):**
```json
{ "email": "...", "password": "...", "company_name": "...", "tax_code": "...", "address": "...", "terms_accepted": true }
```
**Success `201`:**
```json
{ "message": "...đang chờ Admin duyệt...", "token": "<JWT>", "user": { "id": 1, "email": "...", "role": "company" } }
```
**Errors cần handle:** giống `/register/candidate` (400 thiếu field / sai email / weak password / thiếu terms, 409 email trùng, 500). Công ty tạo với `status = pending`.

### POST `/api/auth/login`
**Input (JSON body):**
```json
{ "email": "...", "password": "..." }
```
**Success `200`:**
```json
{ "message": "Đăng nhập thành công!", "token": "<JWT>", "user": { "id": 1, "email": "...", "role": "..." } }
```
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Thiếu email hoặc password | `"Vui lòng nhập email và mật khẩu."` |
| 401 | Email không tồn tại hoặc sai mật khẩu | `"Email hoặc mật khẩu không đúng."` |
| 403 | `status === 'banned'` | `"Tài khoản của bạn đã bị khóa..."` |
| 500 | Lỗi server | |

### POST `/api/auth/forgot-password`
**Input (JSON body):**
```json
{ "email": "..." }
```
**Success `200` (luôn trả cùng message dù email có tồn tại hay không):**
```json
{ "message": "Nếu email tồn tại trong hệ thống, JobLink đã tạo hướng dẫn đặt lại mật khẩu." }
```
- Dev (`NODE_ENV !== 'production'` và mail chưa cấu hình / gửi lỗi): thêm field `reset_url`.
- Token reset tồn tại 30 phút; tạo reset token mới sẽ vô hiệu token cũ của user.

**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Email sai định dạng | `"Vui lòng nhập địa chỉ email hợp lệ."` |
| 500 | Lỗi server | |

### POST `/api/auth/reset-password`
**Input (JSON body):**
```json
{ "token": "<64 ký tự hex>", "password": "..." }
```
**Success `200`:** `{ "message": "Cập nhật mật khẩu thành công..." }` (token bị đánh dấu đã dùng).
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Token sai định dạng (không phải 64 hex) / hết hạn / đã dùng | `"Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn."` / `"...đã được sử dụng."` |
| 400 | Password yếu | message tương ứng |
| 500 | Lỗi server | |

### GET `/api/auth/me`
**Success `200`:**
```json
{
  "user": { "id": 1, "email": "...", "role": "...", "status": "active", "created_at": "..." },
  "profile": { /* candidate hoặc company profile, null với admin */ }
}
```
**Errors cần handle:** 401 (thiếu/sai token), 404 (`"Không tìm thấy tài khoản."`), 500.

---

## 2. OAuth 2.0 (`/api/auth`)

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/google` | ❌ | - | Redirect to Google OAuth |
| GET | `/google/callback` | ❌ | - | Google callback → redirect to frontend with token |
| GET | `/github` | ❌ | - | Redirect to GitHub OAuth |
| GET | `/github/callback` | ❌ | - | GitHub callback → redirect with token |
| GET | `/facebook` | ❌ | - | Redirect to Facebook OAuth |
| GET | `/facebook/callback` | ❌ | - | Facebook callback → redirect with token |
| GET | `/providers` | ❌ | - | List enabled OAuth providers |

**Flow:**
1. Frontend redirects user to `/api/auth/{provider}`
2. User authenticates with provider
3. Provider redirects to `/callback`
4. Backend creates/finds user, generates JWT (7 ngày)
5. Redirects to `/auth-callback.html?token=...&user=...`

**Response / Errors cần handle (đều là redirect, không phải JSON):**
| Endpoint | Thành công | Thất bại |
|----------|-----------|----------|
| `GET /google`, `/github`, `/facebook` | redirect sang provider | redirect `/login.html?error=provider_not_configured` (thiếu env client id/secret) |
| `GET /{provider}/callback` | redirect `/auth-callback.html?token=<JWT>&user=<encodeURIComponent(JSON)>` | redirect `/login.html?error=oauth_failed` |
| `GET /providers` | `200` → `{ google: bool, github: bool, facebook: bool }` | - |

---

## 3. Jobs (`/api/jobs`)

### Public Endpoints
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/` | ❌ | - | Search/filter jobs (keyword, category_id, location, job_type, salary_min, pagination) |
| GET | `/featured` | ❌ | - | Get 6 featured jobs for homepage |
| GET | `/:id/availability` | ❌ | - | Check if job exists & is active (no view increment) |
| GET | `/:id` | ❌ | - | Get job detail + increment view count |

### Company Endpoints (requires `company` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/company/my-jobs` | ✅ | company | List company's own job posts |
| POST | `/` | ✅ | company | Create new job post (quota check based on subscription) |
| PUT | `/:id` | ✅ | company | Update own job post |
| DELETE | `/:id` | ✅ | company | Delete own job post |

### GET `/api/jobs`
**Query params (đầu vào):** `keyword`, `category_id`, `location`, `job_type`, `salary_min`, `page` (mặc định 1), `limit` (mặc định 10).
**Success `200`:**
```json
{ "jobs": [ { "id": 1, "title": "...", "salary_min": null, "salary_max": null, "salary_negotiable": 0,
              "job_type": "full-time", "experience_level": null, "location": "...", "deadline": null,
              "is_vip": 0, "views": 0, "company_name": "...", "logo_url": null, "category_name": null } ],
  "total": 12, "page": 1, "limit": 10, "totalPages": 2 }
```
**Errors cần handle:** 500.

### GET `/api/jobs/featured`
**Success `200`:** mảng 6 job (chỉ job `active` + công ty `approved`).
**Errors cần handle:** 500.

### GET `/api/jobs/:id`
**Success `200`:** job object (kèm `company_name`, `logo_url`, `company_address`, `company_description`, `category_name`). **Tăng `views` lên 1.**
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 404 | Không tồn tại | `"Không tìm thấy tin tuyển dụng."` |
| 500 | Lỗi server | |

### GET `/api/jobs/:id/availability`
**Success `200`:**
```json
{ "exists": true, "active": true, "status": "active" }   // hoặc { "exists": false, "active": false }
```
**Errors cần handle:** 500.

### GET `/api/jobs/company/my-jobs`
**Success `200`:** mảng job của công ty đang đăng nhập (kèm `category_name`, `application_count`).
**Errors cần handle:** 404 (`"Không tìm thấy hồ sơ doanh nghiệp."`), 500.

### POST `/api/jobs`
**Input (JSON body):**
```json
{ "title": "...", "description": "...", "requirements": "...", "benefits": "...",
  "salary_min": null, "salary_max": null, "salary_negotiable": false, "location": "...",
  "job_type": "full-time", "experience_level": null, "vacancies": 1, "deadline": null,
  "category_id": null, "is_vip": false, "is_featured": false }
```
**Success `201`:** `{ "message": "...", "job": { ... } }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Thiếu `title` hoặc `description` | `"Vui lòng nhập tiêu đề và mô tả công việc."` |
| 403 | Công ty chưa `approved` | `"Hồ sơ doanh nghiệp của bạn chưa được Admin duyệt..."` |
| 403 | Quota job đã hết (có subscription) | `"Gói ... đã hết hạn mức đăng tin (...)"` + `quota_exceeded: true` |
| 403 | Hết tin VIP | `"Gói của bạn đã hết hạn mức tin VIP (...)"` + `quota_exceeded: true` |
| 403 | Free > 3 job active | `"Tài khoản miễn phí chỉ được đăng tối đa 3 tin..."` + `quota_exceeded`, `upgrade_required` |
| 404 | Không có hồ sơ công ty | `"Không tìm thấy hồ sơ doanh nghiệp."` |
| 500 | Lỗi server | |

**Job Creation Flow:**
1. Verify company profile exists & is `approved`
2. Check subscription quota:
   - Free: max 3 active jobs
   - Paid: check `job_posts_used` vs `max_job_posts`, `vip_posts_used` vs `max_vip_posts`
3. Create job, increment usage counters

### PUT `/api/jobs/:id`
**Input (JSON body):** các field optional — `title, description, requirements, benefits, salary_min, salary_max, salary_negotiable, location, job_type, experience_level, vacancies, deadline, category_id, status`.
**Success `200`:** `{ "message": "...", "job": { ... } }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 403 | Không phải chủ sở hữu | `"Bạn không có quyền sửa tin này."` |
| 404 | Job / hồ sơ công ty không tồn tại | `"Không tìm thấy tin tuyển dụng."` / `"Không tìm thấy hồ sơ doanh nghiệp."` |
| 500 | Lỗi server | |

### DELETE `/api/jobs/:id`
**Success `200`:** `{ "message": "Đã xóa tin tuyển dụng." }`
**Errors cần handle:** 403 (không phải chủ sở hữu), 404, 500.

---

## 4. Candidates (`/api/candidates`)

**All endpoints require `candidate` role**

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/me` | ✅ | candidate | Get my profile (includes accessible CV URL) |
| PUT | `/me` | ✅ | candidate | Update profile (full_name, phone, address, birth_date, gender, skills, experience, education) |
| POST | `/me/cv` | ✅ | candidate | Upload CV (PDF/DOCX) → AI extracts text → updates profile fields |
| POST | `/me/avatar` | ✅ | candidate | Upload avatar image |
| GET | `/me/applications` | ✅ | candidate | List my applications (with accessible CV URLs) |
| GET | `/me/saved-jobs` | ✅ | candidate | List saved jobs |
| POST | `/me/saved-jobs/:jobId` | ✅ | candidate | Save a job |
| DELETE | `/me/saved-jobs/:jobId` | ✅ | candidate | Unsave a job |

### GET `/api/candidates/me`
**Success `200`:** candidate profile (kèm `cv_url` đã tạo signed URL nếu là `supabase://...`).
**Errors cần handle:** 404, 500.

### PUT `/api/candidates/me`
**Input (JSON body):** `{ full_name, phone, address, birth_date, gender, skills, experience, education }` (tất cả optional).
**Success `200`:** `{ "message": "...", "profile": { ... } }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | `full_name` rỗng (khi gửi) | `"Họ và tên không được để trống."` |
| 400 | `full_name` > 150 ký tự | `"Họ và tên không được vượt quá 150 ký tự."` |
| 404 | Không có hồ sơ | `"Không tìm thấy hồ sơ ứng viên."` |
| 500 | Lỗi server | |

### POST `/api/candidates/me/cv`
**Input:** `multipart/form-data` — field `cv` (file `.pdf` / `.docx`, tối đa 5MB).
**Success `200`:**
```json
{ "message": "...", "cv_url": "<url|signed url>", "profile": { ... }, "synced_fields": ["skills", "..."],
  "cleared_fields": ["experience"], "analysis": { }, "sync_warning": null }
```
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Không có file | `"Vui lòng chọn tệp CV."` |
| 400 | Sai đuôi file / file quá lớn (multer) | message từ middleware upload |
| 400 | Nội dung file không khớp định dạng | `"Nội dung tệp không khớp với định dạng được phép."` |
| 404 | Không có hồ sơ | `"Không tìm thấy hồ sơ ứng viên."` |
| 500 | Lỗi server (file đã upload sẽ bị xoá nếu chưa commit) | |

**CV Upload Flow:**
1. Upload file → store trong Supabase Storage (hoặc local)
2. Extract text từ PDF/DOCX
3. Call AI service để phân tích CV (fail → `sync_warning`)
4. Extract structured fields (skills, experience, education, ...)
5. Update candidate profile; xoá file CV cũ sau khi commit
6. Trả `synced_fields` + `cleared_fields` + `analysis` + `sync_warning`

### POST `/api/candidates/me/avatar`
**Input:** `multipart/form-data` — field `avatar` (file `.png`/`.jpg`/`.jpeg`/`.webp`, tối đa 2MB).
**Success `200`:** `{ "message": "...", "avatar_url": "<url>" }`
**Errors cần handle:** 400 (thiếu file / sai định dạng), 404, 500.

### GET `/api/candidates/me/applications`
**Success `200`:** mảng applications của ứng viên (kèm thông tin job + company; `cv_url` là signed URL).
**Errors cần handle:** 404, 500.

### GET `/api/candidates/me/saved-jobs`
**Success `200`:** mảng saved jobs (loại bỏ job đã ứng tuyển; kèm `saved_id`, `saved_at`, thông tin công ty).
**Errors cần handle:** 404, 500.

### POST `/api/candidates/me/saved-jobs/:jobId`
**Success `200`:** `{ "message": "Đã lưu tin tuyển dụng!" }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 404 | Job không tồn tại / không active | `"Tin tuyển dụng không tồn tại hoặc đã đóng."` |
| 409 | Đã ứng tuyển tin này | `"Bạn đã ứng tuyển tin này..."` |
| 404 / 500 | Không có hồ sơ / lỗi server | |

### DELETE `/api/candidates/me/saved-jobs/:jobId`
**Success `200`:** `{ "message": "Đã bỏ lưu tin tuyển dụng." }`
**Errors cần handle:** 404, 500.

---

## 5. Companies (`/api/companies`)

### Public
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/:id` | ❌ | - | Get public company profile (only if `approved`) |

### Company (requires `company` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/me/profile` | ✅ | company | Get my company profile |
| PUT | `/me/profile` | ✅ | company | Update profile (company_name, description, website, address, scale, tax_code) |
| POST | `/me/logo` | ✅ | company | Upload company logo |

### GET `/api/companies/:id`
**Success `200`:** company profile (kèm `email`) — **chỉ khi `status === 'approved'`**.
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 404 | Không tồn tại hoặc chưa approved | `"Không tìm thấy doanh nghiệp."` |
| 500 | Lỗi server | |

### GET `/api/companies/me/profile`
**Success `200`:** company profile. **Errors:** 404, 500.

### PUT `/api/companies/me/profile`
**Input (JSON body):** `{ company_name, description, website, address, scale, tax_code }` (optional).
**Success `200`:** `{ "message": "...", "profile": { ... } }`
**Errors cần handle:** 404, 500.

### POST `/api/companies/me/logo`
**Input:** `multipart/form-data` — field `logo` (file `.png`/`.jpg`/`.jpeg`/`.webp`, tối đa 2MB).
**Success `200`:** `{ "message": "...", "logo_url": "<url>" }`
**Errors cần handle:** 400 (thiếu file / sai định dạng), 404, 500.

---

## 6. Applications (`/api/applications`)

### Candidate (requires `candidate` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| POST | `/:jobId` | ✅ | candidate | Apply to job (upload CV or use profile CV) |

### Company (requires `company` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/stats` | ✅ | company | Dashboard stats: count by status |
| GET | `/job/:jobId` | ✅ | company | List applications for a job (filter: status, sort, search, skill, pagination) |
| PUT | `/:id/status` | ✅ | company | Update application status with validation |
| GET | `/:id/history` | ✅ | company | Get status change history for an application |

### POST `/api/applications/:jobId`
**Input:** `multipart/form-data` — field `cv` (optional, `.pdf`/`.docx` ≤5MB) + form field `cover_letter`.
**Success `201`:** `{ "message": "Ứng tuyển thành công!", "applicationId": 1 }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Không có CV (không upload, profile cũng chưa có CV) | `"Vui lòng tải CV lên trước khi ứng tuyển."` |
| 400 | Sai định dạng file / quá lớn (multer) | message từ middleware upload |
| 404 | Không có hồ sơ ứng viên | `"Không tìm thấy hồ sơ ứng viên."` |
| 404 | Job không tồn tại / không active | `"Tin tuyển dụng không tồn tại hoặc đã đóng."` |
| 409 | Đã ứng tuyển | `"Bạn đã ứng tuyển vào tin này rồi."` |
| 500 | Lỗi server (CV upload sẽ bị xoá nếu chưa tạo application) | |

**Apply Flow:**
1. Verify candidate profile exists
2. Verify job exists & is `active`
3. Check not already applied
4. Use uploaded CV or profile CV (required)
5. Create application with `pending` status
6. Remove from saved jobs if present

### GET `/api/applications/stats`
**Success `200`:** mảng `[{ "status": "pending", "count": 3 }, ...]` theo từng status.
**Errors cần handle:** 404, 500.

### GET `/api/applications/job/:jobId`
**Query params:** `status` (`pending|reviewing|interview|accepted|rejected`), `sort` (`newest`|`oldest`|`ai_desc`, mặc định `newest`), `search`, `skill`, `page` (≥1), `limit` (1–100, mặc định 20).
**Success `200`:**
```json
{ "applications": [ { "id": 1, "status": "pending", "applied_at": "...", "cv_url": "<signed>",
                      "display_name": "...", "email": "...", "phone": "...", "skills": "...", "avatar_url": null } ],
  "total": 5, "counts": { "pending": 3, "reviewing": 2 }, "page": 1, "limit": 20, "totalPages": 1 }
```
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | `status` filter không hợp lệ | `"Bộ lọc trạng thái không hợp lệ."` |
| 403 | Không phải công ty sở hữu job | `"Bạn không có quyền xem ứng viên của tin này."` |
| 404 | Job / hồ sơ công ty không tồn tại | |
| 500 | Lỗi server | |

### PUT `/api/applications/:id/status`
**Input (JSON body):**
```json
{ "status": "reviewing", "note": "optional ≤1000 ký tự", "confirm_reopen": false }
```
**Success `200`:**
```json
{ "message": "Đã cập nhật trạng thái ứng viên." }
```
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | `status` không hợp lệ | `"Trạng thái không hợp lệ. Cho phép: pending, reviewing, ..."` |
| 400 | `rejected` mà thiếu note (min 3 ký tự) | `"Vui lòng nhập lý do từ chối ứng viên."` |
| 400 | note > 1000 ký tự | `"Ghi chú trạng thái không được vượt quá 1000 ký tự."` |
| 403 | Không phải công ty sở hữu | `"Bạn không có quyền cập nhật hồ sơ ứng tuyển này."` |
| 404 | Application / hồ sơ công ty không tồn tại | |
| 409 | Transition không hợp lệ | `"Không thể chuyển trực tiếp từ X sang Y."` + `allowed_statuses: [...]` |
| 409 | Status terminal (`accepted`/`rejected`) mà thiếu `confirm_reopen` | `"Hồ sơ đã kết thúc. Cần xác nhận mở lại..."` + `confirmation_required: true` |
| 500 | Lỗi server | |

**Application Status Flow:**
```
pending → reviewing → interview → accepted
                    ↓
                 rejected
```
- Terminal statuses (`accepted`, `rejected`) require `confirm_reopen=true` to change
- `rejected` requires note (min 3 chars)
- Chuyển sang trạng thái giống hiện tại → `200` (idempotent, không ghi history)

### GET `/api/applications/:id/history`
**Success `200`:** mảng `[{ id, application_id, from_status, to_status, note, changed_by_user_id, changed_at, changed_by_email }]` (mới nhất trước).
**Errors cần handle:** 403 (không phải chủ sở hữu), 404, 500.

---

## 7. Admin (`/api/admin`)

**All endpoints require `admin` role**

### Dashboard & Stats
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/stats` | Platform statistics |

### Company Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/companies` | List all companies |
| PUT | `/companies/:id/approve` | Approve company (status → `approved`) |
| PUT | `/companies/:id/reject` | Reject company (status → `rejected`) |

### User Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/users` | List all users |
| PUT | `/users/:id/status` | Update user status (active/banned) |
| GET | `/candidates` | List all candidates |

### Job Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/jobs` | List all jobs (admin view) |
| DELETE | `/jobs/:id` | Delete any job |

### Category Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/categories` | List categories |
| POST | `/categories` | Create category (auto-generates slug) |
| DELETE | `/categories/:id` | Delete category |

### Revenue & Payments
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/revenue` | Revenue statistics |
| GET | `/payments` | List all payments (filter by status) |
| PUT | `/payments/:id/approve` | Approve payment → create subscription |
| PUT | `/payments/:id/reject` | Reject payment |

### GET `/api/admin/stats`
**Success `200`:** `{ totalUsers, totalCompanies, pendingCompanies, totalCandidates, totalJobs, activeJobs, totalApplications }`
**Errors cần handle:** 500.

### GET `/api/admin/companies`
**Query:** `status` (optional filter). **Success `200`:** mảng companies (kèm `email`). **Errors:** 500.

### PUT `/api/admin/companies/:id/approve`
**Success `200`:** `{ "message": "Đã duyệt hồ sơ doanh nghiệp." }`
**Errors cần handle:** 500. *(Lưu ý: chưa có kiểm tra 404 nếu company không tồn tại — cần handle khi cần.)*

### PUT `/api/admin/companies/:id/reject`
**Success `200`:** `{ "message": "Đã từ chối hồ sơ doanh nghiệp." }`
**Errors cần handle:** 500. *(Lưu ý: chưa có kiểm tra 404.)*

### GET `/api/admin/users`
**Success `200`:** mảng `{ id, email, role, status, created_at }`. **Errors:** 500.

### PUT `/api/admin/users/:id/status`
**Input (JSON body):** `{ "status": "active" | "banned" }`
**Success `200`:** `{ "message": "Đã cập nhật trạng thái tài khoản." }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | status không phải `active`/`banned` | `"Trạng thái chỉ có thể là 'active' hoặc 'banned'."` |
| 500 | Lỗi server | |

### GET `/api/admin/candidates`
**Success `200`:** mảng candidates (kèm `email`, `account_status`). **Errors:** 500.

### GET `/api/admin/jobs`
**Success `200`:** mảng tất cả jobs (kèm `company_name`, `company_status`). **Errors:** 500.

### DELETE `/api/admin/jobs/:id`
**Success `200`:** `{ "message": "Đã xóa tin tuyển dụng." }`
**Errors cần handle:** 500. *(Lưu ý: chưa có kiểm tra 404.)*

### GET `/api/admin/categories`
**Success `200`:** mảng categories. **Errors:** 500.

### POST `/api/admin/categories`
**Input (JSON body):** `{ "name": "..." }` → slug tự sinh (bỏ dấu, lowercase, `-` thay khoảng trắng).
**Success `201`:** `{ "message": "Đã thêm ngành nghề mới.", "id": 1 }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Thiếu `name` | `"Vui lòng nhập tên ngành nghề."` |
| 500 | Lỗi server | |

### DELETE `/api/admin/categories/:id`
**Success `200`:** `{ "message": "Đã xóa ngành nghề." }`
**Errors cần handle:** 500. *(Lưu ý: chưa có kiểm tra 404; FK constraint có thể gây 500 nếu category đang được dùng.)*

### GET `/api/admin/revenue`
**Success `200`:**
```json
{ "totalRevenue": 0, "monthRevenue": 0, "activeSubscriptions": 0, "pendingPayments": 0,
  "monthlyRevenue": [{ "month": "2026-07", "revenue": 0, "count": 0 }],
  "byPackage": [{ "name": "...", "code": "...", "count": 0, "revenue": 0 }] }
```
**Errors cần handle:** 500.

### GET `/api/admin/payments`
**Query:** `status` (optional). **Success `200`:** mảng payments (kèm `company_name`, `email`, `package_name`).
**Errors cần handle:** 500.

### PUT `/api/admin/payments/:id/approve`
**Success `200`:** `{ "message": "Đã xác nhận thanh toán và kích hoạt gói ... cho ..." }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Không phải `pending` | `"Giao dịch này không ở trạng thái chờ duyệt."` |
| 400 | Đã hết hạn (`expires_at <= now`) | `"Đơn thanh toán đã hết hạn và không thể kích hoạt."` (chuyển status → `failed`) |
| 404 | Không tồn tại | `"Không tìm thấy giao dịch."` |
| 409 | Xử lý đồng thời (status đã đổi) | `"Giao dịch vừa được xử lý bởi một yêu cầu khác."` |
| 500 | Lỗi server (rollback payment về `pending` nếu tạo subscription fail) | |

**Admin Approval Flow:**
1. Admin views pending payments
2. Admin approves → status `pending` → `completed` (atomic `updateStatusIfCurrent`)
3. Creates subscription record with duration (`started_at = NOW()`, `expires_at = NOW() + duration_days`)
4. Subscription activates features (job quota, CV search, etc.)

### PUT `/api/admin/payments/:id/reject`
**Success `200`:** `{ "message": "Đã từ chối giao dịch." }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Không phải `pending` | `"Chỉ có thể từ chối giao dịch đang chờ duyệt."` |
| 404 | Không tồn tại | `"Không tìm thấy giao dịch."` |
| 409 | Xử lý đồng thời | `"Giao dịch vừa được xử lý bởi một yêu cầu khác."` |
| 500 | Lỗi server | |

---

## 8. Categories (`/api/categories`)

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/` | ❌ | - | List all categories (public) |
| GET | `/` | ✅ | admin | List categories (admin, xem mục 7) |
| POST | `/` | ✅ | admin | Create category (admin, xem mục 7) |
| DELETE | `/:id` | ✅ | admin | Delete category (admin, xem mục 7) |

### GET `/api/categories`
**Success `200`:** mảng categories (sắp xếp theo tên). **Errors cần handle:** 500.

---

## 9. Packages & Payments (`/api/payments`)

> Lưu ý: danh sách gói nằm tại **`GET /api/payments/packages`** (mount của `paymentRoutes` là `/api/payments`), không phải `/api/packages`.

### Public
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/packages` | ❌ | - | List all service packages |
| GET | `/checkout-config` | ❌ | - | Get checkout config (bank info, terms versions) |

### Company (requires `company` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| POST | `/purchase` | ✅ | company | Purchase package (bank transfer) |
| GET | `/my` | ✅ | company | My payment history |
| GET | `/subscription` | ✅ | company | Current active subscription |
| GET | `/history` | ✅ | company | Subscription history |
| GET | `/:id` | ✅ | company | View payment detail + bank transfer instructions |

### GET `/api/payments/packages`
**Success `200`:** mảng packages `is_active = true`, sắp theo `sort_order`.
**Errors cần handle:** 500.

### GET `/api/payments/checkout-config`
**Success `200`:**
```json
{ "payment_methods": ["bank_transfer"], "terms_version": "2026-07-21", "privacy_version": "2026-07-21",
  "payment_window_hours": 24, "bank_configured": true,
  "bank": { "id": "...", "name": "...", "account_name": "...", "branch": "..." } }
```

### POST `/api/payments/purchase`
**Input (JSON body):**
```json
{ "package_id": 2, "payment_method": "bank_transfer",
  "terms_accepted": true, "terms_version": "2026-07-21", "privacy_version": "2026-07-21" }
```
**Success `201` (tạo mới) hoặc `200` (tái sử dụng đơn pending cùng gói + cùng version):**
```json
{ "message": "...", "reused": false,
  "payment_id": 1, "transaction_code": "JL...", "status": "pending",
  "amount": 500000, "expires_at": "...", "created_at": "...", "paid_at": null,
  "package": { "id": 2, "name": "...", "code": "...", "duration_days": 30 },
  "bank_info": { "bank_id": "...", "bank": "...", "branch": "...", "account_number": "...",
                 "account_name": "...", "amount": 500000, "content": "JOBLINK JL...", "qr_url": "https://img.vietqr.io/..." } }
```
- `bank_info` chỉ có khi `status === 'pending'` (kể cả khi hết hạn → `status` hiển thị là `expired`).
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Thiếu `package_id` | `"Vui lòng chọn gói dịch vụ."` |
| 400 | `payment_method` khác `bank_transfer` | `"Phương thức thanh toán này chưa được hỗ trợ..."` |
| 400 | `terms_accepted !== true` | `"Bạn cần đồng ý với Điều khoản dịch vụ..."` |
| 400 | Gói là `free` | `"Gói Miễn phí không cần thanh toán."` |
| 403 | Công ty chưa `approved` | `"Hồ sơ doanh nghiệp chưa được Admin duyệt."` |
| 404 | Công ty / gói không tồn tại hoặc không active | |
| 409 | `terms_version`/`privacy_version` không khớp hiện tại | `"Điều khoản đã được cập nhật..."` |
| 503 | Chưa cấu hình ngân hàng | `"Hệ thống chưa cấu hình tài khoản nhận thanh toán..."` |
| 500 | Lỗi server | |

**Purchase Flow:**
1. Verify company profile exists & is `approved`
2. Verify package exists, is active, not `free`
3. Check for reusable pending payment (same package, same terms version)
4. Create payment record with `expires_at` (24 giờ)
5. Return VietQR info + transaction code for bank transfer

### GET `/api/payments/:id`
**Success `200`:** payment payload (xem mô tả ở `/purchase`; `bank_info` chỉ khi pending).
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 404 | Không tồn tại hoặc không thuộc công ty | `"Không tìm thấy đơn thanh toán."` |
| 500 | Lỗi server | |

### GET `/api/payments/my`
**Success `200`:** mảng payments của công ty (status đã tính hiệu lực — `pending` quá hạn hiển thị `expired`).
**Errors cần handle:** 404, 500.

### GET `/api/payments/subscription`
**Success `200`:** subscription active hiện tại (kèm `package_name`, `max_job_posts`, `max_vip_posts`, `can_search_cv`, `max_cv_views`) hoặc `null`.
**Errors cần handle:** 404, 500.

### GET `/api/payments/history`
**Success `200`:** mảng lịch sử subscriptions của công ty. **Errors cần handle:** 404, 500.

---

## 10. CV Search (`/api/cv-search`)

**Requires `company` role + Pro/Enterprise subscription with `can_search_cv=true`**

| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/` | ✅ | company | Search candidates (keyword, location, gender, pagination) - hides contact info |
| GET | `/:id` | ✅ | company | View candidate detail (increments CV view quota) |

### GET `/api/cv-search`
**Query params:** `keyword`, `location`, `gender`, `page` (mặc định 1), `limit` (mặc định 10).
**Success `200`:**
```json
{ "candidates": [ { "id": 1, "full_name": "...", "address": "...", "gender": "...", "skills": "...",
                    "experience": "...", "education": "...", "avatar_url": null, "created_at": "...",
                    "phone": null, "email": null, "cv_url": null } ],
  "total": 3, "page": 1, "totalPages": 1, "cv_views_used": 1, "cv_views_limit": 50 }
```
> **Bảo mật:** list không trả `phone`, `email`, `cv_url` (bị set `NULL`).
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 403 | Không có subscription hoặc `can_search_cv = false` | `"Tính năng Kho CV chỉ dành cho gói Pro và Enterprise..."` + `upgrade_required: true` |
| 403 | Hết quota CV (`cv_views_used >= max_cv_views`, trừ `max_cv_views = 999` = unlimited) | `"Bạn đã xem hết ... CV..."` + `quota_exceeded: true` |
| 404 | Không có hồ sơ công ty | |
| 500 | Lỗi server | |

### GET `/api/cv-search/:id`
**Success `200`:** `{ "candidate": { ...toàn bộ profile, kèm email, cv_url signed }, "cv_views_used": n+1, "cv_views_limit": ... }` — **tăng quota lên 1.**
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 403 | Không có subscription / `can_search_cv = false` | `"Tính năng Kho CV chỉ dành cho gói Pro và Enterprise."` + `upgrade_required` |
| 403 | Hết quota | `"Bạn đã xem hết ... CV trong tháng này."` + `quota_exceeded` |
| 404 | Không tồn tại / không `is_searchable` | `"Không tìm thấy ứng viên."` |
| 500 | Lỗi server | |

**Quota Check:**
- Search: checks `cv_views_used` < `max_cv_views` (or unlimited if 999)
- Detail view: increments `cv_views_used` on each view
- Free/Starter packages: `can_search_cv = false` → 403

---

## 11. AI Services (`/api/ai`)

### Public
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/health` | ❌ | - | Check AI service status |
| POST | `/chat` | ❌ | - | Chatbot (no auth required) |

### Candidate (requires `candidate` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/match/:jobId` | ✅ | candidate | Match my CV against a specific job |
| GET | `/recommend` | ✅ | candidate | Get job recommendations for me |
| GET | `/analyze-cv` | ✅ | candidate | Analyze my own CV |

### Admin (requires `admin` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/analyze-cv/:candidateId` | ✅ | admin | Analyze specific candidate's CV |

### Company/Admin (requires `company` hoặc `admin` role)
| Method | Endpoint | Auth | Role | Description |
|--------|----------|------|------|-------------|
| GET | `/analyze-application/:applicationId` | ✅ | company, admin | Analyze CV from an application |

> Lưu ý: `GET /analyze-cv/:candidateId` hiện **chỉ cho `admin`** (không cho company).

### GET `/api/ai/health`
**Success `200`:**
```json
{ "online": true, "...": "payload từ AI service" }
// hoặc khi AI offline:
{ "online": false, "message": "Dịch vụ AI chưa sẵn sàng hoặc cấu hình kết nối chưa đúng." }
```
(Endpoint này không bao giờ trả lỗi HTTP.)

### POST `/api/ai/chat`
**Input (JSON body):**
```json
{ "message": "...", "history": [ { "role": "user|assistant", "content": "..." } ] }
```
- `history` optional, tối đa 8 message gần nhất, mỗi content ≤800 ký tự.
**Success `200`:** response từ AI service.
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | Thiếu `message` | `"Vui lòng nhập tin nhắn."` |
| 503 | AI service offline / timeout / cấu hình sai | `{ "message": "...", "ai_offline": true }` |
| 500 | Lỗi server | |

### GET `/api/ai/match/:jobId`
**Success `200`:** `{ "score": 75, "label": "...", "feedback": "...", "input_source": "cv|profile", "cv_read_warning": null }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | CV/profile quá ít thông tin (< 20 ký tự) | `"Vui lòng tải CV PDF/DOCX hoặc cập nhật kỹ năng..."` |
| 404 | Không có hồ sơ ứng viên / job không tồn tại | |
| 503 | AI offline | `{ "message": "...", "ai_offline": true }` |
| 500 | Lỗi server | |

### GET `/api/ai/recommend`
**Success `200`:**
```json
{ "recommendations": [ { "score": 80, "job_id": 1, "job": { ...toàn bộ job } } ],
  "backend": "...", "input_source": "cv|profile", "cv_read_warning": null }
```
- Backend lấy 30 job active gần nhất → AI chấm điểm → lọc `score >= 30` → tối đa 8.
**Errors cần handle:** 400 (CV quá ít thông tin), 404, 503 (`ai_offline: true`), 500.

### GET `/api/ai/analyze-cv`
**Success `200`:** `{ "skills": [...], "experience": [...], "education": [...], "strengths": "...", "weaknesses": "...", "recommendations": [...], "input_source": "...", "cv_read_warning": null }`
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | CV/hồ sơ quá ít thông tin (< 30 ký tự) | message kèm warning |
| 404 | Không có hồ sơ | |
| 503 / 500 | AI offline / lỗi server | |

### GET `/api/ai/analyze-cv/:candidateId` *(admin only)*
**Success `200`:** `{ "candidate_name": "...", ...phân tích, "input_source": "...", "cv_read_warning": null }`
**Errors cần handle:** 400 (thiếu thông tin), 404 (không tìm thấy ứng viên), 503 (`ai_offline`), 500.

### GET `/api/ai/analyze-application/:applicationId`
**Success `200`:**
```json
{ "candidate_name": "...", "...phân tích CV...", "match_score": 80, "match_label": "...",
  "input_source": "...", "cv_read_warning": null }
```
- Đồng thời lưu `ai_score` / `ai_label` / `ai_analyzed_at` vào application (phục vụ sort `ai_desc`).
**Errors cần handle:**
| Status | Điều kiện | Response |
|--------|-----------|----------|
| 400 | CV/hồ sơ quá ít thông tin | |
| 403 | Company không phải chủ sở hữu application | `"Bạn không có quyền phân tích đơn ứng tuyển này."` |
| 404 | Application / ứng viên không tồn tại | |
| 503 / 500 | AI offline / lỗi server | |

**AI Service Flow:**
1. Backend calls Flask AI service (port 5000) via `aiServiceClient`
2. Handles AI service unavailable gracefully (returns 503 with `ai_offline: true`)
3. Candidate CV text extracted from stored CV or profile
4. Job data fetched from database
5. AI returns match score, recommendations, or analysis

---

## Authentication Middleware Flow

```
Request → verifyToken (JWT decode) → req.user = {id, role, email}
         → requireRole('role1', 'role2') → check req.user.role in allowedRoles
         → Controller
```

**Error Responses (toàn cục):**
| Status | Mô tả | Message |
|--------|-------|---------|
| 400 | Dữ liệu gửi lên không đúng JSON | `"Dữ liệu gửi lên không đúng định dạng JSON."` (middleware trong `server.js`) |
| 401 | Thiếu / sai / hết hạn token | `"Bạn chưa đăng nhập hoặc thiếu token."` / `"Token không hợp lệ hoặc đã hết hạn."` |
| 401 | Chưa đăng nhập (requireRole nhưng không có `req.user`) | `"Bạn chưa đăng nhập."` |
| 403 | Role không được phép | `"Bạn không có quyền truy cập chức năng này."` |
| 404 | Resource not found | message theo từng endpoint |
| 409 | Conflict (đã ứng tuyển, transition không hợp lệ, trùng email, ...) | message theo từng endpoint |
| 500 | Server error | `"Đã xảy ra lỗi không mong muốn trên server."` (fallback trong `server.js`) |
| 503 | AI service unavailable | `{ "message": "...", "ai_offline": true }` |

---

## Data Flow Summary

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Client    │────▶│  Express    │────▶│  Controllers│
│  (Frontend) │     │  (Routes)   │     │  (Logic)    │
└─────────────┘     └─────────────┘     └──────┬──────┘
                                               │
                    ┌──────────────────────────┼──────────────────────────┐
                    ▼                          ▼                          ▼
             ┌─────────────┐           ┌─────────────┐           ┌─────────────┐
             │   Models    │           │  Services   │           │   External  │
             │  (DB Ops)   │           │ (Storage,   │           │   Services  │
             │             │           │  AI Client, │           │  (AI Flask, │
             │             │           │  Mail, etc) │           │   Supabase) │
             └─────────────┘           └─────────────┘           └─────────────┘
```

---

## Key Business Rules

1. **Company Approval**: Companies must be `approved` by admin to post jobs & mua gói
2. **Subscription Quotas**: Job posts, VIP posts, CV views limited by package (`max_job_posts`, `max_vip_posts`, `max_cv_views`; `999` = unlimited)
3. **Application Pipeline**: Strict status transitions enforced (`allowed_statuses`), terminal status cần `confirm_reopen`
4. **CV Search**: Only Pro/Enterprise packages (`can_search_cv = true`), quota tracked per month, contact info bị ẩn ở list
5. **Payment**: Bank transfer only, admin manually approves after verification; đơn `pending` hết hạn 24h → hiển thị `expired`
6. **AI Features**: Graceful degradation when AI service offline (`ai_offline: true`)
7. **OAuth**: Supports Google, GitHub, Facebook; provider chưa cấu hình → redirect `login.html?error=provider_not_configured`
8. **File Storage**: Supabase Storage cho CV (private, signed URL), avatars/logos (public); fallback local `/uploads` khi chưa cấu hình Supabase

## Ghi chú kiểm tra / điểm cần xử lý thêm

- `GET /api/payments/packages` (thực tế) thay vì `/api/packages` như ghi trước đây.
- `GET /api/ai/analyze-cv/:candidateId` chỉ cho `admin`, không cho `company` (khác tiêu đề section).
- Các endpoint admin `approve/reject company`, `deleteAnyJob`, `deleteCategory` chưa trả `404` khi id không tồn tại.
- `deleteCategory` có thể lỗi 500 khi category đang được tham chiếu bởi jobs (FK constraint) — cần xử lý bắt lỗi ràng buộc để trả message thân thiện.
- Lỗi nội dung file không khớp định dạng (magic bytes) từ `storageService.trustedContentType` hiện bị controller bắt thành `500` — nên đổi thành `400`.
