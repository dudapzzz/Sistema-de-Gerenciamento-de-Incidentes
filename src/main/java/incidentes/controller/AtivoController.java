
package incidentes.controller;

import incidentes.dto.request.AtivoRequestDTO;
import incidentes.dto.response.AtivoResponseDTO;
import incidentes.service.AtivoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/ativos")
@Tag(
        name = "Ativos",
        description = "Rotas para gerenciamento de ativos de TI"
)
@SecurityRequirement(name = "bearerAuth")
public class AtivoController {

    private final AtivoService ativoService;

    public AtivoController(AtivoService ativoService) {
        this.ativoService = ativoService;
    }

    @GetMapping
    @Operation(
            summary = "Listar ativos",
            description = "Lista todos os ativos ou filtra pelo UUID do usuário"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de ativos obtida com sucesso"
    )
    public ResponseEntity<List<AtivoResponseDTO>> listar(
            @RequestParam(required = false) UUID usuarioUuid
    ) {

        List<AtivoResponseDTO> ativos = usuarioUuid == null
                ? ativoService.listarTodos()
                : ativoService.listarPorUsuarioUuid(usuarioUuid);

        return ResponseEntity.ok(ativos);
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Buscar um ativo por UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ativo encontrado"),
            @ApiResponse(responseCode = "404", description = "Ativo não encontrado")
    })
    public ResponseEntity<AtivoResponseDTO> buscarPorUuid(
            @PathVariable UUID uuid
    ) {

        return ResponseEntity.ok(ativoService.buscarPorUuid(uuid));
    }

    @PostMapping
    @Operation(summary = "Cadastrar um novo ativo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ativo criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<AtivoResponseDTO> salvar(
            @RequestBody @Valid AtivoRequestDTO dados,
            UriComponentsBuilder uriBuilder
    ) {

        AtivoResponseDTO ativoSalvo = ativoService.salvar(dados);

        URI uri = uriBuilder
                .path("/ativos/{uuid}")
                .buildAndExpand(ativoSalvo.uuid())
                .toUri();

        return ResponseEntity.created(uri).body(ativoSalvo);
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Atualizar um ativo por UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ativo atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Ativo não encontrado")
    })
    public ResponseEntity<AtivoResponseDTO> atualizar(
            @PathVariable UUID uuid,
            @RequestBody @Valid AtivoRequestDTO dados
    ) {

        return ResponseEntity.ok(
                ativoService.atualizarPorUuid(uuid, dados)
        );
    }

    @DeleteMapping("/{uuid}")
    @Operation(summary = "Excluir um ativo por UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ativo excluído com sucesso"),
            @ApiResponse(responseCode = "404", description = "Ativo não encontrado")
    })
    public ResponseEntity<Void> excluir(@PathVariable UUID uuid) {

        ativoService.excluirPorUuid(uuid);

        return ResponseEntity.noContent().build();
    }
}
