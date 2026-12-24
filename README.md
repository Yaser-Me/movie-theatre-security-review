# Movie Theatre Management System

A security review of a JavaFX desktop app for running a movie theatre, from a Secure Software Development course. The review goes from threat model to testing, then fixing what was found and testing it again.

**[Read the security review](SECURITY_REVIEW.md)**

## What was found

The threat model said to review repeated failed logins in the action log. When this was checked in the running app, the log had no failed logins to review. That and three other problems were fixed:

| Problem | Before | After |
|---|---|---|
| The app connected to the database as `root` with no password | Full access to the database server | Limited user, can't edit or delete log records or change a user's role |
| Login attempts were not logged | 0 of 6 attempts logged | 6 of 6 attempts logged |
| Two open payment screens could sell the same seat | 2 tickets for one seat | 1 ticket, the second one is rejected |
| A locked account could not be unlocked from the app | Needed a database edit | Unlock screen for the manager, with a reason that is logged |

These were checked by running the app on a local test database, before and after the changes.

![Unlock account screen](images/unlock-account.png)

## The app

Managers handle movies, showtimes and reports, staff book tickets, and maintenance staff write equipment reports. Each role gets its own screens.

![Manager screen](images/manager-view.png)

## Security features

- BCrypt password hashes
- Account lock after 3 failed logins
- Different screens for Manager, Staff and Maintenance
- Prepared statements, a SQL injection attempt in the login form is rejected
- Input validation on the forms
- Ticket and payment are saved together or not at all
- Action log in the database and in a file

## Documents

- [Security review](SECURITY_REVIEW.md): the 4 problems, evidence, cause, fix and retest
- [Threat model](MTMS_Threat_Modelling.pdf): STRIDE threats with DREAD ratings
- [Testing document](testing.pdf): code review, SAST and 9 manual tests
- [SAST output](VCG_SAST_test_results.txt): 50 results from VCG. The 3 critical ones were checked by hand and are false positives, because those queries are fixed text with no user input
- [Requirements](SRS.pdf): use cases, abuse cases and security use cases

Except for the security review, these were written before the fixes.

## Run it

Tested on Windows with JDK 21, JavaFX 21, MariaDB 10.11, MySQL Connector/J 8.4 and jBCrypt 0.4.

1. Create a database called `theater` and import `theater.sql`.
2. Change the password in `create_app_user.sql`, then run it as the database admin.
3. Put these jars in `Theater/lib`: `javafx-base`, `javafx-graphics` and `javafx-controls` (the Windows versions), `mysql-connector-j` and `jbcrypt`.
4. Open Command Prompt in the `Theater` folder and run:

```
set DB_USER=theaterapp
set DB_PASSWORD=the password from step 2
javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
copy src\Seats.png out
java --module-path lib --add-modules javafx.controls -cp "out;lib/*" App
```

The demo usernames and passwords are in `accounts.example.txt`. If the correct password is rejected, check the console, a database connection problem also shows up as a failed login.

If you already have an older `theater` database, delete it first, then create it and import `theater.sql` again. This removes the data in it. Importing over the old one fails because the tables already exist.

## Limits

This is a coursework project with demo data, not ready for production. The main limit is that all roles use the same database user, and the roles are only checked inside the app. The other open points are listed at the end of the [security review](SECURITY_REVIEW.md#what-is-still-open).

## AI help

AI tools were used for some of the original SQL and syntax, and for the December 2026 retest, fixes and documentation.
