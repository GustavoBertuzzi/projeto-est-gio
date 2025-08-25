
-- Inserindo pessoas
insert into person (name, document, age, ocupation) values
('John Doe', '123456789', 30, 'Developer'),
('Marco Paulo Antony', '1020304050', 25, 'Developer Back End');

-- Inserindo materiais
-- Aqui usamos subquery para pegar o id_person correto via document
insert into material (id_person, material_code, material_name, source) values
((select id_person from person where document = '123456789'), 'LUA', 'Curso de Programação', 'udemy.com'),
((select id_person from person where document = '1020304050'), 'SWG', 'Principais notações de SWAGGER para documentação', 'swagger.io');

-- Inserindo horas de estudo
insert into study (document, material_code, hours) values
('123456789', 'LUA', 12);

