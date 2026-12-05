
package incidentes.controller;

import incidentes.dto.request.LoginRequestDTO;
import incidentes.dto.response.LoginResponseDTO;
import incidentes.service.LoginService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/login")
@Tag(
        name = "Autenticação",
        description = "Rotas para autenticação de usuários"
)
public class LoginController {

    private final AuthenticationManager manager;

    public LoginController(AuthenticationManager manager) {
        this.manager = manager;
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
    public ResponseEntity<?> autenticar(
            @RequestBody @Valid LoginRequestDTO dados
    ) {
        try {
            Authentication autenticado = manager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            dados.email(),
                            dados.senha()
                    )
            );

            return ResponseEntity.ok(Map.of(
                    "email", autenticado.getName(),
                    "permissoes", autenticado.getAuthorities()
                            .stream()
                            .map(GrantedAuthority::getAuthority)
                            .toList()
            ));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "E-mail ou senha inválidos"));
        }
    }
}