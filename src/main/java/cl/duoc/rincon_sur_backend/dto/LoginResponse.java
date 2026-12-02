package cl.duoc.rincon_sur_backend.dto;

import cl.duoc.rincon_sur_backend.model.RolUsuario;

public record LoginResponse(
    String token,
    Long id,
    String nombre,
    String email,
    RolUsuario rol
) {
}