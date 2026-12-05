
package incidentes.controller;

import incidentes.dto.request.LoginRequestDTO;
import incidentes.dto.response.LoginResponseDTO;
import incidentes.service.LoginService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
@Tag(
        name = "Autenticação",
        description = "Rotas para autenticação de usuários"
)
public class LoginController {

    private final LoginService service;

    public LoginController(LoginService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
            summary = "Autenticar usuário",
            description = "Verifica as credenciais informadas pelo usuário"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Autenticação realizada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados de entrada inválidos"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "E-mail ou senha incorretos"
            )
    })
    public ResponseEntity<LoginResponseDTO> autenticar(
            @RequestBody @Valid LoginRequestDTO dados
    ) {

        LoginResponseDTO resposta = service.autenticar(dados);

        return ResponseEntity.ok(resposta);
    }
}
