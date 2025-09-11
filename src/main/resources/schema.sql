CREATE TABLE IF NOT EXISTS access (
    id_access SERIAL PRIMARY KEY,
    login VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS person (
    id_person SERIAL PRIMARY KEY,
    name_person VARCHAR(255) NOT NULL,
    document_person VARCHAR(50) NOT NULL,
    age_person INT NOT NULL,
    ocupation_person VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS material (
    id_material SERIAL PRIMARY KEY,
    id_person BIGINT NOT NULL REFERENCES person(id_person),
    material_code VARCHAR(50) NOT NULL,
    material_name VARCHAR(255) NOT NULL,
    source VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS study_hours (
    id_study SERIAL PRIMARY KEY,
    id_person BIGINT NOT NULL REFERENCES person(id_person),
    id_material BIGINT NOT NULL REFERENCES material(id_material),
    hours INT NOT NULL
);

-- password: hst123
insert into access (login, password) values
('default', '$2a$10$7OS6HhAA8Cin8lP3.PJ.i.1WTS25b9Y2XM/NMrA1Z7nIolVozP.oi');

insert into person (name_person, document_person, age_person, ocupation_person, password) values
('John Doe', '123456789', 30, 'Developer', '$2a$10$QodB2TC/L7a8Ar44jaMSreHtEpff9KMsKyn8iBh9xNOu2GPfIa5xG');

insert into material (id_person, material_code, material_name, source) values
( 1, 'CDA', 'Curso DEV Alura', 'alura.com.br');

