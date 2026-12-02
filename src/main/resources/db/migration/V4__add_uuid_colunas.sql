ALTER TABLE usuario
    ADD COLUMN uuid UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE;

ALTER TABLE ativo
    ADD COLUMN uuid UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE;

ALTER TABLE incidente
    ADD COLUMN uuid UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE;
