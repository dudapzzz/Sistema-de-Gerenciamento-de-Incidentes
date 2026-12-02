package incidentes.dto.response;

import incidentes.model.Criticidade;
import incidentes.model.StatusIncidente;

import java.time.LocalDateTime;
import java.util.UUID;

public record IncidenteResponseDTO (
        UUID uuid,
        String titulo,
        String descricao,
        Criticidade criticidade,
        LocalDateTime dataIncidente,
        StatusIncidente status,
        String responsavel,
        UUID usuarioUuid
){}