CREATE TABLE Cita(
    cita_id INT PRIMARY KEY AUTO_INCREMENT,
    fecha datetime NOT NULL,
    usuario_id INT,
    vigencia BIT NOT NULL
);
CREATE TABLE cita_historial(
    historial_id INT PRIMARY KEY AUTO_INCREMENT,
    fecha_registro datetime NOT NULL,
    fecha_cita datetime NOT NULL,
    realizada BIT NOT NULL,
    id_cita INT NOT NULL,
    constraint fk_historial_cita FOREIGN KEY (id_cita) REFERENCES Cita(cita_id)
);
CREATE TABLE cita_servicio(
    cita_servicio_id INT PRIMARY KEY AUTO_INCREMENT,
    servicio_id INT NOT NULL,
    cita_id INT NOT NULL,
    constraint fk_servicio_cita FOREIGN KEY (cita_id) REFERENCES Cita(cita_id)
);