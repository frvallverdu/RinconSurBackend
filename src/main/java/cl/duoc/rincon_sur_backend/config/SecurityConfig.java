package cl.duoc.rincon_sur_backend.config;
// Esta configuración define qué rutas son públicas y cuáles exigen un token válido. También comprueba que la cuenta siga activa y que el rol del token coincida.

import cl.duoc.rincon_sur_backend.model.Usuario;
import cl.duoc.rincon_sur_backend.repository.UsuarioRepository;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
        // El secreto llega en Base64; se decodifica para crear la llave que firma y valida los tokens.
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                "JWT_SECRET debe contener al menos 32 bytes aleatorios"
            );
        }
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return NimbusJwtEncoder.withSecretKey(jwtSecretKey).build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
        SecretKey jwtSecretKey,
        UsuarioRepository usuarioRepository
    ) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build();

        // Además de revisar firma y vencimiento, comprobamos que la cuenta siga activa y conserve el mismo rol.
        OAuth2TokenValidator<Jwt> validarCuentaYRol = jwt -> {
            Object idClaim = jwt.getClaims().get("userId");
            Long idUsuario = convertirId(idClaim);
            String rolToken = jwt.getClaimAsString("scope");

            // El ID y el rol vienen dentro del token; consultamos la base para comprobar que aún sean válidos.
            boolean cuentaValida = idUsuario != null
                && rolToken != null
                && usuarioRepository.findById(idUsuario)
                    .filter(Usuario::isActivo)
                    .map(usuario -> usuario.getRol().name().equals(rolToken))
                    .orElse(false);

            if (cuentaValida) {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                    "invalid_token",
                    "La cuenta no está activa o el rol del token ya no corresponde.",
                    null
                )
            );
        };

        // Se combinan las reglas estándar del JWT con la revisión de la cuenta guardada en MySQL.
        decoder.setJwtValidator(
            new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("rincon-sur-backend"),
                validarCuentaYRol
            )
        );
        return decoder;
    }

    // El JWT puede entregar el ID como número o texto; normalizamos ambos formatos antes de consultar MySQL.
    private static Long convertirId(Object idClaim) {
        if (idClaim instanceof Number numero) {
            return numero.longValue();
        }
        if (idClaim instanceof String texto) {
            try {
                return Long.valueOf(texto);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            // Login y registro son públicos; perfil e ingresos exigen token, administración exige ADMIN y las rutas desconocidas se bloquean.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/login", "/api/auth/registro").permitAll()
                .requestMatchers("/api/auth/perfil").authenticated()
                .requestMatchers("/api/admin/**").hasAuthority("SCOPE_ADMIN")
                .requestMatchers("/api/ingresos/**").authenticated()
                .anyRequest().denyAll()
            )
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(Customizer.withDefaults())
            );

        return http.build();
    }
}
