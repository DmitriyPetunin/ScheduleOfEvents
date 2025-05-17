CREATE TABLE event (
    id SERIAL PRIMARY KEY,
    status BOOLEAN NOT NULL,
    name VARCHAR(255) NOT NULL,
    owner_id INT,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL
);


CREATE TABLE Hall (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    count_seats INT
);


CREATE TABLE Price (
    id SERIAL PRIMARY KEY,
    price INT,
    event_id INT,
    FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE CASCADE
);

CREATE TABLE ticket (
    id SERIAL PRIMARY KEY,
    col VARCHAR(255),
    row VARCHAR(255),
    price_id INT,
    ownerTicket_id INT,
    FOREIGN KEY (price_id) REFERENCES Price(id) ON DELETE CASCADE,
    FOREIGN KEY (ownerTicket_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    avatarFileName VARCHAR(255),
    name VARCHAR(255),
    familyName VARCHAR(255),
    surname VARCHAR(255),
    password VARCHAR(255),
    email VARCHAR(255) UNIQUE NOT NULL,
    phone_number VARCHAR(255),
    role VARCHAR(255),
    age INT CHECK (age >= 0)
);