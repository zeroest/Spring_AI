-- docker exec -it rag-pgvector psql -U rag -d ragdb

SELECT datname FROM pg_database;

SELECT id, content, metadata, vector_dims(embedding) AS dimension
FROM vector_store;
-- LIMIT 3;

