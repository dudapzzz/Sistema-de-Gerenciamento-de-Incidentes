package incidentes.dto.request;

import incidentes.model.Criticidade;
import incidentes.model.StatusIncidente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IncidenteAtualizacaoRequestDTO (
        @NotBlank(message = "o titulo é obrigatorio")
        @Size(min=5, max = 255, message = "o titulo deve ter entre 5 e 255 caracteres")
        String titulo,

        @NotBlank(message = "Descrição é obrigatória")
        @Size(min = 10, max = 2000,
                message = "A descrição deve ter entre 10 e 2000 caracteres")
        String descricao,

        @NotNull(message = "Criticidade é obrigatória")
        Criticidade criticidade,

        @NotNull(message = "Status é obrigatório")
        StatusIncidente status,

        @Size(max = 100,
                message = "Responsável deve ter no máximo 100 caracteres")
        String responsavel

){}