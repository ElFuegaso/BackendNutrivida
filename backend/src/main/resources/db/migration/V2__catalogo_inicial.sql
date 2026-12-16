-- Los 4 servicios del catálogo del front. No duplica si el código ya existe.

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-001', 'Control de peso',
       'Plan de seguimiento nutricional para pérdida o mantención de peso, con control cada 15 días.',
       'Control de peso', 25000, 10, 'servicio1'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-001');

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-002', 'Nutrición deportiva',
       'Asesoría enfocada en rendimiento físico y recuperación para deportistas.',
       'Nutrición deportiva', 30000, 10, 'servicio2'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-002');

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-003', 'Control de enfermedades metabólicas',
       'Plan alimenticio para pacientes con diabetes, hipertensión u otras condiciones metabólicas.',
       'Enfermedades metabólicas', 28000, 10, 'servicio3'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-003');

INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, imagen)
SELECT 'SRV-004', 'Alimentación vegetariana / vegana',
       'Planes balanceados 100% vegetales, adaptados a tus objetivos de salud.',
       'Alimentación vegetariana', 26000, 10, 'servicio4'
WHERE NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SRV-004');
