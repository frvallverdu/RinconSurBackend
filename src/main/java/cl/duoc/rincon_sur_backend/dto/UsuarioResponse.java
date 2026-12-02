package cl.duoc.rincon_sur_backend.dto;
// Este DTO define los datos de usuario que el backend puede devolver sin exponer la contraseña ni su hash.

import cl.duoc.rincon_sur_backend.model.RolUsuario;

public record UsuarioResponse(
    Long id,
    String nombre,
    String email,
    RolUsuario rol,
    boolean activo
) {
}