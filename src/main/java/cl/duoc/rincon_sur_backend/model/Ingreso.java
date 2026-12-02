package cl.duoc.rincon_sur_backend.model;
// Esta entidad representa un ingreso guardado en la base de datos y contiene la información de la visita.

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "ingresos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Ingreso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_local", unique = true, length = 36)
    private String idLocal;

    @Column(nullable = false)
    private Integer numeroEntrada;

    @Column(nullable = false, length = 20)
    private String tipoFlujo;

    @Column(nullable = false, length = 40)
    private String rangoEdad;

    @Column(nullable = false)
    private Integer cantidadAcompanantes;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    public void actualizar(
        Integer numeroEntrada,
        String tipoFlujo,
        String rangoEdad,
        Integer cantidadAcompanantes,
        LocalDateTime fechaHora
    ) {
        this.numeroEntrada = numeroEntrada;
        this.tipoFlujo = tipoFlujo;
        this.rangoEdad = rangoEdad;
        this.cantidadAcompanantes = cantidadAcompanantes;
        this.fechaHora = fechaHora;
    }
}