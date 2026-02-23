# Lab 3 — Student Registration System (Java RMI)

This project is a distributed version of the Student Registration System using **Java RMI**.

## Architecture (High Level)

There are **two separate RMI registries** (different ports):

- **Database Registry (port 1099)**  
  Hosts the remote `Database` object bound as `"Database"` (implements `DBInterface`).

- **Handler Registry (port 1100)**  
  Hosts remote activity handlers bound as:
  - `"ListAllStudents"`
  - `"ListAllCourses"`
  - `"ListCoursesCompleted"`
  - `"ListCoursesRegistered"`
  - `"ListStudentsRegistered"`
  - `"RegisterStudent"`

Handlers are exposed through the remote interface `IActivity`:
- `String execute(String param) throws RemoteException`

Client connects to the **Handler Registry**, looks up a handler by name, and calls `execute(...)`.

> Printing and logging are performed on the **client side**.

---

## Files

- `DBInterface.java`  
  Remote interface for database operations.

- `Database.java`  
  RMI database service. Loads `Students.txt` and `Courses.txt`, provides remote DB methods.

- `IActivity.java`  
  Remote interface for activities/handlers.

- `ActivityStub.java`  
  Wraps an existing handler (from Lab2) as a remote `IActivity`.

- `Server.java`  
  Looks up `Database` from the DB registry, creates the handler registry, and binds all activities.

- `Client.java`  
  CLI program. Looks up remote activities and prints/logs results.

---

## Requirements

- Java (JDK 8+ recommended; tested with modern JDK)
- Run on localhost

---

## How to Compile

From the project directory:

```bash
javac *.java
````

---

## How to Run (3 Terminals)

### Terminal 1 — Start Database Service (port 1099)

```bash
java Database
```

Expected output:

```
Database RMI service is running on port 1099
```

### Terminal 2 — Start Server / Handler Registry (port 1100)

```bash
java Server
```

Expected output:

```
Server (Handler Registry) is running on port 1100
```

### Terminal 3 — Start Client

```bash
java Client
```

Expected output (menu):

```
Client connected to Handler Registry on port 1100
Commands:
  listAllStudents
  listAllCourses
  listCoursesCompleted <SID>
  listCoursesRegistered <SID>
  listStudentsRegistered <CID> <SECTION>
  register <SID> <CID> <SECTION>
  quit
```

---

## Supported Commands

* `listAllStudents`
* `listAllCourses`
* `listCoursesCompleted <SID>`
* `listCoursesRegistered <SID>`
* `listStudentsRegistered <CID> <SECTION>`
* `register <SID> <CID> <SECTION>`
* `quit`

---

## Example Session (Sample Output)

Below is a sample run demonstrating registration, queries, and conflict handling:

```
> register G00123456 CS475 a
Successful!

> listCoursesRegistered G00123456
CS475 a M 900 1030 Delmar Concurrent and Distributed Software Systems

> listStudentsRegistered CS475 a
G00123456 Carson Kit CS 1 CS112 CS211 CS332 CS421

> register G00123456 CS475 a
Registration conflicts

> listCoursesCompleted G00123456
CS112 Introduction to Computer Programming
CS211 Object-Oriented Programming
CS332 Unknown
CS421 Introduction to Software Engineering

> listAllCourses
CS112 a M 1030 1200 Horton Introduction to Computer Programming
CS112 b W 1330 1400 Heyer Introduction to Computer Programming
CS112 c T 900 1230 Bealer Introduction to Computer Programming
CS211 a M 1100 1230 Kurtz Object-Oriented Programming
CS211 b T 930 1200 Worth Object-Oriented Programming
CS211 c F 1430 1600 Adams Object-Oriented Programming
CS421 a T 1100 1230 Schmidt Introduction to Software Engineering
CS421 b W 1100 1230 Stevens Introduction to Software Engineering
CS421 c F 1830 2000 Keys Introduction to Software Engineering
CS475 a M 900 1030 Delmar Concurrent and Distributed Software Systems
CS475 b T 900 1030 Faires Concurrent and Distributed Software Systems
CS475 c W 1830 2000 Weber Concurrent and Distributed Software Systems
SWE443 a T 430 700 Hughs Software Architecture
SWE443 b W 900 1030 Feiner Software Architecture
SWE443 c F 1200 1330 Morgan Software Architecture

> listAllStudents
G00123456 Carson Kit CS 1 CS112 CS211 CS332 CS421
G00123432 Smith John ECE 0 EE112 EE211 CS421 EE432
G45643133 Kenton Sam IT 3 IT112 IT211
G01234567 Boone Dan MBA 2 BB114 CS211 IT492 CS412
G90123456 Crockett Jack CS 2 CS112 CS211 CS332 CS42
G12998191 Wetzle Tom CS 3 CS112 CS211 CS332
G21231422 Lewis Meriweather SE 1 EN121 EE211 BB222 CS421 IT492
G89012345 Glass Hugh MBA 2 EN121 IT211

> quit
Client exited.
```

---

## Notes

* The database service uses `Students.txt` and `Courses.txt` for initialization.
* If the database service is restarted, restart `Server` as well so it can re-lookup the database remote reference.
* Warnings about unchecked `ArrayList` usage do not affect functionality.

