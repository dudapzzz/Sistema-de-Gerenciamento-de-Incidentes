package incidentes.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenServiceJWT {

    private final Algorithm algoritmo =
            Algorithm.HMAC256("incidentes-projeto-chave-secreta-aula-2026");

    public String gerarToken(String email) {
        try {
            return JWT.create()
                    .withIssuer("incidentes-api")
                    .withSubject(email)
                    .withExpiresAt(expiracao())
                    .sign(algoritmo);
        } catch (JWTCreationException exception) {
            throw new RuntimeException("Erro ao gerar token JWT", exception);
        }
    }

    public String getSubject(String token) {
        try {
            return JWT.require(algoritmo)
                    .withIssuer("incidentes-api")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (Exception exception) {
            throw new RuntimeException("Token inválido ou expirado", exception);
        }
    }

    private Instant expiracao() {
        return LocalDateTime.now()
                .plusHours(2)
                .toInstant(ZoneOffset.of("-03:00"));
    }
}
