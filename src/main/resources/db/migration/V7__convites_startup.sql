ALTER TABLE startup ADD COLUMN fundador_id BIGINT REFERENCES usuario(id);
CREATE TABLE convite_startup (
    codigo UUID PRIMARY KEY,
    startup_id BIGINT NOT NULL REFERENCES startup(id),
    email VARCHAR(254) NOT NULL,
    expira_em TIMESTAMP WITH TIME ZONE NOT NULL
);
