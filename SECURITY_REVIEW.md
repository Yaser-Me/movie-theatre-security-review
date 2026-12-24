# Security review: Movie Theatre Management System

**App:** JavaFX desktop app with a MySQL/MariaDB database
**Retest date:** 24 December 2026
**Result:** 4 problems found, all 4 fixed and tested again

## How it was reviewed

1. **Threat model:** 20 STRIDE threats and 13 threat cards with DREAD ratings.
2. **SAST:** the VCG scan gave 50 results. The 3 critical ones were possible SQL injection in the reports. They are false positives, because those queries are fixed text and no user input goes into them. The [table below](#scan-results) covers all 50 by type.
3. **Manual tests:** 9 tests in the testing document, all passed.
4. **Running the app and comparing it with the threat model:** this is where the 4 problems below were found.

| # | Problem | Severity | Status |
|---|---|---|---|
| 1 | The app connects to the database as `root` with no password | High | Fixed |
| 2 | Login attempts are not logged | High | Fixed |
| 3 | The same seat can be sold twice | High | Fixed, one limit left |
| 4 | A locked account can't be unlocked from the app | Low | Fixed |

The severity of 1, 2 and 3 follows the STRIDE table in the threat model, which rates exposed database credentials, weak logs and booking the same seat again as High. The DREAD table gives the double booking a lower score (10/15, Medium), but the abuse case for it in the requirements (A003) is also High.

Number 4 was not in the threat model. It is rated low because it only affects availability and could be fixed in the database.

## Scan results

| Level | Count | What VCG flagged | Decision |
|---|---|---|---|
| Critical | 3 | Possible SQL injection in the 3 report queries | False positive, fixed text with no user input |
| Standard | 1 | Loading a file with `getResourceAsStream` | False positive, it only loads the app's own seat image |
| Low | 11 | Math on number types that could overflow | No risk found: 4 join text, 3 add 1 to a small number, 2 use -1 as "not found", 2 are regex checks |
| Potential | 35 | Classes not marked as `final` | Best practice only, not changed |

The testing document says all the low ones are regex checks. Only 2 of them are, but none of the 11 is a security problem.

## 1. Database access as root

- **Problem:** `DBUtils.java` had the username `root` and an empty password in the code.
- **Evidence:** using the app's own connection, it was possible to read the database server's user table.
- **Cause:** the default local database account was never replaced.
- **Fix:** the login details come from environment variables, and `create_app_user.sql` creates a user that only gets what the app needs.
- **Retest:** with the new user, deleting or editing log records, changing a user's role and dropping a table were all denied. The other screens still worked.

## 2. Login attempts not logged

- **Problem:** the threat model says to review repeated failed logins in the action log, but the log only had the account lock, not the attempts.
- **Evidence:** 6 login attempts added 0 records to the log: 3 correct logins (one for each role), 1 wrong password for `staff`, and 2 SQL injection attempts in the username. The wrong ones used 3 different usernames, so no account was locked. 3 wrong passwords on the same account would have logged the lock only.
- **Cause:** `validateLogin()` in `UserLogin.java` never called the logging method.
- **Fix:** successful, failed and blocked logins are recorded in the database and in `actions.log`. Long usernames are cut to 32 characters, the maximum for a real username. The log column fits 256 characters, so a longer one could make the insert fail and hide the attempt. Passwords are not logged.
- **Retest:** the same 6 attempts added 6 records. A 500 character username was also recorded.

## 3. Same seat sold twice

- **Problem:** two payment screens open for the same seat could both finish the booking. Abuse case A003 already described this, someone reserving the same seat before the first booking finishes.
- **Evidence:** both screens showed "Ticket booked", and the database had 2 tickets for one seat.
- **Cause:** the seat was checked before the payment screen opened, and nothing checked it again when the ticket was saved. The earlier manual test (DAST-05) missed it because it booked the seat one time after the other, not from two open screens.
- **Fix:** a unique key on showtime and seat in `theater.sql`, so the database rejects the second ticket. `BookTicket.java` cancels the booking and shows "Seat Already Taken".
- **Retest:** 1 ticket and 1 payment were saved, and the second screen was rejected.
- **Limit left:** the second person is only rejected after filling the payment screen. Here no payment is saved for them, because the ticket and payment are saved together. An app that takes real payments should hold the seat for a few minutes before the payment.

## 4. No way to unlock an account

- **Problem:** an account is locked after 3 failed logins, and there was no screen to unlock it. Anyone could lock another user out by typing 3 wrong passwords.
- **Evidence:** after the lock, the correct password was also rejected. The only code that resets the lock runs after a successful login.
- **Cause:** the lock was built without a way to undo it.
- **Fix:** an unlock screen for the manager. A reason is required, and the log saves who unlocked the account and why.
- **Retest:** the manager unlocked a staff account and the staff login worked again. Opening the screen as staff was rejected.

## What is still open

- All roles use the same database user, and the roles are only checked inside the app. Someone who gets that user's password can read the password hashes, unlock accounts, change movies and add fake log records. They can't edit or delete the old records.
- If the database fails during a check, some checks return "no" instead of stopping. For example, the lock check returns "not locked", so the unlock screen could show success when the unlock failed. The checks for tickets and showtimes before a delete work the same way.
- Two managers adding a showtime at the same time could use the same room and time slot. It is checked before saving, but the database has no unique key for it.
- The failed login counter is read and then updated in two steps, so attempts from two open apps at the same time could give more than 3 tries.
- There is no screen to change a forgotten password, unlocking only helps someone who knows it.
- If the only manager account is locked, it still has to be unlocked in the database.
- Someone can still lock an account on purpose, the unlock screen only makes it easier to recover.
- `actions.log` is on the same PC, so someone with access to the PC can change it.
- The log saves the username as it was typed. If someone types a password there by mistake, it will be saved.
- The retest was done on a local test database with demo data. There are no automated tests in the project yet.
