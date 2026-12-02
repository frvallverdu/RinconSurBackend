package cl.duoc.rincon_sur_backend.service;
// Este servicio crea el token JWT que la aplicación recibe al iniciar sesión y usa después para identificarse ante el backend.

import cl.duoc.rincon_sur_backend.model.Usuario;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();

        // El token identifica al usuario y su rol, y deja de ser válido después de ocho horas.
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("rincon-sur-backend")
            .issuedAt(ahora)
            .expiresAt(ahora.plus(8, ChronoUnit.HOURS))
            .subject(usuario.getEmail())
            .claim("userId", usuario.getId())
            .claim("scope", usuario.getRol().name())
            .build();

        return jwtEncoder.encode(
            JwtEncoderParameters.from(claims)
        ).getTokenValue();
    }
}