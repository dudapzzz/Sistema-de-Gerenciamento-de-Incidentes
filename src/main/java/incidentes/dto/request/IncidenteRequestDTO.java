package incidentes.dto.request;

import incidentes.model.Criticidade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record IncidenteRequestDTO (

        @NotBlank(message = "O titulo é obrigatorio")
        @Size(min = 5, max = 255, message = "o titulo deve ter entre 5 e 255 caracteres")
        String titulo,

        @NotBlank(message = "descricao é obrigatoria")
        @Size(min = 10, max = 2000, message = "a descricao deve ter entre 10 e 2000 caracteres")
        String descricao,

        @NotNull(message = "a criticidade é obrigatória")
        Criticidade criticidade,

        @Size(max = 100, message = "responsável deve ter no max 100 caracteres")
        String responsavel,

        @NotNull(message = "UUID é obrigatorio")
        UUID usuarioUuid

){}
