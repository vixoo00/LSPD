
DROP DATABASE IF EXISTS lspd;
CREATE DATABASE lspd CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE lspd;


CREATE TABLE tipo_involucrado (
                                  id_tipo      INT          NOT NULL,
                                  descripcion  VARCHAR(20)  NOT NULL,
                                  CONSTRAINT pk_tipo_involucrado PRIMARY KEY (id_tipo),
                                  CONSTRAINT uq_tipo_involucrado_descripcion UNIQUE (descripcion)
);

CREATE TABLE caso_policial (
                               codigo_caso       VARCHAR(10)  NOT NULL,
                               nombre_operativo  VARCHAR(80)  NOT NULL,
                               zona              VARCHAR(20)  NOT NULL,
                               CONSTRAINT pk_caso_policial PRIMARY KEY (codigo_caso),
                               CONSTRAINT ck_caso_policial_zona CHECK (zona IN ('Los Santos', 'Blaine County', 'Paleto Bay'))
);


CREATE TABLE involucrado (
                             id              INT          NOT NULL AUTO_INCREMENT,
                             id_tipo         INT          NOT NULL,
                             codigo_ficha    VARCHAR(15)  NOT NULL,
                             nombre          VARCHAR(60)  NOT NULL,
                             edad            INT          NOT NULL,
                             porta_arma      BOOLEAN      NOT NULL,
                             estado          VARCHAR(20)  NOT NULL,
                             codigo_caso     VARCHAR(10)  NOT NULL,
                             nivel_busqueda  INT          NULL,
                             nivel_peligro   VARCHAR(15)  NULL,
                             rango           VARCHAR(20)  NULL,
                             nivel_respeto   INT          NULL,
                             CONSTRAINT pk_involucrado PRIMARY KEY (id),
                             CONSTRAINT uq_involucrado_ficha UNIQUE (codigo_ficha),
                             CONSTRAINT fk_involucrado_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_involucrado (id_tipo),
                             CONSTRAINT fk_involucrado_caso FOREIGN KEY (codigo_caso) REFERENCES caso_policial (codigo_caso),
                             CONSTRAINT ck_involucrado_edad CHECK (edad BETWEEN 18 AND 80),
                             CONSTRAINT ck_involucrado_estado CHECK (estado IN ('Registrado', 'En investigación', 'En audiencia', 'Archivado')),
                             CONSTRAINT ck_involucrado_busqueda CHECK (nivel_busqueda BETWEEN 1 AND 5),
                             CONSTRAINT ck_involucrado_peligro CHECK (nivel_peligro IN ('Bajo', 'Medio', 'Alto', 'Extremo')),
                             CONSTRAINT ck_involucrado_rango CHECK (rango IN ('Cadete', 'Sargento', 'Teniente', 'Capitán')),
                             CONSTRAINT ck_involucrado_respeto CHECK (nivel_respeto BETWEEN 0 AND 100)
);


INSERT INTO tipo_involucrado (id_tipo, descripcion) VALUES (1, 'Delincuente');
INSERT INTO tipo_involucrado (id_tipo, descripcion) VALUES (2, 'Oficial');

INSERT INTO caso_policial (codigo_caso, nombre_operativo, zona) VALUES ('CASO-001', 'Asalto al Pacific Standard', 'Los Santos');
INSERT INTO caso_policial (codigo_caso, nombre_operativo, zona) VALUES ('CASO-002', 'Contrabando en Sandy Shores', 'Blaine County');
INSERT INTO caso_policial (codigo_caso, nombre_operativo, zona) VALUES ('CASO-003', 'Robo en el Banco de Paleto', 'Paleto Bay');