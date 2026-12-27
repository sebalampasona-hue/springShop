-- Crea i DUE database del progetto, ognuno con il proprio utente.
-- Va eseguito UNA volta con psql e l'utente postgres (non dal Query Tool di
-- pgAdmin: usa comandi \ che esistono solo in psql).
\set ON_ERROR_STOP on
\encoding UTF8

CREATE ROLE archivio_user LOGIN;
CREATE ROLE ordini_user LOGIN;

\echo
\echo '>>> Scegli la password di archivio_user (mentre scrivi non si vede):'
\password archivio_user
\echo '>>> Scegli la password di ordini_user:'
\password ordini_user

CREATE DATABASE springshop_catalogo OWNER archivio_user ENCODING 'UTF8' TEMPLATE template0;
CREATE DATABASE springshop_ordini   OWNER ordini_user   ENCODING 'UTF8' TEMPLATE template0;

-- Ogni utente puo' collegarsi solo al proprio database:
-- cosi' un servizio non puo' leggere i dati dell'altro nemmeno per errore.
REVOKE CONNECT ON DATABASE springshop_catalogo FROM PUBLIC;
REVOKE CONNECT ON DATABASE springshop_ordini   FROM PUBLIC;

\connect springshop_catalogo
SET ROLE archivio_user;
\ir catalogo.sql
\echo 'Fatto: database creati e catalogo popolato.'
