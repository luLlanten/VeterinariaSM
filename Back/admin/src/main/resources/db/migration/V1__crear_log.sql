CREATE TABLE log(
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    mensaje TEXT NOT NULL,
    ruta VARCHAR(100) NOT NULL,
    admin_id INT
);