-- Tabelle del database springshop_ordini. Eseguito a ogni avvio: IF NOT EXISTS
-- fa si' che i dati gia' presenti non vengano toccati.

CREATE TABLE IF NOT EXISTS utente (
    id       INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE
);

-- Il login arrivera' nel prossimo rilascio: per ora esiste un solo utente
INSERT INTO utente (username) VALUES ('cliente') ON CONFLICT (username) DO NOTHING;

-- prodotto_id non e' una chiave esterna: i prodotti stanno nel database dell'altro servizio
CREATE TABLE IF NOT EXISTS elemento_carrello (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utente_id       INTEGER       NOT NULL REFERENCES utente(id),
    prodotto_id     INTEGER       NOT NULL,
    nome            VARCHAR(150)  NOT NULL,
    prezzo_unitario NUMERIC(10,2) NOT NULL,
    quantita        INTEGER       NOT NULL CHECK (quantita BETWEEN 1 AND 99),
    immagine        VARCHAR(255)  NOT NULL,
    UNIQUE (utente_id, prodotto_id)
);

CREATE TABLE IF NOT EXISTS ordine (
    id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utente_id INTEGER       NOT NULL REFERENCES utente(id),
    creato_il TIMESTAMP     NOT NULL,
    totale    NUMERIC(14,2) NOT NULL
);

-- Stato dell'ordine. ALTER e non CREATE: aggiunge la colonna anche a una tabella che esiste gia',
-- e DEFAULT la riempie negli ordini vecchi
ALTER TABLE ordine ADD COLUMN IF NOT EXISTS stato VARCHAR(20) NOT NULL DEFAULT 'CONFERMATO'
    CHECK (stato IN ('CONFERMATO', 'ANNULLATO'));

-- Copia dei dati del prodotto al momento dell'acquisto: se poi il prodotto cambia
-- prezzo o viene cancellato, l'ordine resta com'era
CREATE TABLE IF NOT EXISTS riga_ordine (
    id              INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ordine_id       INTEGER       NOT NULL REFERENCES ordine(id),
    prodotto_id     INTEGER       NOT NULL,
    nome            VARCHAR(150)  NOT NULL,
    marca           VARCHAR(100)  NOT NULL,
    descrizione     VARCHAR(1000) NOT NULL,
    prezzo_unitario NUMERIC(10,2) NOT NULL,
    quantita        INTEGER       NOT NULL,
    immagine        VARCHAR(255)  NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_ordine_utente ON ordine(utente_id);
CREATE INDEX IF NOT EXISTS idx_riga_ordine ON riga_ordine(ordine_id);
