# Run the app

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

The demo usernames and passwords are in `accounts.example.txt`.

![Manager screen](images/manager-view.png)

## Problems

- **"Can't connect to the database":** check that `DB_USER` and `DB_PASSWORD` are set in the same Command Prompt window, and that MySQL is running. The console shows the exact error.
- **The import fails on an older `theater` database:** the tables already exist. Delete the old database first, then create it and import again. This removes the data in it.
