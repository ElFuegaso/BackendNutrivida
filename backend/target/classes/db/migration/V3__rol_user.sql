-- El rol de los pacientes pasa de CLIENTE a USER (roles: USER y ADMIN).
UPDATE clientes SET rol = 'USER' WHERE rol = 'CLIENTE';
ALTER TABLE clientes ALTER COLUMN rol SET DEFAULT 'USER';
