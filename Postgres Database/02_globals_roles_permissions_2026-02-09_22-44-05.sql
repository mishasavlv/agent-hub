--
-- PostgreSQL database cluster dump
--

\restrict yz6efOlg2CYUDclSPH2KP7g8jLebufjfxjoAPhekl2P5koLxY0Lep3SUBzmdYB9

SET default_transaction_read_only = off;

SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

--
-- Roles
--

CREATE ROLE ah_middleware;
ALTER ROLE ah_middleware WITH NOSUPERUSER INHERIT NOCREATEROLE NOCREATEDB LOGIN NOREPLICATION NOBYPASSRLS PASSWORD 'SCRAM-SHA-256$4096:MM8VtByoPrbKpiTZwANs7w==$FbHJw7uSRqIysSzCUuTGKZ6DDK+WGUm7S82D7a3s5Rc=:4fJdK37nJbkB8bHUTH09+L9Cj54ZWUqoIIGJHz9nQl0=';
CREATE ROLE postgres;
ALTER ROLE postgres WITH SUPERUSER INHERIT CREATEROLE CREATEDB LOGIN REPLICATION BYPASSRLS PASSWORD 'SCRAM-SHA-256$4096:ee+UQw0mh9BUnASvc0d7Sw==$fCft3be7klOgupTsHIE0h4BqeElDP3i6WchDNf2tloY=:5v/xCQRur1wnvP3rsbUc82UJM2x7WO4XIXVCokvkjy8=';

--
-- User Configurations
--

--
-- User Config "ah_middleware"
--

ALTER ROLE ah_middleware SET search_path TO 'agenthub', 'public';








\unrestrict yz6efOlg2CYUDclSPH2KP7g8jLebufjfxjoAPhekl2P5koLxY0Lep3SUBzmdYB9

--
-- PostgreSQL database cluster dump complete
--

