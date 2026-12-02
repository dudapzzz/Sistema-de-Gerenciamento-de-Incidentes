package incidentes.dto.response;

import incidentes.model.Criticidade;
import incidentes.model.TipoAtivo;

import java.time.LocalDateTime;
import java.util.UUID;

public record AtivoResponseDTO(

        UUID uuid,
        String nome,
        TipoAtivo tipo,
        String ipOuUrl,
        Criticidade criticidade,
        UUID usuarioUuid
){}