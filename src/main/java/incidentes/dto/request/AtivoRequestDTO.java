package incidentes.dto.request;

import incidentes.model.Criticidade;
import incidentes.model.TipoAtivo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AtivoRequestDTO(

    @NotBlank(message = "o nome do ativo é obrigatório")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres")
    String nome,

    @NotNull(message = "Tipo do ativo é obrigatorio")
    TipoAtivo tipo,

    @Size(max = 255, message = "IP ou URL no max 255 caracteres")
    String ipOuUrl,

    @NotNull(message = "criticidade é obrigatoria")
    Criticidade criticidade,

    @NotNull(message = "UUID do usuario é obrigatorio")
    UUID usuarioUuid


){}
