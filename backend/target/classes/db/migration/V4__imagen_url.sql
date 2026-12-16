-- La imagen de un servicio ahora puede ser una URL de internet, no solo una clave corta (servicio1..4).
ALTER TABLE productos MODIFY imagen VARCHAR(500) NULL;
