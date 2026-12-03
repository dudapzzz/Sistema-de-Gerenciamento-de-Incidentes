package incidentes.service;
import incidentes.dao.IncidenteRepository;
import incidentes.dao.UsuarioRepository;
import incidentes.dto.request.IncidenteAtualizacaoRequestDTO;
import incidentes.dto.request.IncidenteRequestDTO;
import incidentes.dto.response.IncidenteResponseDTO;
import incidentes.model.Criticidade;
import incidentes.model.Incidente;
import incidentes.model.StatusIncidente;
import incidentes.model.Usuario;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class IncidenteService {

    private final IncidenteRepository incidenteRepository;
    private final UsuarioRepository usuarioRepository;

    public IncidenteService(
            IncidenteRepository incidenteRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.incidenteRepository = incidenteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<IncidenteResponseDTO> listarTodos() {

        return incidenteRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IncidenteResponseDTO> listarPorUsuarioUuid(UUID usuarioUuid) {

        buscarUsuario(usuarioUuid);

        return incidenteRepository
                .findByUsuario_UuidOrderByCodigoDesc(usuarioUuid)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidenteResponseDTO buscarPorUuid(UUID uuid) {

        Incidente incidente = incidenteRepository.findByUuid(uuid)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Incidente não encontrado: " + uuid
                        )
                );

        return converterParaDTO(incidente);
    }

    @Transactional
    public IncidenteResponseDTO salvar(IncidenteRequestDTO dados) {
        Incidente incidente = converterParaEntidade(dados);
        normalizarCampos(incidente);

        Incidente salvo = incidenteRepository.save(incidente);

        return converterParaDTO(salvo);
    }

    @Transactional
    public IncidenteResponseDTO atualizarPorUuid(
            UUID uuid,
            IncidenteAtualizacaoRequestDTO dados
    ) {

        Incidente existente = incidenteRepository.findByUuid(uuid)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Incidente não encontrado: " + uuid
                        )
                );

        existente.setTitulo(dados.titulo());
        existente.setDescricao(dados.descricao());
        existente.setCriticidade(dados.criticidade());
        existente.setStatus(dados.status());
        existente.setResponsavel(dados.responsavel());

        normalizarCampos(existente);

        Incidente atualizado = incidenteRepository.save(existente);

        return converterParaDTO(atualizado);
    }

    @Transactional
    public void excluirPorUuid(UUID uuid) {

        Incidente incidente = incidenteRepository.findByUuid(uuid)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Incidente não encontrado: " + uuid
                        )
                );

        incidenteRepository.delete(incidente);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> contarPorStatus(UUID usuarioUuid) {

        buscarUsuario(usuarioUuid);

        return converterResultado(
                incidenteRepository.getEstatisticasStatusRaw(usuarioUuid)
        );
    }

    @Transactional(readOnly = true)
    public Map<String, Long> contarPorCriticidade(UUID usuarioUuid) {

        buscarUsuario(usuarioUuid);

        return converterResultado(
                incidenteRepository.getEstatisticasCriticidadeRaw(usuarioUuid)
        );
    }

    @Transactional(readOnly = true)
    public long contarPorStatus(
            UUID usuarioUuid,
            StatusIncidente status
    ) {

        buscarUsuario(usuarioUuid);

        return incidenteRepository
                .countByStatusAndUsuario_Uuid(status, usuarioUuid);
    }

    @Transactional(readOnly = true)
    public long contarPorCriticidade(
            UUID usuarioUuid,
            Criticidade criticidade
    ) {

        buscarUsuario(usuarioUuid);

        return incidenteRepository.countByCriticidadeAndUsuario_Uuid(
                criticidade,
                usuarioUuid
        );
    }

    private Usuario buscarUsuario(UUID uuid) {

        return usuarioRepository.findByUuid(uuid)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Usuário não encontrado: " + uuid
                        )
                );
    }

    private Incidente converterParaEntidade(IncidenteRequestDTO dados) {

        Incidente incidente = new Incidente();

        incidente.setTitulo(dados.titulo());
        incidente.setDescricao(dados.descricao());
        incidente.setCriticidade(dados.criticidade());
        incidente.setResponsavel(dados.responsavel());

        Usuario usuario = buscarUsuario(dados.usuarioUuid());
        incidente.setUsuario(usuario);

        return incidente;
    }

    private IncidenteResponseDTO converterParaDTO(Incidente incidente) {

        return new IncidenteResponseDTO(
                incidente.getUuid(),
                incidente.getTitulo(),
                incidente.getDescricao(),
                incidente.getCriticidade(),
                incidente.getDataIncidente(),
                incidente.getStatus(),
                incidente.getResponsavel(),
                incidente.getUsuario().getUuid()
        );
    }

    private Map<String, Long> converterResultado(List<Object[]> resultado) {

        Map<String, Long> mapa = new LinkedHashMap<>();

        for (Object[] linha : resultado) {

            mapa.put(
                    String.valueOf(linha[0]),
                    ((Number) linha[1]).longValue()
            );
        }

        return mapa;
    }

    private void normalizarCampos(Incidente incidente) {

        if (incidente.getTitulo() != null) {
            incidente.setTitulo(incidente.getTitulo().trim());
        }

        if (incidente.getDescricao() != null) {
            incidente.setDescricao(incidente.getDescricao().trim());
        }

        if (incidente.getResponsavel() != null) {

            String responsavel = incidente.getResponsavel().trim();

            incidente.setResponsavel(
                    responsavel.isEmpty() ? null : responsavel
            );
        }
    }
}
