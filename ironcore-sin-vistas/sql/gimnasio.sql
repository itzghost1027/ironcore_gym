-- =====================================================================
-- IronCore Gym - Script de base de datos (MySQL / MariaDB de XAMPP)
-- Ejecutar en phpMyAdmin > pestaña "SQL" (o importar este archivo).
-- Normalizado hasta 3FN.
-- =====================================================================
DROP DATABASE IF EXISTS gimnasio_ironcore;
CREATE DATABASE gimnasio_ironcore CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gimnasio_ironcore;

-- Catálogo de planes. "tipo" decide qué subclase Java se instancia
-- (PlanMensual, PlanTrimestral o PlanAnual).
CREATE TABLE plan (
    id_plan      INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(60) NOT NULL,
    tipo         ENUM('MENSUAL','TRIMESTRAL','ANUAL') NOT NULL,
    precio_base  DECIMAL(10,2) NOT NULL CHECK (precio_base > 0)
);

CREATE TABLE socio (
    rut               VARCHAR(12) PRIMARY KEY,
    nombre            VARCHAR(60)  NOT NULL,
    apellido          VARCHAR(60)  NOT NULL,
    correo            VARCHAR(100) NOT NULL,
    telefono          VARCHAR(15)  NOT NULL,
    fecha_inscripcion DATE         NOT NULL,
    id_plan           INT          NOT NULL,
    CONSTRAINT fk_socio_plan FOREIGN KEY (id_plan) REFERENCES plan (id_plan)
);

CREATE TABLE entrenador (
    rut           VARCHAR(12) PRIMARY KEY,
    nombre        VARCHAR(60)  NOT NULL,
    apellido      VARCHAR(60)  NOT NULL,
    correo        VARCHAR(100) NOT NULL,
    telefono      VARCHAR(15)  NOT NULL,
    especialidad  VARCHAR(60)  NOT NULL,
    sueldo_base   DECIMAL(10,2) NOT NULL
);

CREATE TABLE clase (
    id_clase         INT AUTO_INCREMENT PRIMARY KEY,
    nombre           VARCHAR(60) NOT NULL,
    horario          VARCHAR(40) NOT NULL,
    cupo_max         INT NOT NULL CHECK (cupo_max > 0),
    rut_entrenador   VARCHAR(12) NOT NULL,
    CONSTRAINT fk_clase_entrenador FOREIGN KEY (rut_entrenador) REFERENCES entrenador (rut)
);

-- Relación muchos a muchos entre socio y clase
CREATE TABLE inscripcion_clase (
    rut_socio  VARCHAR(12) NOT NULL,
    id_clase   INT NOT NULL,
    PRIMARY KEY (rut_socio, id_clase),
    CONSTRAINT fk_insc_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut) ON DELETE CASCADE,
    CONSTRAINT fk_insc_clase FOREIGN KEY (id_clase)  REFERENCES clase (id_clase) ON DELETE CASCADE
);

CREATE TABLE pago (
    id_pago    INT AUTO_INCREMENT PRIMARY KEY,
    monto      DECIMAL(10,2) NOT NULL,
    fecha      DATE NOT NULL,
    rut_socio  VARCHAR(12) NOT NULL,
    CONSTRAINT fk_pago_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut) ON DELETE CASCADE
);

-- ------------------------- Datos de ejemplo --------------------------
INSERT INTO plan (nombre, tipo, precio_base) VALUES
 ('Plan Mensual',    'MENSUAL',    29990),
 ('Plan Trimestral', 'TRIMESTRAL', 27990),
 ('Plan Anual',      'ANUAL',      24990);

INSERT INTO socio VALUES
 ('12345678-5','Camila','Rojas','camila.rojas@correo.cl','912345678','2026-01-15',1),
 ('18234567-9','Matías','Soto','matias.soto@correo.cl','987654321','2026-03-02',2),
 ('19876543-0','Javiera','Muñoz','javiera.munoz@correo.cl','956781234','2026-05-20',3),
 ('17456321-7','Felipe','Araya','felipe.araya@correo.cl','934567812','2026-08-11',1),
 ('20123456-5','Valentina','Pizarro','vale.pizarro@correo.cl','945671234','2026-10-05',2);

INSERT INTO entrenador VALUES
 ('15678234-3','Diego','Fuentes','diego.fuentes@ironcore.cl','922334455','Musculación',650000),
 ('14321098-7','Carolina','Vera','carolina.vera@ironcore.cl','933445566','Yoga y movilidad',580000),
 ('16789012-1','Sebastián','Núñez','sebastian.nunez@ironcore.cl','944556677','Crossfit',700000);

INSERT INTO clase (nombre, horario, cupo_max, rut_entrenador) VALUES
 ('Musculación guiada','Lun-Mié-Vie 19:00',15,'15678234-3'),
 ('Yoga matutino','Mar-Jue 08:00',12,'14321098-7'),
 ('Crossfit intensivo','Lun-Mié 20:30',10,'16789012-1');

INSERT INTO inscripcion_clase VALUES
 ('12345678-5',1),('12345678-5',2),('18234567-9',3),('19876543-0',2),('17456321-7',1);

INSERT INTO pago (monto, fecha, rut_socio) VALUES
 (29990,'2026-01-15','12345678-5'),
 (75573,'2026-03-02','18234567-9'),
 (239904,'2026-05-20','19876543-0'),
 (29990,'2026-08-11','17456321-7'),
 (75573,'2026-10-05','20123456-5');
