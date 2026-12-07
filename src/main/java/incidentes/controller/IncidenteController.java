
package incidentes.controller;

import incidentes.dto.request.IncidenteAtualizacaoRequestDTO;
import incidentes.dto.request.IncidenteRequestDTO;
import incidentes.dto.response.IncidenteResponseDTO;
import incidentes.service.IncidenteService;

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
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/incidentes")
@Tag(
        name = "Incidentes",
        description = "Rotas para gerenciamento de incidentes"
)
@SecurityRequirement(name = "bearerAuth")
public class IncidenteController {

    private final IncidenteService service;

    public IncidenteController(IncidenteService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "Listar incidentes",
            description = "Retorna os incidentes cadastrados ou filtra pelo UUID do usuário"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista obtida com sucesso"
    )
    public ResponseEntity<List<IncidenteResponseDTO>> listar(
            @RequestParam(required = false) UUID usuarioUuid
    ) {

        List<IncidenteResponseDTO> incidentes = usuarioUuid == null
                ? service.listarTodos()
                : service.listarPorUsuarioUuid(usuarioUuid);

        return ResponseEntity.ok(incidentes);
    }

    @GetMapping("/{uuid}")
    @Operation(
            summary = "Buscar incidente por UUID",
            description = "Retorna as informações de um incidente com base no UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incidente encontrado"),
            @ApiResponse(responseCode = "404", description = "Incidente não encontrado")
    })
    public ResponseEntity<IncidenteResponseDTO> buscarPorUuid(
            @PathVariable UUID uuid
    ) {

        return ResponseEntity.ok(service.buscarPorUuid(uuid));
    }

    @PostMapping
    @Operation(
            summary = "Criar incidente",
            description = "Cadastra um novo incidente"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Incidente cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<IncidenteResponseDTO> criar(
            @RequestBody @Valid IncidenteRequestDTO dados,
            UriComponentsBuilder uriBuilder
    ) {

        IncidenteResponseDTO salvo = service.salvar(dados);

        URI uri = uriBuilder
                .path("/incidentes/{uuid}")
                .buildAndExpand(salvo.uuid())
                .toUri();

        return ResponseEntity.created(uri).body(salvo);
    }

    @PutMapping("/{uuid}")
    @Operation(
            summary = "Atualizar incidente",
            description = "Atualiza os dados de um incidente existente"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incidente atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Incidente não encontrado")
    })
    public ResponseEntity<IncidenteResponseDTO> atualizar(
            @PathVariable UUID uuid,
            @RequestBody @Valid IncidenteAtualizacaoRequestDTO dados
    ) {

        return ResponseEntity.ok(
                service.atualizarPorUuid(uuid, dados)
        );
    }

    @DeleteMapping("/{uuid}")
    @Operation(
            summary = "Excluir incidente por UUID",
            description = "Remove o incidente identificado pelo UUID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Incidente excluído com sucesso"),
            @ApiResponse(responseCode = "404", description = "Incidente não encontrado")
    })
    public ResponseEntity<Void> excluir(@PathVariable UUID uuid) {

        service.excluirPorUuid(uuid);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estatisticas/status")
    @Operation(
            summary = "Obter estatísticas por status",
            description = "Retorna a contagem de incidentes agrupados por status para determinado usuário"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estatísticas obtidas com sucesso"),
            @ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<Map<String, Long>> estatisticasStatus(
            @RequestParam UUID usuarioUuid
    ) {

        return ResponseEntity.ok(
                service.contarPorStatus(usuarioUuid)
        );
    }

    @GetMapping("/estatisticas/criticidade")
    @Operation(
            summary = "Obter estatísticas por criticidade",
            description = "Retorna a contagem de incidentes agrupados por nível de criticidade para determinado usuário"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estatísticas obtidas com sucesso"),
            @ApiResponse(responseCode = "400", description = "UUID inválido"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<Map<String, Long>> estatisticasCriticidade(
            @RequestParam UUID usuarioUuid
    ) {

        return ResponseEntity.ok(
                service.contarPorCriticidade(usuarioUuid)
        );
    }
}
