package cl.duoc.rincon_sur_backend.dto;

import cl.duoc.rincon_sur_backend.model.RolUsuario;

public record UsuarioResponse(
    Long id,
    String nombre,
    String email,
    RolUsuario rol,
    boolean activo
) {
}