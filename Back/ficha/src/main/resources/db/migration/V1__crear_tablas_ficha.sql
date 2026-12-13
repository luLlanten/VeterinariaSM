CREATE TABLE ficha(
    ficha_id INT PRIMARY KEY AUTO_INCREMENT,
    fecha_ficha datetime NOT NULL,
    antecedentes TEXT NOT NULL,
    usuario_id INT,
    mascota_id INT
);
CREATE TABLE mascota(
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(20) NOT NULL,
    especie VARCHAR(50) NOT NULL,
    peso DOUBLE,
    tamanio DOUBLE,
    fecha_ingreso datetime NOT NULL,
    fecha_alta datetime,
    sexo BIT NOT NULL,
    raza VARCHAR(30) NOT NULL,
    activo BIT NOT NULL,
    chip VARCHAR(10) NOT NULL,
    usuario_id INT
);
CREATE TABLE necropsia(
    id INT PRIMARY KEY AUTO_INCREMENT,
    fecha datetime NOT NULL,
    condicion_corporal_visual TEXT NOT NULL,
    grado_de_descomposicion TEXT NOT NULL,
    antecedentes TEXT NOT NULL,
    examen TEXT NOT NULL,
    muestra_remitidas TEXT NOT NULL,
    usuario_id INT,
    mascota_id INT UNIQUE
);