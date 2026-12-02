package incidentes.dto.response;

import java.util.UUID;

public record UsuarioResponseDTO(
        UUID uuid,
        String nome,
        String email,
        String permissao,
        Boolean ativo

){}
