CREATE TABLE medicamento(
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    categoria VARCHAR(255) NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    precio INT NOT NULL,
    cantidad INT NOT NULL,
    imagen VARCHAR(255)
);
CREATE TABLE servicios(
    id INT PRIMARY KEY AUTO_INCREMENT,
    categoria VARCHAR(100) NOT NULL,
    nombre VARCHAR(300) NOT NULL,
    precio DOUBLE NOT NULL,
    imagen VARCHAR(255)
);