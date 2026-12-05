package incidentes.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Date;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class TokenServiceJWT {

    public String gerarToken(User user) {
        try{
            Algorithm algorithm = Algorithm.HMAC256("secret");
            return JWT.create()
                    .withIssuer("incidentes-API")
                    .withSubject(user.getUsername())
                    .withClaim(
                            "ROLE",
                            user.getAuthorities()
                                    .stream()
                                    .map(GrantedAuthority::getAuthority)
                                    .toList()
                                    .get(0)
                    )
                    .withExpiresAt(dataExpiracao())
                    .sign(algorithm);
        } catch (JWTCreationException e){
            throw new RuntimeException("Erro ao gerar o toker JWT", e);
        }

    }
    private Date dataExpiracao() {
        return Date.from(Instant.now().plus(2, ChronoUnit.HOURS));
    }
}
