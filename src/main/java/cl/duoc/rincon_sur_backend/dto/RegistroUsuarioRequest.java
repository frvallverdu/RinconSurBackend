package cl.duoc.rincon_sur_backend.dto;
// Este DTO define los campos que debe enviar la aplicación para crear una cuenta y validar su contenido.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistroUsuarioRequest {
    @NotBlank
    private String nombre;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String contrasena;
}
