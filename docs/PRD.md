# Smart Notes Hub
## Product Requirements Document (PRD)
### Version 1.0
### Date: 2026-03-02

## 1. Product Overview
Smart Notes Hub is an offline-first, dual-mode (Professional and Personal) intelligent note-taking Android application that converts thoughts into trackable actions. It links notes to people, forums (meetings), follow-ups, reminders, and recurring obligations, then surfaces clear daily execution views.

## 2. Goals and Success Metrics
### 2.1 Goals
- Capture ideas in under 10 seconds.
- Convert notes into follow-ups with reminders in under 20 seconds.
- Support structured professional meeting workflows and personal life tracking in one app.
- Ensure user data can be restored to a new device with minimal friction.

### 2.2 MVP Success Metrics
- Day-7 retention: >= 30%
- Note-to-follow-up conversion rate: >= 25%
- Reminder delivery success: >= 98%
- Backup restore success on new device: >= 95%

## 3. User Personas
- Professional user: tracks meeting outcomes, owners, and deadlines across people/forums.
- Personal user: manages shopping, bills, events, and recurring obligations.
- Hybrid user: switches modes daily and expects a seamless unified system.

## 4. Scope
### 4.1 MVP In Scope
- Authentication: Google Sign-In and Mobile OTP
- Notes CRUD with context/type metadata
- People and Forum tagging
- Follow-ups with due dates and reminders
- Monthly/Yearly recurrence with next-instance generation
- Encrypted local storage
- Google Drive backup and restore prompt on new device

### 4.2 Post-MVP
- AI daily summaries and productivity insights
- Advanced analytics reports
- Attachments and voice notes
- Multi-device cloud sync

## 5. Functional Requirements
### 5.1 Authentication and Identity
- Users can sign in with Google OAuth.
- Users can sign in with OTP (phone verification flow).
- App stores user profile and stable `user_id` for multi-user readiness.

### 5.2 Notes System
Each note includes:
- `id`, `user_id`, `title`, `description`, `context` (professional|personal), `type` (discussion|task|checklist|event|recurring)
- Optional: attachments, voice note metadata
- Status lifecycle: open, in_progress, completed, archived
- Timestamps: created_at, updated_at, completed_at

### 5.3 Professional Mode
- Tag one note to many people.
- Tag one note to many forums.
- Track completion independently per person and per forum for the same note.
- Meeting view shows forum-specific pending, overdue, completed counts.

### 5.4 Personal Mode
- Checklist management with item-level completion.
- Grocery-style quick add/check workflows.
- Event and bill reminders with due dates.
- Recurring template support (monthly, yearly, custom intervals).

### 5.5 Follow-up System
- Create multiple follow-ups from one note.
- Assign follow-up to self or tagged person.
- Set due date/time and reminder schedule.
- Reminder notification retries on transient failures.

### 5.6 Recurring Engine
- Support monthly, yearly, and custom recurrence rules.
- Auto-create next occurrence when current instance completes.
- Preserve history of all generated instances and completion timestamps.

### 5.7 Reporting
- Monthly completion report.
- Overdue report.
- Basic productivity summary (completed vs created, by context).

## 6. Non-Functional Requirements
- Offline-first behavior; core features must work without network.
- AES-256 encrypted local database.
- Encryption keys managed through Android Keystore.
- MVVM + Clean Architecture.
- Background tasks via WorkManager.
- Feature-flag compatibility for premium rollout.

## 7. Technical Architecture
### 7.1 Android (MVP)
- Kotlin + Jetpack Compose UI
- Room database + SQLCipher encryption layer
- Repository pattern for data abstraction
- WorkManager for reminders and recurrence jobs
- Google Drive API for backup and restore

### 7.2 Future Web (Vercel Compatible)
- Next.js App Router + TypeScript + Tailwind
- Serverless route handlers for APIs
- Auth via OAuth provider
- Prisma ORM with PostgreSQL/Supabase (or Firebase adapter)
- Environment-managed secrets for deployment on Vercel

## 8. Logical Data Model (MVP)
- `users`
- `notes`
- `people`
- `forums`
- `note_people` (many-to-many)
- `note_forums` (many-to-many)
- `followups`
- `recurrence_templates`
- `recurrence_instances`
- `reminders`
- `backups`

## 9. Security and Compliance
- Encrypt data at rest using AES-256.
- Store secrets/keys in Android Keystore only.
- Token/session storage via secure platform APIs.
- Backup payload must be encrypted before upload.

## 10. Backup and Restore Requirements
- Trigger manual backup anytime.
- Run periodic backup when network + charging constraints are met.
- On login from new device, detect backup existence and prompt restore.
- Restore must preserve IDs/relationships across notes, follow-ups, people, and forums.

## 11. API Surface (Future-ready)
- `POST /auth/login`
- `GET/POST /notes`
- `GET/POST /people`
- `GET/POST /forums`
- `GET/POST /followups`
- `GET/POST /recurrence`
- `POST /backup`
- `POST /restore`

## 12. Milestones
1. Foundation (Auth, encrypted DB, base note CRUD)
2. Tagging (People, Forums, views)
3. Follow-ups + reminders
4. Recurrence engine
5. Backup/Restore + hardening
6. Beta QA and instrumentation

## 13. Acceptance Criteria (MVP)
- User can create/edit/delete notes in both contexts offline.
- User can tag notes to people/forums and view filtered queues.
- User receives due reminders even after device reboot.
- Completing recurring item generates next valid instance.
- New-device login detects and restores encrypted backup.
- No plaintext sensitive note content stored outside encrypted DB.

## 14. Risks and Mitigations
- Reminder reliability across OEM battery optimizations: add user education and fallback scheduling.
- Backup schema drift: version backup payloads and support migration.
- Complex dual-mode UX: keep mode-specific home views and shared composer.

## 15. Open Questions
- OTP provider choice and regional coverage.
- AI summary provider, cost limits, and privacy posture.
- Initial analytics stack (self-hosted vs managed).
