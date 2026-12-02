package cl.duoc.rincon_sur_backend.dto;
// Este DTO contiene los campos que el administrador puede modificar en una cuenta.

import cl.duoc.rincon_sur_backend.model.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EditarUsuarioRequest(
    @NotBlank @Size(max = 100) String nombre,
    @NotBlank @Email @Size(max = 150) String email,
    @NotNull RolUsuario rol
) {
}