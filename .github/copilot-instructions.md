# Project: Campus Lost and Found Management System (PUP San Pedro Campus)

## Stack
- Java 17, Maven, Swing GUI, SQLite through JDBC (org.xerial:sqlite-jdbc)
- Local desktop application. No web server, no frameworks.

## Programming style: STRUCTURED PROGRAMMING, NOT OOP (strict)
- Every method we write is `static`. Classes are only files (modules) that group methods.
- Do NOT create our own objects, constructors, instance fields, records, enums, interfaces, abstract classes or inheritance.
- Do NOT use `extends` or `implements`.
- Represent a database row as `String[]`, and a list of rows as `ArrayList<String[]>`.
- Define column positions as named constants (for example `static final int COL_ID = 0;`).
- Creating Java library objects (Swing, JDBC, ArrayList) is allowed. Use lambdas for button actions.
- Use sequence, selection and iteration. Keep each method short and doing one job (about 40 lines at most).
- No streams.

## Files
- Main.java: starts the program
- Database.java: connection and table creation
- Auth.java: register, login, password hashing
- Items.java: add, search, edit, delete, status
- Claims.java: record and verify claims
- Reports.java: counts
- Screens.java: all Swing windows (no SQL here)

## Database
- users(id, username UNIQUE, password_hash, salt, full_name, role: ADMIN or USER)
- items(id, report_type: LOST or FOUND, name, category, description, location, item_date as YYYY-MM-DD, status: LOST, FOUND, CLAIMED or UNRESOLVED, private_detail, reported_by)
- claims(id, item_id, claimant_name, claimant_id_number, proof, verified_by, claim_date)

## Rules
- Always use PreparedStatement. Never join user input into SQL strings.
- Use try-with-resources for Connection, PreparedStatement and ResultSet.
- Validate empty fields and dates before saving.
- `private_detail` (a mark only the owner would know) is visible to ADMIN only.
- Only ADMIN can edit, delete, change status or record claims.
- Change only what the current prompt asks. Do not rewrite working code.
