package cl.duoc.rincon_sur_backend.dto;
// Este DTO recibe los datos que se modificarán en un ingreso existente.

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ActualizarIngresoRequest(
    @NotNull @Min(1) @Max(4) Integer numeroEntrada,
    @NotBlank @Size(max = 20) String tipoFlujo,
    @NotBlank @Size(max = 40) String rangoEdad,
    @NotNull @Min(0) Integer cantidadAcompanantes,
    @NotNull LocalDateTime fechaHora
) {
}
