package incidentes.controller;

import incidentes.dto.request.LoginRequestDTO;
import incidentes.dto.response.TokenResponseDTO;
import incidentes.infra.security.TokenServiceJWT;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Autenticação", description = "Login e geração de token JWT")
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final TokenServiceJWT tokenService;

    public LoginController(
            AuthenticationManager authenticationManager,
            TokenServiceJWT tokenService
    ) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário", description = "Recebe e-mail e senha e retorna um token JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado; token retornado"),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos"),
            @ApiResponse(responseCode = "400", description = "Dados informados são inválidos")
    })
    public ResponseEntity<TokenResponseDTO> login(
            @RequestBody @Valid LoginRequestDTO dados
    ) {
        try {
            var credenciais = new UsernamePasswordAuthenticationToken(
                    dados.email(),
                    dados.senha()
            );

            var autenticacao = authenticationManager.authenticate(credenciais);
            var token = tokenService.gerarToken(autenticacao.getName());

            return ResponseEntity.ok(new TokenResponseDTO(token));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(401).build();
        }
    }
}
