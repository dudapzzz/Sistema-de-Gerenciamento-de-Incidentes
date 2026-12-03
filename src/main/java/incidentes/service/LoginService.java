package incidentes.service;

import incidentes.dao.UsuarioRepository;
import incidentes.dto.request.LoginRequestDTO;
import incidentes.dto.response.LoginResponseDTO;
import incidentes.infra.CredenciaisInvalidasException;
import incidentes.model.Usuario;
import org.springframework.stereotype.Service;


@Service
public class LoginService {
    private final UsuarioRepository repository;
    public LoginService(UsuarioRepository repository){
        this.repository = repository;
    }

    public LoginResponseDTO autenticar(LoginRequestDTO dados) {
        String emailNormalizado = dados.email().trim().toLowerCase();

        Usuario usuario = repository.findByEmail(emailNormalizado)
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!usuario.isAtivo() || !usuario.getSenha().equals(dados.senha())) {
            throw new CredenciaisInvalidasException();
        }

        return new LoginResponseDTO(
                usuario.getUuid(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }

}