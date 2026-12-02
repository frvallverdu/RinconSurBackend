package cl.duoc.rincon_sur_backend.controller;

import cl.duoc.rincon_sur_backend.dto.LoginRequest;
import cl.duoc.rincon_sur_backend.dto.LoginResponse;
import cl.duoc.rincon_sur_backend.model.Usuario;
import cl.duoc.rincon_sur_backend.service.JwtService;
import cl.duoc.rincon_sur_backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.rincon_sur_backend.dto.RegistroUsuarioRequest;
import cl.duoc.rincon_sur_backend.dto.UsuarioResponse;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthController(
        UsuarioService usuarioService,
        JwtService jwtService
    ) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> iniciarSesion(
        @Valid @RequestBody LoginRequest solicitud
    ) {
        Usuario usuario = usuarioService.autenticar(solicitud);
        String token = jwtService.generarToken(usuario);

        LoginResponse respuesta = new LoginResponse(
            token,
            usuario.getId(),
            usuario.getNombre(),
            usuario.getEmail(),
            usuario.getRol()
        );

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(
        @Valid @RequestBody RegistroUsuarioRequest solicitud
    ) {
        Usuario usuario = usuarioService.registrar(solicitud);

        UsuarioResponse respuesta = new UsuarioResponse(
            usuario.getId(),
            usuario.getNombre(),
            usuario.getEmail(),
            usuario.getRol(),
            usuario.isActivo()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

}