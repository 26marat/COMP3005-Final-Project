CREATE TABLE Member (
    member_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    dob DATE,
    phone VARCHAR(20),
    gender VARCHAR(10)
);

CREATE TABLE Trainer (
    trainer_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE Room (
    room_id SERIAL PRIMARY KEY,
    room_name VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE Class (
    class_id SERIAL PRIMARY KEY,
    class_name VARCHAR(100) NOT NULL,
    class_time TIMESTAMP NOT NULL,
    capacity INT NOT NULL,
    trainer_id INT REFERENCES Trainer(trainer_id),
    room_id INT REFERENCES Room(room_id)
);

CREATE TABLE HealthMetric (
    metric_id SERIAL PRIMARY KEY,
    weight DECIMAL(5,2),
    heart_rate INT,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    member_id INT REFERENCES Member(member_id)
);

CREATE TABLE MemberClassRegistration (
    registration_id SERIAL PRIMARY KEY,
    member_id INT REFERENCES Member(member_id),
    class_id INT REFERENCES Class(class_id),
    UNIQUE(member_id, class_id)
);

-- INDEX: Speed up class capacity checks (used in registerForClass)
CREATE INDEX idx_class_registration ON MemberClassRegistration(class_id, member_id);

-- VIEW: Simplify member dashboard queries
CREATE VIEW MemberDashboardView AS
SELECT
    m.member_id,
    m.name,
    m.email,
    hm.weight,
    hm.heart_rate,
    hm.recorded_at,
    (SELECT COUNT(*)
     FROM MemberClassRegistration mcr
     WHERE mcr.member_id = m.member_id) as total_classes
FROM Member m
LEFT JOIN LATERAL (
    SELECT weight, heart_rate, recorded_at
    FROM HealthMetric
    WHERE member_id = m.member_id
    ORDER BY recorded_at DESC
    LIMIT 1
) hm ON true;

-- TRIGGER: Prevent room booking conflicts
CREATE OR REPLACE FUNCTION check_room_conflict()
RETURNS TRIGGER
LANGUAGE plpgsql
AS
$$
BEGIN
    IF NEW.room_id IS NOT NULL THEN
        IF EXISTS (
            SELECT 1
            FROM Class
            WHERE room_id = NEW.room_id
            AND class_time = NEW.class_time
            AND class_id != NEW.class_id
        ) THEN
            RAISE EXCEPTION 'Room conflict: Room % is already booked at %',
                NEW.room_id, NEW.class_time;
        END IF;
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER prevent_room_conflict
BEFORE INSERT OR UPDATE ON Class
FOR EACH ROW
EXECUTE FUNCTION check_room_conflict();