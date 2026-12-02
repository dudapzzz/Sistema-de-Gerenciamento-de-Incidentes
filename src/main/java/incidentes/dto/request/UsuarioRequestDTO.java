package incidentes.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO (

        @NotBlank(message = "o nome é obrigatório")
        String nome,

        @NotBlank(message = "email é obrigatorio")
        @Email(message = "email inválido")
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String senha
){}
