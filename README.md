# Security Review: Movie Theatre App

A security review of a Java desktop app with a MySQL database, from a Secure Software Development course. The app sells tickets and has manager, staff and maintenance accounts.

**4 security problems found, fixed and tested again.** [Read the full review](SECURITY_REVIEW.md)

**My work:** I did the threat model, the security testing and the code review fixes for this course app in April 2026. In December 2026 I went back and reproduced the double booking. The 4 problems were retested and fixed with AI help. The app and requirements were built as a group course project; this repo is about its security review.

## Results

| Problem | Before | After |
|---|---|---|
| App used the database `root` account with no password | Full access to the database server | Limited account, can't edit or delete logs |
| Login attempts were not logged | 0 of 6 logged | 6 of 6 logged |
| Same seat could be sold twice | 2 tickets for one seat | Second booking rejected |
| Locked accounts could not be unlocked in the app | Database edit needed | Manager unlocks it, with a logged reason |

![Unlock account screen](images/unlock-account.png)

## Skills and evidence

| Skill | How it was used | Evidence |
|---|---|---|
| Threat modeling | 20 STRIDE threats, main ones scored with DREAD | [Threat model](MTMS_Threat_Modelling.pdf) |
| Static analysis | Reviewed 50 scanner results by type, the 3 critical ones were false positives | [How the results were judged](SECURITY_REVIEW.md#scan-results), [scan output](VCG_SAST_test_results.txt) |
| Security testing | 9 manual tests, including SQL injection and invalid input | [Testing](testing.pdf) |
| Least privilege | Replaced `root` with an account that only gets what the app needs | [create_app_user.sql](create_app_user.sql) |
| Security logging | Logged successful, failed and blocked logins | [UserLogin.java](Theater/src/UserLogin.java#L67-L121) |
| Database integrity | Added a unique key so one seat has one ticket | [theater.sql](theater.sql#L259-L261) |

**Built with:** Java, JavaFX, MySQL/MariaDB, BCrypt

## Main lesson

The original double booking test passed because it booked one ticket after the other. With two payment screens open at the same time, both bookings worked. A passed test only covers the case that was tested.

## Limits

This is coursework with demo data, not ready for production. All roles still share one database account, so role checks only happen inside the app. [All open points](SECURITY_REVIEW.md#what-is-still-open)

## More

[Run the app](RUN.md) | [Requirements and abuse cases](SRS.pdf)

AI tools were used for some of the original SQL and syntax, and for the December 2026 retest, fixes and documentation.
