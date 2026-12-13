CREATE TABLE User(
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL,
    apellido VARCHAR(30) NOT NULL,
    tipo BIT NOT NULL,
    activo BIT NOT NULL,
    direccion VARCHAR(100) NOT NULL,
    telefono INT NOT NULL,
    fecha_ingreso datetime NOT NULL,
    correo VARCHAR(255) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL
);

CREATE TABLE Admin(
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL,
    apellido VARCHAR(30) NOT NULL,
    telefono INT NOT NULL,
    fecha_ingreso datetime NOT NULL,
    correo VARCHAR(255) NOT NULL,
    contrasena VARCHAR(255) NOT NULL ,
    activo BIT NOT NULL
);