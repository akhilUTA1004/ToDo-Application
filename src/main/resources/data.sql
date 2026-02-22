-- src/main/resources/schema.sql
-- this query works when entity has the Id generation strategy to GenerationType.IDENTITY
TRUNCATE TABLE todo;
ALTER SEQUENCE IF EXISTS todo_seq RESTART WITH 1;
