CREATE TABLE carrito(
    id INT PRIMARY KEY AUTO_INCREMENT,
    cantidad INT NOT NULL,
    total DOUBLE,
    usuario_id INT
);
CREATE TABLE boleta(
    id INT PRIMARY KEY AUTO_INCREMENT,
    fecha datetime NOT NULL,
    total DOUBLE,
    cantidad INT,
    id_carrito INT NOT NULL,
    constraint fk_carrito_boleta FOREIGN KEY (id_carrito) REFERENCES carrito(id)
);
CREATE TABLE med_carrito(
    id INT PRIMARY KEY AUTO_INCREMENT,
    medicamento_id INT,
    precio DOUBLE,
    carrito_id INT NOT NULL,
    constraint fk_carrito_med FOREIGN KEY (carrito_id) REFERENCES carrito(id)
);
CREATE TABLE ser_carrito(
    id INT PRIMARY KEY AUTO_INCREMENT,
    servicio_id INT,
    precio DOUBLE,
    carrito_id INT NOT NULL,
    constraint fk_carrito_ser FOREIGN KEY (carrito_id) REFERENCES carrito(id)
);