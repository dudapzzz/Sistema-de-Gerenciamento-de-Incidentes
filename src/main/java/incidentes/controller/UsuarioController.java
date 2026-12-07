package incidentes.controller;

import incidentes.dto.request.UsuarioAtualizacaoRequestDTO;
import incidentes.dto.request.UsuarioRequestDTO;
import incidentes.dto.response.UsuarioResponseDTO;
import incidentes.model.Usuario;
import incidentes.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/usuarios")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuários", description = "Rotas para gerenciamento dos usuários")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar todos os usuários")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios obtida com sucesso")
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {

        List<UsuarioResponseDTO> usuarios = usuarioService.listarTodos();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Buscar usuário por UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UsuarioResponseDTO> buscarPorUuid(@PathVariable UUID uuid) {
        return ResponseEntity.ok(usuarioService.buscarPorUuid(uuid));
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Criar um novo usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<UsuarioResponseDTO> salvar(@RequestBody @Valid UsuarioRequestDTO dados, UriComponentsBuilder uriBuilder) {
        incidentes.dto.response.UsuarioResponseDTO usuarioSalvo = this.usuarioService.salvar(dados);
        URI uri = uriBuilder
                .path("/usuarios/{uuid}")
                .buildAndExpand(usuarioSalvo.uuid())
                .toUri();

        return ResponseEntity.created(uri).body(usuarioSalvo);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Atualizar um usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @PathVariable UUID uuid,
            @RequestBody @Valid UsuarioAtualizacaoRequestDTO dados
            ) {
        return ResponseEntity.ok(usuarioService.atualizarPorUuid(uuid, dados));
    }

    @DeleteMapping("/{uuid}")
    @Operation(summary = "Deletar usuário por UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuário excluído com sucesso"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<Void> deletar(@PathVariable UUID uuid) {
        usuarioService.excluirPorUuid(uuid);
        return ResponseEntity.noContent().build();
    }
}
