# Blood Bank Management System (Oracle + Java)

A database-centric project aligned with the proposal: donor/patient management, inventory tracking with expiry monitoring, request processing, PL/SQL packages, and an audit trigger. Minimal console UI to exercise core flows.

## Quick Start

1. **Oracle setup**
   - Create a pluggable DB alias in `db.properties` if needed. Default: `jdbc:oracle:thin:@//localhost:1521/ORCLPDB1`
   - Create the application user (optional) and grant privileges, or run everything under your own user.

2. **Run SQL/PLSQL** (in order):
   - `db/sql/01_schema.sql`
   - `db/plsql/pkg_donation.sql`
   - `db/plsql/pkg_request.sql`
   - `db/plsql/trg_inventory_audit.sql`
   - `db/mviews/mv_blood_availability.sql`
   - `db/samples/seed.sql`

3. **Configure JDBC**
   - Edit `src/main/resources/db.properties` with your username/password and service.
   - If Maven cannot fetch the Oracle driver, manually add `ojdbc11.jar` to your local Maven repo or install it in IntelliJ as a module library.

4. **Build & Run**
   ```bash
   mvn -q -DskipTests package
   mvn -q exec:java
   ```
   Use the menu to:
   - Register donors/patients
   - Process donations via `PKG_DONATION.PROCESS_DONATION`
   - Create & process requests via `PKG_REQUEST.PROCESS_REQUEST`
   - View expiring units (next 7 days)

## Project Structure
- `src/main/java/com/iut/bbms/model` — POJOs (Donor, Patient, BloodInventory, BloodRequest) with `BloodType` and `RequestStatus`.
- `src/main/java/com/iut/bbms/dao` — DAO interfaces + JDBC implementations.
- `src/main/java/com/iut/bbms/service` — PL/SQL-call services for donation & request processing.
- `src/main/java/com/iut/bbms/app/Main.java` — Console UI.
- `db/sql` — DDL.
- `db/plsql` — Packages & triggers.
- `db/mviews` — Materialized view.
- `db/samples` — Sample data.

## Notes
- This implements: donor management, inventory tracking with expiry, request handling, compatibility-by-exact-type (extendable), auditing, and snapshot MView — per the proposal's core features and advanced DB focus.
- Extend by adding: compatibility matrix, reporting via analytic functions, VPD/FGAC policies, and CI/CD.

