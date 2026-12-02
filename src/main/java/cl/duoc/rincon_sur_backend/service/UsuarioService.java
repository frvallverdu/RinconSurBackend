package cl.duoc.rincon_sur_backend.service;

import cl.duoc.rincon_sur_backend.dto.EditarUsuarioRequest;
import cl.duoc.rincon_sur_backend.dto.ActualizarPerfilRequest;
import cl.duoc.rincon_sur_backend.dto.LoginRequest;
import cl.duoc.rincon_sur_backend.dto.RegistroUsuarioRequest;
import cl.duoc.rincon_sur_backend.dto.UsuarioResponse;
import cl.duoc.rincon_sur_backend.model.RolUsuario;
import cl.duoc.rincon_sur_backend.model.Usuario;
import cl.duoc.rincon_sur_backend.repository.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(RegistroUsuarioRequest solicitud) {
        String email = solicitud.getEmail().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El correo ya está registrado"
            );
        }

        Usuario nuevoUsuario = new Usuario(
            null,
            solicitud.getNombre().trim(),
            email,
            passwordEncoder.encode(solicitud.getContrasena()),
            RolUsuario.TRABAJADOR,
            true
        );
        return usuarioRepository.save(nuevoUsuario);
    }

    public Usuario autenticar(LoginRequest solicitud) {
        String email = solicitud.getEmail().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Correo o contraseña incorrectos"
            ));

        boolean contrasenaCorrecta = passwordEncoder.matches(
            solicitud.getContrasena(),
            usuario.getPasswordHash()
        );
        if (!contrasenaCorrecta || !usuario.isActivo()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Correo o contraseña incorrectos"
            );
        }

        return usuario;
    }

    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
            .stream()
            .map(this::aRespuesta)
            .toList();
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(Long id, EditarUsuarioRequest solicitud) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));

        String email = solicitud.email().trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByEmailIgnoreCase(email).ifPresent(otroUsuario -> {
            if (!otroUsuario.getId().equals(id)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado por otro usuario"
                );
            }
        });

        if (usuario.isActivo()
            && usuario.getRol() == RolUsuario.ADMIN
            && solicitud.rol() != RolUsuario.ADMIN
            && usuarioRepository.countByRolAndActivoTrue(RolUsuario.ADMIN) <= 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede quitar el rol al último ADMIN activo"
            );
        }

        usuario.actualizarDatos(solicitud.nombre().trim(), email, solicitud.rol());
        
        return aRespuesta(usuario);
    }

    @Transactional
    public void desactivarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));

        if (!usuario.isActivo()) {
            return;
        }

        if (usuario.getRol() == RolUsuario.ADMIN
            && usuarioRepository.countByRolAndActivoTrue(RolUsuario.ADMIN) <= 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede desactivar al último ADMIN activo"
            );
        }

        usuario.desactivar();
    }

    @Transactional
    public void activarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));
        usuario.activar();
    }

    @Transactional
    public void eliminarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));

        if (usuario.isActivo()
            && usuario.getRol() == RolUsuario.ADMIN
            && usuarioRepository.countByRolAndActivoTrue(RolUsuario.ADMIN) <= 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar al último ADMIN activo"
            );
        }

        usuarioRepository.delete(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(String emailAutenticado) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));

        if (!usuario.isActivo()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "La cuenta está desactivada"
            );
        }

        return aRespuesta(usuario);
    }

    @Transactional
    public Usuario actualizarPerfil(
        String emailAutenticado,
        ActualizarPerfilRequest solicitud
    ) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            ));

        if (!usuario.isActivo()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "La cuenta está desactivada"
            );
        }

        String emailNuevo = solicitud.email().trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByEmailIgnoreCase(emailNuevo).ifPresent(otroUsuario -> {
            if (!otroUsuario.getId().equals(usuario.getId())) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado por otro usuario"
                );
            }
        });

        usuario.actualizarDatos(
            solicitud.nombre().trim(),
            emailNuevo,
            usuario.getRol()
        );
        return usuario;
    }
    private UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNombre(),
            usuario.getEmail(),
            usuario.getRol(),
            usuario.isActivo()
        );
    }
}