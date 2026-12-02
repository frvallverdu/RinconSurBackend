package cl.duoc.rincon_sur_backend.dto;
// Este DTO reúne el token JWT y los datos de la cuenta que el backend devuelve después de un inicio de sesión correcto.

import cl.duoc.rincon_sur_backend.model.RolUsuario;

public record LoginResponse(
    String token,
    Long id,
    String nombre,
    String email,
    RolUsuario rol
) {
}