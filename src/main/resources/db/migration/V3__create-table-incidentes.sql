CREATE TABLE incidente (
    codigo BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    criticidade VARCHAR(255) NOT NULL,
    data_incidente TIMESTAMP,
    status VARCHAR(255) NOT NULL,
    responsavel VARCHAR(100),
    usuario_id BIGINT NOT NULL,
    CONSTRAINT fk_usuario_incidente
        FOREIGN KEY (usuario_id) REFERENCES usuario(codigo) ON DELETE CASCADE
);
