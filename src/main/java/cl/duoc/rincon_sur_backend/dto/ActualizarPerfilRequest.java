package cl.duoc.rincon_sur_backend.dto;
// Este DTO contiene los campos que una persona puede cambiar en su propio perfil.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilRequest(
    @NotBlank @Size(max = 100) String nombre,
    @NotBlank @Email @Size(max = 150) String email
) {
}