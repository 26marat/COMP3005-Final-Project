INSERT INTO Member (name, email, dob, phone, gender) VALUES
('John Doe', 'john.doe@example.com', '1993-07-15', '613-378-0101', 'Male'),
('Jane Smith', 'jane.smith@example.com', '1988-08-29', '647-899-0102', 'Female'),
('Jim Beam', 'jim.beam@example.com', '1992-06-10', '416-712-0103', 'Male');

INSERT INTO Trainer (name, email) VALUES
('Coach Jeff', 'coach_jeff@example.com'),
('Coach Sarah', 'coach_sarah@example.com'),
('Coach Tom', 'coach_tom@fitness.com');

INSERT INTO Room (room_name) VALUES
('Room A'),
('Room B'),
('Room C');

INSERT INTO Class (class_name, class_time, capacity, trainer_id, room_id) VALUES
('Pilates', '2025-12-01 12:00:00', 15, 1, 1),
('Yoga', '2025-12-01 14:30:00', 20, 2, 3),
('Spin Class', '2025-12-01 09:00:00', 12, 3, 2);

INSERT INTO HealthMetric (member_id, weight, heart_rate) VALUES
(1, 75.5, 72),
(2, 74.8, 80),
(3, 62.0, 65);

INSERT INTO MemberClassRegistration (member_id, class_id) VALUES
(1, 1),
(2, 1),
(2, 2);