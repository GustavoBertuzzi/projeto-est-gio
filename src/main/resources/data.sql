-- Inserindo pessoas
INSERT INTO person (name_person, document_person, age_person, ocupation_person) VALUES
('John Doe', '123456789', 30, 'Developer'),
('Marco Paulo Antony', '1020304050', 25, 'Developer Back End');

-- Inserindo materiais
INSERT INTO material (id_person, material_code, material_name, source) VALUES
((SELECT id_person FROM person WHERE document_person = '123456789'), 'LUA', 'Curso de Programação', 'udemy.com'),
((SELECT id_person FROM person WHERE document_person = '1020304050'), 'SWG', 'Principais notações de SWAGGER para documentação', 'swagger.io');

-- Inserindo horas de estudo
INSERT INTO study_hours (id_person, id_material, hours) VALUES
((SELECT id_person FROM person WHERE document_person = '123456789'),
 (SELECT id_material FROM material WHERE material_code = 'LUA'), 12);
