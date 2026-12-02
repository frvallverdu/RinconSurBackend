package cl.duoc.rincon_sur_backend.dto;
// Este DTO recibe las credenciales que el backend comprueba durante el inicio de sesión.

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginRequest {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String contrasena;
}