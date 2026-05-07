-- Script de referencia para crear y poblar la base SQLite usada por GeneradorBD.

DROP TABLE IF EXISTS datos;

CREATE TABLE datos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    categoria TEXT NOT NULL CHECK(length(categoria) = 1),
    valor INTEGER NOT NULL CHECK(valor >= 0 AND valor <= 60)
);

BEGIN TRANSACTION;

INSERT INTO datos (categoria, valor) VALUES ('A', 23);
INSERT INTO datos (categoria, valor) VALUES ('G', 12);
INSERT INTO datos (categoria, valor) VALUES ('A', 14);
INSERT INTO datos (categoria, valor) VALUES ('G', 22);
INSERT INTO datos (categoria, valor) VALUES ('A', 8);
INSERT INTO datos (categoria, valor) VALUES ('G', 35);
INSERT INTO datos (categoria, valor) VALUES ('A', 45);
INSERT INTO datos (categoria, valor) VALUES ('G', 18);
INSERT INTO datos (categoria, valor) VALUES ('A', 30);
INSERT INTO datos (categoria, valor) VALUES ('G', 27);
INSERT INTO datos (categoria, valor) VALUES ('A', 5);
INSERT INTO datos (categoria, valor) VALUES ('G', 40);
INSERT INTO datos (categoria, valor) VALUES ('A', 32);
INSERT INTO datos (categoria, valor) VALUES ('G', 15);
INSERT INTO datos (categoria, valor) VALUES ('A', 19);
INSERT INTO datos (categoria, valor) VALUES ('G', 28);
INSERT INTO datos (categoria, valor) VALUES ('A', 42);
INSERT INTO datos (categoria, valor) VALUES ('G', 33);
INSERT INTO datos (categoria, valor) VALUES ('A', 11);
INSERT INTO datos (categoria, valor) VALUES ('G', 21);
INSERT INTO datos (categoria, valor) VALUES ('A', 36);
INSERT INTO datos (categoria, valor) VALUES ('G', 9);
INSERT INTO datos (categoria, valor) VALUES ('A', 25);
INSERT INTO datos (categoria, valor) VALUES ('G', 44);
INSERT INTO datos (categoria, valor) VALUES ('A', 17);
INSERT INTO datos (categoria, valor) VALUES ('G', 31);
INSERT INTO datos (categoria, valor) VALUES ('A', 50);
INSERT INTO datos (categoria, valor) VALUES ('G', 24);
INSERT INTO datos (categoria, valor) VALUES ('A', 7);
INSERT INTO datos (categoria, valor) VALUES ('G', 38);
INSERT INTO datos (categoria, valor) VALUES ('A', 29);
INSERT INTO datos (categoria, valor) VALUES ('G', 16);
INSERT INTO datos (categoria, valor) VALUES ('A', 41);
INSERT INTO datos (categoria, valor) VALUES ('G', 26);
INSERT INTO datos (categoria, valor) VALUES ('A', 13);
INSERT INTO datos (categoria, valor) VALUES ('G', 47);
INSERT INTO datos (categoria, valor) VALUES ('A', 34);
INSERT INTO datos (categoria, valor) VALUES ('G', 20);
INSERT INTO datos (categoria, valor) VALUES ('A', 3);
INSERT INTO datos (categoria, valor) VALUES ('G', 37);

COMMIT;
