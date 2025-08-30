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
