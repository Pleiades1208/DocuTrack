# DocuTrack
# DocuTrack

**Online Document Request & Tracking System**

DocuTrack lets students and alumni request official school documents online, pay by uploading proof of payment, and track each request until pickup. Registrar staff verify payments and process requests from one dashboard, and administrators manage document fees, staff accounts, the campus schedule and reports.

## Features

**Students and alumni**
- Register, sign in, and request documents with a live fee total
- Pay to the school account shown on screen, then upload a reference number and receipt (PNG/JPG, up to 5 MB)
- Track each request with a progress tracker, see rejection reasons, and resubmit payment proof
- See the pickup schedule and print or save a request slip as PDF
- View the campus schedule (open days and hours)

**Registrar**
- Dashboard with status filters and counts
- Review payment proofs, approve or reject (with a reason)
- Schedule pickup (validated against campus hours), reschedule, and mark requests as released
- Per-request history of staff actions

**Administrator**
- Add, edit and remove document types and fees (existing requests keep their original fee)
- Create and remove staff accounts
- Edit the campus schedule
- Activity log of staff actions
- Reports: totals, requests by status, most requested documents, monthly trend, unresolved requests (printable)

**General**
- Separate sign-in tabs for students/alumni and staff
- Role-based access control
- Light and dark mode, show/hide password
- Works offline once built (Bootstrap, icons and fonts are bundled)

## Screenshots

## Screenshots

### Login Page
![Login Page](docutrack/screenshots/login.png)

### Student Dashboard
![Student Dashboard](docutrack/screenshots/student-dashboard.png)

### Registrar Dashboard
![Registrar Dashboard](docutrack/screenshots/registrar-dashboard.png)

### Admin Dashboard
![Admin Dashboard](docutrack/screenshots/admin-dashboard.png)

### Statistics
![Statistics](docutrack/screenshots/statistics.png)

## Tech stack

| Layer | Technology |
|---|---|
| Language / build | Java 17, Maven (Maven Wrapper included) |
| Framework | Spring Boot (Spring MVC, Spring Security, Spring Data JPA / Hibernate) |
| Pages | Thymeleaf, Bootstrap 5.3, Bootstrap Icons, Inter font |
| Database | H2 (embedded, file mode) |
| File storage | Receipt images in the `uploads/` folder |

## Prerequisites

- **JDK 17** (check with `java -version`)
- A modern browser
- Port **8080** free
- Internet connection for the first build only (Maven downloads libraries)
- Git (optional, for cloning)

## Getting started

```bash
git clone https://github.com/<your-username>/<your-repo>.git
cd <your-repo>
```

Go into the folder that contains `pom.xml` (it may be a nested `docutrack` folder), then run:

```bash
# Windows
.\mvnw.cmd clean spring-boot:run

# macOS / Linux
./mvnw clean spring-boot:run
```

When you see `Started DocutrackApplication`, open **http://localhost:8080**. Stop the server with `Ctrl+C`.

## Default accounts

| Role | Email | Password | Sign in at |
|---|---|---|---|
| Administrator | `admin@docutrack.com` | `admin123` | `/staff/login` |
| Registrar | `registrar@docutrack.com` | `registrar123` | `/staff/login` |
| Student / Alumni | create your own | - | `/register`, then `/login` |

> These accounts are for demonstration only. Change them before any real use.

A fresh start also creates five sample document types and a campus schedule (Mon-Fri, 8:00 AM-5:00 PM; closed on weekends).

## Quick walkthrough

1. Register a student account and sign in on the **Student / Alumni** tab.
2. Choose **New request**, pick a document, copies and purpose, and submit.
3. On the request page, follow *How to pay*, then upload the reference number and receipt.
4. In another browser window, sign in on the **Staff** tab as the registrar, open the request, and click **Payment is valid**.
5. Choose a pickup date and time and mark the request ready, then mark it released after pickup.
6. Open **Reports** and the admin **Activity log** to see the results.

## Configuration

Edit `src/main/resources/application.properties` and restart.

| Setting | Purpose |
|---|---|
| `app.payment.bank-name`, `app.payment.account-name`, `app.payment.account-number`, `app.payment.note` | Payment details shown to students |
| `app.upload-dir` | Folder for receipt images (default `uploads`) |
| `spring.servlet.multipart.max-file-size` | Largest receipt allowed (default 5MB) |
| `server.port` | Add this line to change the port |

## Using it from another device

Run DocuTrack on one computer, find its IPv4 address with `ipconfig`, allow Java through the firewall on private networks, then open `http://<that-address>:8080` from another device on the same network. A phone hotspot works if school Wi-Fi blocks device-to-device traffic.

## Build a runnable JAR

```bash
.\mvnw.cmd clean package -DskipTests
java -jar target\docutrack-0.0.1-SNAPSHOT.jar
```

The `data/` and `uploads/` folders are created in the folder you start the JAR from.

## Project structure

```
src/main/
  java/com/docutrack/docutrack/
    config/        security, seed data, payment settings
    controller/    web controllers
    dto/           form objects
    model/         JPA entities
    repository/    Spring Data repositories
    service/       file storage, activity log
  resources/
    application.properties
    static/        css, js, bundled Bootstrap, icons and font
    templates/     Thymeleaf pages
```

## Data

The database is the file `data/docutrack.mv.db` and the receipts are in `uploads/`. Back up both together. To reset, stop the app, delete both folders, and start again.

Tables: `users`, `document_type`, `document_request`, `payment`, `schedule_day`, `activity_log`.

## Security notes

- Passwords are stored as BCrypt hashes
- Role-based access, plus ownership checks (a student can only open their own requests, receipts and slips)
- CSRF protection on all forms
- Receipt uploads limited to PNG/JPG, 5 MB, and stored under random names
- The H2 console (`/h2-console`) is admin-only. Disable it in production with `spring.h2.console.enabled=false`

## Known limitations

- No email/SMS notifications
- No change-password or forgot-password page
- No search or pagination on lists
- Payments are verified manually (no payment gateway)
- Embedded H2 database; use MySQL or PostgreSQL for production
- Sessions are kept in memory, so a restart signs everyone out

## Documentation

See `docs/DocuTrack_User_Manual.pdf` for the full user manual.

## AI Usage and Acknowledgment

AI tools were used as additional resources throughout the planning and development of DocuTrack.

**ChatGPT (OpenAI)** was mainly used to help establish the initial project outline, organize system features, and understand the technologies and concepts needed for development. It also helped explain topics such as Java, Spring Boot, Spring Security, database management, and MVC architecture, especially when learning how to implement different parts of the system.

**Claude (Anthropic)** was used as a coding assistant during development. It helped with code suggestions, implementation approaches, debugging, and improving certain parts of the application.

Both tools served as references and learning assistants throughout the project. The development process involved reviewing, understanding, testing, and adjusting the suggested solutions to fit DocuTrack's actual requirements.

## Team

<!-- 
Group 2: 
Del Rosario, Shawn Cedric (Main Developer/System Architect)
Esguerra, Genezide (UI/UX Designer)
Gallos, Edgardo (Documentation Specialist)
Malabanan, Rayven (Quality Assurance Tester)
Salcedo, Mark Angelo (Requirements Analyst)
Vierneza, Dennis (Project Coordinator)

-->

## License

<!-- A Finals Project under the supervision of Polytechnic Universirty of the Philippines San Pedro Campus-->
