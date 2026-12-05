
package incidentes.service;

import incidentes.dao.AtivoRepository;
import incidentes.dao.UsuarioRepository;
import incidentes.dto.request.AtivoRequestDTO;
import incidentes.dto.response.AtivoResponseDTO;
import incidentes.model.Ativo;
import incidentes.model.Usuario;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AtivoService {

    private final AtivoRepository ativoRepository;
    private final UsuarioRepository usuarioRepository;

    public AtivoService(
            AtivoRepository ativoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.ativoRepository = ativoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<AtivoResponseDTO> listarTodos() {

        return ativoRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AtivoResponseDTO> listarPorUsuarioUuid(UUID usuarioUuid) {

        buscarUsuario(usuarioUuid);

        return ativoRepository
                .findByUsuario_UuidOrderByIdDesc(usuarioUuid)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public AtivoResponseDTO buscarPorUuid(UUID uuid) {

        Ativo ativo = ativoRepository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ativo não encontrado para o UUID: " + uuid
                ));

        return converterParaDTO(ativo);
    }

    @Transactional
    public AtivoResponseDTO salvar(AtivoRequestDTO dados) {

        Ativo ativo = converterParaEntidade(dados);

        normalizarCampos(ativo);

        Ativo ativoSalvo = ativoRepository.save(ativo);

        return converterParaDTO(ativoSalvo);
    }

    @Transactional
    public AtivoResponseDTO atualizarPorUuid(
            UUID uuid,
            AtivoRequestDTO dados
    ) {
        Ativo existente = ativoRepository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ativo não encontrado para o UUID: " + uuid
                ));

        existente.setNome(dados.nome());
        existente.setTipo(dados.tipo());
        existente.setIpOuUrl(dados.ipOuUrl());
        existente.setCriticidade(dados.criticidade());

        Usuario usuario = buscarUsuario(dados.usuarioUuid());
        existente.setUsuario(usuario);

        normalizarCampos(existente);

        Ativo atualizado = ativoRepository.save(existente);

        return converterParaDTO(atualizado);
    }

    @Transactional
    public void excluirPorUuid(UUID uuid) {

        Ativo ativo = ativoRepository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ativo não encontrado para o UUID: " + uuid
                ));

        ativoRepository.delete(ativo);
    }

    private Usuario buscarUsuario(UUID uuid) {

        return usuarioRepository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Usuário não encontrado para o UUID: " + uuid
                ));
    }

    private Ativo converterParaEntidade(AtivoRequestDTO dados) {

        Ativo ativo = new Ativo();

        ativo.setNome(dados.nome());
        ativo.setTipo(dados.tipo());
        ativo.setIpOuUrl(dados.ipOuUrl());
        ativo.setCriticidade(dados.criticidade());

        Usuario usuario = buscarUsuario(dados.usuarioUuid());
        ativo.setUsuario(usuario);

        return ativo;
    }

    private AtivoResponseDTO converterParaDTO(Ativo ativo) {

        return new AtivoResponseDTO(
                ativo.getUuid(),
                ativo.getNome(),
                ativo.getTipo(),
                ativo.getIpOuUrl(),
                ativo.getCriticidade(),
                ativo.getUsuario().getUuid()
        );
    }

    private void normalizarCampos(Ativo ativo) {

        if (ativo.getNome() != null) {
            ativo.setNome(ativo.getNome().trim());
        }

        if (ativo.getIpOuUrl() != null) {

            String ipOuUrl = ativo.getIpOuUrl().trim();

            // Se o campo estiver vazio, armazena null.
            ativo.setIpOuUrl(
                    ipOuUrl.isEmpty() ? null : ipOuUrl
            );
        }
    }
}
