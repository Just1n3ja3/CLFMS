# Campus Lost and Found Management System (CLFMS)
 
A desktop application for reporting, searching, monitoring and claiming lost and found items at PUP San Pedro Campus.
 
Built with Java using **structured programming**: the code is organized into modules of static methods, with no user-defined objects or inheritance.
 
## Features
 
- Account registration and login with role-based menus
- Lost and found item reporting
- Search by keyword, category, location, date, report type and status
- Record management: edit, delete and change status (admin)
- Claim verification and claim records (admin)
- Item counts by status (admin)
 
## Roles
 
| Action | User | Admin |
|---|---|---|
| Report lost or found items | Yes | Yes |
| Search items | Yes | Yes |
| See private details | No | Yes |
| Edit, delete, change status | No | Yes |
| Record and review claims | No | Yes |
| View reports | No | Yes |
 
## Requirements
 
- JDK 17 or newer
- Apache Maven
- Internet connection on the first build, to download dependencies
 
## How to run
 
From the project folder (where `pom.xml` is):
 
```bash
mvn -q clean compile exec:java -Dexec.mainClass=Main
```
 
On the first run, the program creates `clfms.db` and prints a randomly generated password for the `admin` account in the terminal. **Save it, because it is shown only once.**
 
New accounts made through the Register button are always regular users.
 
## How to use
 
1. A user reports a lost or found item. The **private detail** is something only the owner would know, such as a scratch or sticker.
2. Anyone logged in can search the records.
3. When someone claims a found item, the admin compares their answer with the private detail.
4. The admin selects the item in Search, clicks **Record Claim**, and the item becomes CLAIMED.
 
Only items with status FOUND can be claimed. Claimed items cannot be deleted or have their status changed.
 
## Item statuses
 
| Status | Meaning |
|---|---|
| LOST | Reported missing |
| FOUND | Found and available to be claimed |
| CLAIMED | Claim verified and recorded |
| UNRESOLVED | Not yet resolved, as marked by an admin |
 
## Project structure
 
| File (in `src/main/java`) | Purpose |
|---|---|
| `Main.java` | Starts the program |
| `Database.java` | Connection, table creation, password hashing |
| `Auth.java` | Registration and login |
| `Items.java` | Item reporting, search and management |
| `Claims.java` | Claim recording and records |
| `Reports.java` | Status counts |
| `Screens.java` | Swing windows |
 
## Technology
 
Java 17, Swing, SQLite (through `sqlite-jdbc`), Maven
 
## Limitations
 
- Data is stored locally, so records are not shared between computers.
- There is only one admin account, and no option to add more.
- Passwords cannot be changed or recovered from the app.
 
## Resetting the data
 
Close the app and delete `clfms.db`. This **permanently erases** all accounts, items and claims. A new admin password is generated on the next run.


 ## AI Usage

 - making this readme more presentable.
 - some functions that needs to be connected to the database
 - tutorial for plugins and imports
 - debugging
 
