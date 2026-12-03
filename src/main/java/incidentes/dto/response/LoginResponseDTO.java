
package incidentes.dto.response;

import java.util.UUID;

public record LoginResponseDTO(
        UUID uuid,
        String nome,
        String email
) {}
