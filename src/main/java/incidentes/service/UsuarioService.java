
package incidentes.service;

import incidentes.dao.UsuarioRepository;
import incidentes.dto.request.UsuarioAtualizacaoRequestDTO;
import incidentes.dto.request.UsuarioRequestDTO;
import incidentes.dto.response.UsuarioResponseDTO;
import incidentes.model.Usuario;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {

        return repository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorUuid(UUID uuid) {

        Usuario usuario = repository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Usuário não encontrado para o UUID: " + uuid
                ));

        return converterParaDTO(usuario);
    }

    @Transactional
    public UsuarioResponseDTO salvar(UsuarioRequestDTO dados) {

        String nome = dados.nome().trim();
        String email = dados.email().trim().toLowerCase();

        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Já existe um usuário cadastrado com este e-mail"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(nome);
        usuario.setEmail(email);

        usuario.setSenha(passwordEncoder.encode(dados.senha()));

        // Todo usuário novo começa com a permissão padrão.
        usuario.setPermissao("ROLE_USER");

        usuario.setAtivo(true);

        Usuario salvo = repository.save(usuario);

        return converterParaDTO(salvo);
    }

    @Transactional
    public UsuarioResponseDTO atualizarPorUuid(
            UUID uuid,
            UsuarioAtualizacaoRequestDTO dados
    ) {

        Usuario existente = repository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Usuário não encontrado para o UUID: " + uuid
                ));

        String email = dados.email().trim().toLowerCase();

        repository.findByEmail(email).ifPresent(usuarioEncontrado -> {
            if (!usuarioEncontrado.getUuid().equals(uuid)) {
                throw new IllegalArgumentException(
                        "Este e-mail já está sendo utilizado por outro usuário"
                );
            }
        });

        existente.setNome(dados.nome().trim());
        existente.setEmail(email);

        if (dados.senha() != null && !dados.senha().isBlank()) {
            existente.setSenha(passwordEncoder.encode(dados.senha()));
        }

        Usuario atualizado = repository.save(existente);

        return converterParaDTO(atualizado);
    }

    @Transactional
    public void excluirPorUuid(UUID uuid) {

        Usuario usuario = repository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Usuário não encontrado para o UUID: " + uuid
                ));

        repository.delete(usuario);
    }

    private UsuarioResponseDTO converterParaDTO(Usuario usuario) {

        return new UsuarioResponseDTO(
                usuario.getUuid(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPermissao(),
                usuario.getAtivo()
        );
    }
}
