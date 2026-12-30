USE reservation;

CREATE TABLE flight
(
  ID INT  NOT NULL AUTO_INCREMENT,
  FLIGHT_NUMBER VARCHAR(20)  NOT NULL, 
  OPERATING_AIRLINES VARCHAR(20)  NOT NULL,
  DEPARTURE_CITY VARCHAR(20)  NOT NULL,
  ARRIVAL_CITY VARCHAR(20)  NOT NULL,
  DATE_OF_DEPARTURE DATE  NOT NULL,
  ESTIMATED_DEPARTURE_TIME TIMESTAMP DEFAULT CURRENT_TIMESTAMP,  
  PRIMARY KEY (ID)
);

CREATE TABLE passenger
(
  ID INT NOT NULL AUTO_INCREMENT,
  FIRST_NAME       VARCHAR(256),
  LAST_NAME    VARCHAR(256),
  MIDDLE_NAME   VARCHAR(256),
  EMAIL VARCHAR(50),
  PHONE VARCHAR(10),
  PRIMARY KEY (ID)
);

CREATE TABLE reservation
(
  ID INT NOT NULL AUTO_INCREMENT,
  CHECKED_IN INT,
  NUMBER_OF_BAGS INT,
  PASSENGER_ID INT,
  FLIGHT_ID INT,
  CREATED TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (ID),
  FOREIGN KEY (PASSENGER_ID) REFERENCES passenger(ID) ON DELETE CASCADE,
  FOREIGN KEY (FLIGHT_ID) REFERENCES flight(ID)
);


insert into flight values(1,'AA1','American Airlines','AUS',
'NYC',STR_TO_DATE('02-05-2024', '%m-%d-%Y'),'2024-02-05 03:14:07');

insert into flight values(2,'AA2','American Airlines','AUS',
'NYC',STR_TO_DATE('02-05-2024', '%m-%d-%Y'),'2024-02-05 05:14:07');

insert into flight values(3,'AA3','American Airlines','AUS',
'NYC',STR_TO_DATE('02-05-2024', '%m-%d-%Y'),'2024-02-05 06:14:07');

insert into flight values(4,'SW1','South West','AUS',
'NYC',STR_TO_DATE('02-05-2024', '%m-%d-%Y'),'2024-02-05 07:14:07');

insert into flight values(5,'UA1','United Airlines','NYC',
'DAL',STR_TO_DATE('02-05-2024', '%m-%d-%Y'),'2024-02-05 10:14:07');

insert into flight values(6,'UA1','United Airlines','NYC',
'DAL',STR_TO_DATE('02-05-2024', '%m-%d-%Y'),'2024-02-05 10:14:07');

insert into flight values(7,'SW1','South West','AUS',
'NYC',STR_TO_DATE('02-06-2024', '%m-%d-%Y'),'2024-02-06 07:14:07');

insert into flight values(8,'SW2','South West','AUS',
'NYC',STR_TO_DATE('02-06-2024', '%m-%d-%Y'),'2024-02-06 08:14:07');

insert into flight values(9,'SW3','South West','NYC',
'DAL',STR_TO_DATE('02-06-2024', '%m-%d-%Y'),'2024-02-06 10:14:07');

insert into flight values(10,'UA1','United Airlines','NYC',
'DAL',STR_TO_DATE('02-06-2024', '%m-%d-%Y'),'2024-02-06 10:14:07');


-- Demo data for Flight Check-In. Execute in a development database only.
USE reservation;

START TRANSACTION;

-- Create passengers only for missing demo reservations, without replacing existing rows.
INSERT INTO passenger (FIRST_NAME, LAST_NAME, MIDDLE_NAME, EMAIL, PHONE)
SELECT s.first_name, s.last_name, NULL, s.email, s.phone
FROM (
    SELECT 1 AS reservation_id, 1 AS flight_id, 'Alex' AS first_name,
           'Demo' AS last_name, 'checkin-demo-1@example.com' AS email,
           '900000001' AS phone
    UNION ALL
    SELECT 2, 2, 'Taylor', 'Demo', 'checkin-demo-2@example.com', '900000002'
    UNION ALL
    SELECT 3, 3, 'Jordan', 'Demo', 'checkin-demo-3@example.com', '900000003'
) AS s
INNER JOIN flight AS f ON f.ID = s.flight_id
LEFT JOIN reservation AS r ON r.ID = s.reservation_id
LEFT JOIN passenger AS p ON p.EMAIL = s.email
WHERE r.ID IS NULL AND p.ID IS NULL;

-- Create reservations 1, 2 and 3 if their IDs do not already exist.
-- Resolve passenger IDs dynamically to avoid overwriting existing passengers.
INSERT INTO reservation (ID, CHECKED_IN, NUMBER_OF_BAGS, PASSENGER_ID, FLIGHT_ID)
SELECT s.reservation_id, s.checked_in, s.number_of_bags, p.passenger_id, f.ID
FROM (
    SELECT 1 AS reservation_id, 1 AS flight_id, 0 AS checked_in,
           0 AS number_of_bags, 'checkin-demo-1@example.com' AS email
    UNION ALL
    SELECT 2, 2, 0, 0, 'checkin-demo-2@example.com'
    UNION ALL
    SELECT 3, 3, 1, 2, 'checkin-demo-3@example.com'
) AS s
INNER JOIN flight AS f ON f.ID = s.flight_id
INNER JOIN (
    SELECT EMAIL, MIN(ID) AS passenger_id
    FROM passenger
    GROUP BY EMAIL
) AS p ON p.EMAIL = s.email
LEFT JOIN reservation AS r ON r.ID = s.reservation_id
WHERE r.ID IS NULL;

COMMIT;
