-- Run ONCE as the postgres user (psql or pgAdmin) before the first start of the application.
-- The tables are created automatically by the application from src/main/resources/schema.sql.
--
--   psql -U postgres -h localhost -f db/create-database.sql
--
CREATE DATABASE wifi_support_db;
