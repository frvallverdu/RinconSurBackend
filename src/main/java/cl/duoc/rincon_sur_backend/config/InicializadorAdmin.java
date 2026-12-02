package cl.duoc.rincon_sur_backend.config;
// Este inicializador revisa al arrancar si ya hay un administrador y, si falta, crea el primero usando las variables de entorno.

import cl.duoc.rincon_sur_backend.model.RolUsuario;
import cl.duoc.rincon_sur_backend.model.Usuario;
import cl.duoc.rincon_sur_backend.repository.UsuarioRepository;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class InicializadorAdmin implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(InicializadorAdmin.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String contrasena;

    public InicializadorAdmin(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder,
        @Value("${ADMIN_EMAIL:}") String email,
        @Value("${ADMIN_PASSWORD:}") String contrasena
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.contrasena = contrasena;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Si ya hay un administrador, no se crea otro en cada inicio del backend.
        if (usuarioRepository.existsByRol(RolUsuario.ADMIN)) {
            logger.info("Ya existe una cuenta ADMIN");
            return;
        }

        // Si no se configuraron credenciales, se omite el alta inicial y el resto del backend puede arrancar.
        if (email.isBlank() && contrasena.isBlank()) {
            logger.warn("No se creó el ADMIN: faltan ADMIN_EMAIL y ADMIN_PASSWORD");
            return;
        }

        // Evitamos crear una cuenta incompleta cuando se entrega solo una de las dos variables.
        if (email.isBlank() || contrasena.isBlank()) {
            throw new IllegalStateException(
                "Configura ADMIN_EMAIL y ADMIN_PASSWORD para crear el ADMIN inicial"
            );
        }

        // Normalizar el correo evita duplicados por espacios o por diferencias entre mayúsculas y minúsculas.
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new IllegalStateException(
                "El correo configurado para el ADMIN ya pertenece a otro usuario"
            );
        }

        // La contraseña se convierte en hash antes de guardarla; el texto original no se almacena en la tabla.
        Usuario administrador = new Usuario(
            null,
            "Administrador",
            emailNormalizado,
            passwordEncoder.encode(contrasena),
            RolUsuario.ADMIN,
            true
        );

        usuarioRepository.save(administrador);
        logger.info("Se creó la cuenta ADMIN inicial: {}", emailNormalizado);
    }
}