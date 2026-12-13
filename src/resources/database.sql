CREATE DATABASE unitutor;
use unitutor;
CREATE TABLE MATERIAS (
                          Materia_ID INT AUTO_INCREMENT,
                          Nombre VARCHAR(100) NOT NULL,
                          Carrera VARCHAR(100) NOT NULL,
                          PRIMARY KEY (Materia_ID)
);

CREATE TABLE ESTUDIANTES (
                             Estudiante_ID INT AUTO_INCREMENT,
                             Nombre VARCHAR(50) NOT NULL,
                             Apellido VARCHAR(50) NOT NULL,
                             PRIMARY KEY (Estudiante_ID)
);

CREATE TABLE TUTORIAS_INDIVIDUALES (
                                       TutoriaIndividual_ID INT AUTO_INCREMENT,
                                       NombreTutor VARCHAR(100) NOT NULL,
                                       Materia_ID INT NOT NULL,
                                       Fecha DATETIME NOT NULL,
                                       Estado TINYINT(1) NOT NULL DEFAULT 1,
                                       Tipo VARCHAR(50),
                                       PRIMARY KEY (TutoriaIndividual_ID),
                                       FOREIGN KEY (Materia_ID) REFERENCES MATERIAS(Materia_ID)
);

CREATE TABLE TUTORIAS_GRUPALES (
                                   TutoriaGrupal_ID INT AUTO_INCREMENT,
                                   NombreTutor VARCHAR(100) NOT NULL,
                                   Materia_ID INT NOT NULL,
                                   Fecha DATETIME NOT NULL,
                                   Cupos INT NOT NULL,
                                   Tipo VARCHAR(50),
                                   PRIMARY KEY (TutoriaGrupal_ID),
                                   FOREIGN KEY (Materia_ID) REFERENCES MATERIAS(Materia_ID)
);

CREATE TABLE INSCRIPCIONES_TUTORIAS_GRUPALES (
                                                 TutoriaGrupal_ID INT NOT NULL,
                                                 Estudiante_ID INT NOT NULL,
                                                 PRIMARY KEY (TutoriaGrupal_ID, Estudiante_ID),
                                                 FOREIGN KEY (TutoriaGrupal_ID) REFERENCES TUTORIAS_GRUPALES(TutoriaGrupal_ID),
                                                 FOREIGN KEY (Estudiante_ID) REFERENCES ESTUDIANTES(Estudiante_ID)
);

CREATE TABLE INSCRIPCIONES_TUTORIAS_INDIVIDUALES (
                                                     TutoriaIndividual_ID INT NOT NULL,
                                                     Estudiante_ID INT NOT NULL,
                                                     PRIMARY KEY (TutoriaIndividual_ID),
                                                     FOREIGN KEY (TutoriaIndividual_ID) REFERENCES TUTORIAS_INDIVIDUALES(TutoriaIndividual_ID),
                                                     FOREIGN KEY (Estudiante_ID) REFERENCES ESTUDIANTES(Estudiante_ID)
);

-- 1. TABLA: MATERIAS
INSERT INTO MATERIAS (Nombre, Carrera) VALUES
                                           ('Análisis Matemático I', 'Ingeniería en Sistemas'),
                                           ('Introducción a la Programación', 'Ingeniería en Sistemas'),
                                           ('Estructuras de Datos', 'Licenciatura en Ciencias de la Computación'),
                                           ('Álgebra Lineal', 'Ingeniería Industrial'),
                                           ('Bases de Datos I', 'Licenciatura en Ciencias de la Computación');

-- 2. TABLA: ESTUDIANTES
INSERT INTO ESTUDIANTES (Nombre, Apellido) VALUES
                                               ('Carlos', 'Gómez'),
                                               ('Ana', 'Rodríguez'),
                                               ('Luis', 'Martínez'),
                                               ('Sofía', 'López'),
                                               ('Diego', 'Fernández');

-- 3. TABLA: TUTORIAS_INDIVIDUALES
-- (Asumimos Materia_ID del 1 al 5 según el insert anterior)
INSERT INTO TUTORIAS_INDIVIDUALES (NombreTutor, Materia_ID, Fecha, Estado, Tipo) VALUES
                                                                                     ('Dr. Martín Pera', 1, '2026-06-10 10:00:00', 0, 'Presencial'), -- 0 = Ocupada (No disponible)
                                                                                     ('Ing. Laura Sosa', 2, '2026-06-10 15:30:00', 0, 'Virtual'),    -- 0 = Ocupada
                                                                                     ('Lic. Carlos Piazza', 3, '2026-06-11 09:00:00', 1, 'Virtual'), -- 1 = Disponible
                                                                                     ('Dra. Elena Ruiz', 4, '2026-06-12 11:00:00', 1, 'Presencial'), -- 1 = Disponible
                                                                                     ('Ing. Laura Sosa', 5, '2026-06-12 16:00:00', 0, 'Virtual');    -- 0 = Ocupada

-- 4. TABLA: TUTORIAS_GRUPALES
INSERT INTO TUTORIAS_GRUPALES (NombreTutor, Materia_ID, Fecha, Cupos, Tipo) VALUES
                                                                                ('Ing. Javier López', 2, '2026-06-15 14:00:00', 15, 'Virtual'),
                                                                                ('Dr. Martín Pera', 1, '2026-06-16 10:00:00', 10, 'Presencial'),
                                                                                ('Lic. Carlos Piazza', 3, '2026-06-17 11:30:00', 12, 'Virtual'),
                                                                                ('Ing. Marcos Paz', 5, '2026-06-18 18:00:00', 20, 'Virtual'),
                                                                                ('Dra. Elena Ruiz', 4, '2026-06-19 09:00:00', 8, 'Presencial');

-- 5. TABLA: INSCRIPCIONES_TUTORIAS_GRUPALES
-- Relaciona TutoriaGrupal_ID con Estudiante_ID
INSERT INTO INSCRIPCIONES_TUTORIAS_GRUPALES (TutoriaGrupal_ID, Estudiante_ID) VALUES
                                                                                  (1, 1), -- Estudiante 1 en Tutoría Grupal 1
                                                                                  (1, 2), -- Estudiante 2 en Tutoría Grupal 1
                                                                                  (2, 3), -- Estudiante 3 en Tutoría Grupal 2
                                                                                  (3, 4), -- Estudiante 4 en Tutoría Grupal 3
                                                                                  (4, 5); -- Estudiante 5 en Tutoría Grupal 4

-- 6. TABLA: INSCRIPCIONES_TUTORIAS_INDIVIDUALES
-- Relaciona TutorialIndividual_ID con Estudiante_ID
INSERT INTO INSCRIPCIONES_TUTORIAS_INDIVIDUALES (TutoriaIndividual_ID, Estudiante_ID) VALUES
                                                                                          (1, 1), -- Estudiante 1 en Tutoría Individual 1
                                                                                          (2, 3), -- Estudiante 3 en Tutoría Individual 2
                                                                                          (5, 4); -- Estudiante 4 en Tutoría Individual 5