CREATE USER 'reservation'@'localhost' IDENTIFIED BY 'reservation123';
GRANT ALL PRIVILEGES ON ReservationDB.* TO 'reservation'@'localhost';
FLUSH PRIVILEGES;