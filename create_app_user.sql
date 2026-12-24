-- run this after importing theater.sql
-- change the password before running, and use the same one in DB_PASSWORD
CREATE USER 'theaterapp'@'localhost' IDENTIFIED BY 'change-this-password';

-- the app only gets what it needs
GRANT SELECT, UPDATE (failedAttempts, isLocked) ON theater.users TO 'theaterapp'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON theater.movies TO 'theaterapp'@'localhost';
GRANT SELECT, INSERT, DELETE ON theater.showtime TO 'theaterapp'@'localhost';
GRANT SELECT, INSERT ON theater.ticket TO 'theaterapp'@'localhost';
GRANT INSERT ON theater.payment TO 'theaterapp'@'localhost';
GRANT SELECT ON theater.rooms TO 'theaterapp'@'localhost';
GRANT SELECT, INSERT ON theater.maintenancereport TO 'theaterapp'@'localhost';

-- no UPDATE or DELETE here, so the app can't change or remove old log records
GRANT SELECT, INSERT ON theater.actions TO 'theaterapp'@'localhost';
