-- 1. Справочники, от которых зависят остальные таблицы
CREATE TABLE IF NOT EXISTS barbers (
                                       id              VARCHAR(32) PRIMARY KEY,
    full_name       VARCHAR(255) NOT NULL,
    specialization  VARCHAR(128),
    phone           VARCHAR(32),
    hire_date       DATE,
    rating          NUMERIC(3,1) DEFAULT 0
    );

CREATE TABLE IF NOT EXISTS services (
                                        id          VARCHAR(32) PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    price       NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    duration    INT NOT NULL CHECK (duration > 0),
    category    VARCHAR(64)
    );

CREATE TABLE IF NOT EXISTS clients (
                                       id                VARCHAR(32) PRIMARY KEY,
    full_name         VARCHAR(255) NOT NULL,
    phone             VARCHAR(32),
    email             VARCHAR(128),
    birth_date        DATE,
    first_visit_date  DATE
    );

-- 2. Пользователи — с FK на barbers
CREATE TABLE IF NOT EXISTS users (
                                     id          VARCHAR(64) PRIMARY KEY,
    login       VARCHAR(64) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(255) NOT NULL,
    phone       VARCHAR(32),
    email       VARCHAR(128),
    role        VARCHAR(16) NOT NULL CHECK (role IN ('client','barber','owner')),
    barber_id   VARCHAR(32) REFERENCES barbers(id) ON DELETE SET NULL
    );

-- 3. Миграция для уже существующих БД (безопасно запускать повторно)
ALTER TABLE users ADD COLUMN IF NOT EXISTS barber_id VARCHAR(32);
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'users_barber_id_fkey') THEN
ALTER TABLE users
    ADD CONSTRAINT users_barber_id_fkey
        FOREIGN KEY (barber_id) REFERENCES barbers(id) ON DELETE SET NULL;
END IF;
END $$;

-- 4. Записи, оплаты, отзывы
CREATE TABLE IF NOT EXISTS appointments (
                                            id                   VARCHAR(64) PRIMARY KEY,
    client_id            VARCHAR(64) NOT NULL REFERENCES users(id),
    barber_id            VARCHAR(32) NOT NULL REFERENCES barbers(id),
    service_id           VARCHAR(32) NOT NULL REFERENCES services(id),
    appointment_date     TIMESTAMP NOT NULL,
    end_time             TIME,
    status               VARCHAR(16) NOT NULL
    CHECK (status IN ('ожидает','завершена','оплачена','отменена')),
    cancellation_reason  TEXT,
    duration             INT NOT NULL CHECK (duration > 0)
    );
CREATE INDEX IF NOT EXISTS idx_appointments_barber_date
    ON appointments (barber_id, appointment_date);

CREATE TABLE IF NOT EXISTS payments (
                                        id              VARCHAR(64) PRIMARY KEY,
    appointment_id  VARCHAR(64) NOT NULL REFERENCES appointments(id),
    amount          NUMERIC(10,2) NOT NULL CHECK (amount >= 0),
    payment_method  VARCHAR(32),
    payment_date    TIMESTAMP NOT NULL
    );
CREATE INDEX IF NOT EXISTS idx_payments_date ON payments (payment_date);

CREATE TABLE IF NOT EXISTS reviews (
                                       id              VARCHAR(64) PRIMARY KEY,
    client_id       VARCHAR(64) NOT NULL,
    barber_id       VARCHAR(32) NOT NULL REFERENCES barbers(id),
    appointment_id  VARCHAR(64) NOT NULL REFERENCES appointments(id),
    rating          INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment         TEXT,
    review_date     TIMESTAMP NOT NULL
    );
CREATE INDEX IF NOT EXISTS idx_reviews_barber ON reviews (barber_id);