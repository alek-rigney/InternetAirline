-- Create all tables and triggers in MySQL

DROP TABLE IF EXISTS Reservation;
DROP TABLE IF EXISTS Flight;
DROP TABLE IF EXISTS Customer;
DROP TABLE IF EXISTS City;

CREATE TABLE Customer (
    cid INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    cname VARCHAR(80) NOT NULL,
    email VARCHAR(80) NOT NULL UNIQUE,
    address VARCHAR(200) NOT NULL,
    password VARCHAR(16) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4; -- declaring InnoDB in case of other configurations

CREATE TABLE City (
    cityid INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(50) NOT NULL,
    state CHAR(2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Flight (
    fid INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    fnumber INT NOT NULL,
    fdate DATE NOT NULL,
    ftime TIME NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    class INT NOT NULL,
    capacity INT NOT NULL,
    available INT NOT NULL,
    orig INT NOT NULL,
    dest INT NOT NULL,
    CONSTRAINT fk_flight_orig FOREIGN KEY (orig) REFERENCES City(cityid) ON DELETE CASCADE,
    CONSTRAINT fk_flight_dest FOREIGN KEY (dest) REFERENCES City(cityid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Reservation (
    ordernum INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    cid INT NOT NULL,
    dfid INT NOT NULL,
    rfid INT NULL,
    qty INT NOT NULL,
    cardnum VARCHAR(16) NOT NULL,
    cardmonth INT NOT NULL,
    cardyear INT NOT NULL,
    order_date DATE NULL,
    CONSTRAINT fk_reservation_customer FOREIGN KEY (cid) REFERENCES Customer(cid) ON DELETE CASCADE,
    CONSTRAINT fk_reservation_departure FOREIGN KEY (dfid) REFERENCES Flight(fid) ON DELETE CASCADE,
    CONSTRAINT fk_reservation_return FOREIGN KEY (rfid) REFERENCES Flight(fid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- trigger to set order date to current date upon reservation
DROP TRIGGER IF EXISTS reservation_date;
DELIMITER $$
CREATE TRIGGER reservation_date
BEFORE INSERT ON Reservation
FOR EACH ROW
BEGIN
    IF NEW.order_date IS NULL THEN
        SET NEW.order_date = CURDATE();
    END IF;
END$$
DELIMITER ;

-- decrements availability for departure
DROP TRIGGER IF EXISTS reservation_davail;
DELIMITER $$
CREATE TRIGGER reservation_davail
AFTER INSERT ON Reservation
FOR EACH ROW
BEGIN
    UPDATE Flight
    SET available = available - NEW.qty
    WHERE fid = NEW.dfid;
END$$
DELIMITER ;

-- decrements availability for return
DROP TRIGGER IF EXISTS reservation_ravail;
DELIMITER $$
CREATE TRIGGER reservation_ravail
AFTER INSERT ON Reservation
FOR EACH ROW
BEGIN
    IF NEW.rfid IS NOT NULL THEN
        UPDATE Flight
        SET available = available - NEW.qty
        WHERE fid = NEW.rfid;
    END IF;
END$$
DELIMITER ;
