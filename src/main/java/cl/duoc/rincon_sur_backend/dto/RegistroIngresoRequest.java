package cl.duoc.rincon_sur_backend.dto;
// Este DTO valida y recibe los datos necesarios para guardar un nuevo ingreso.

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class RegistroIngresoRequest {

    @NotBlank
    @Size(max = 36)
    private String idLocal;

    @NotNull
    @Min(1)
    @Max(4)
    private Integer numeroEntrada;

    @NotBlank
    @Size(max = 20)
    private String tipoFlujo;

    @NotBlank
    @Size(max = 40)
    private String rangoEdad;

    @NotNull
    @Min(0)
    private Integer cantidadAcompanantes;

    @NotNull
    private LocalDateTime fechaHora;
}