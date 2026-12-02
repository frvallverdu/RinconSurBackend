package cl.duoc.rincon_sur_backend.service;
// Este servicio aplica las reglas para guardar, listar, actualizar y eliminar ingresos. El controlador delega estas tareas aquí.

import cl.duoc.rincon_sur_backend.dto.ActualizarIngresoRequest;
import cl.duoc.rincon_sur_backend.dto.RegistroIngresoRequest;
import cl.duoc.rincon_sur_backend.model.Ingreso;
import cl.duoc.rincon_sur_backend.repository.IngresoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class IngresoService {

    private final IngresoRepository ingresoRepository;

    public IngresoService(IngresoRepository ingresoRepository) {
        this.ingresoRepository = ingresoRepository;
    }

    public List<Ingreso> listarTodos() {

    return ingresoRepository.findAllByOrderByFechaHoraDesc();
    }

    // El ID local hace que repetir una solicitud offline no cree duplicados en el servidor.
    public Ingreso registrar(RegistroIngresoRequest solicitud) {
        // El teléfono conserva este identificador al reintentar, así el mismo ingreso no se guarda dos veces.
        String idLocal = solicitud.getIdLocal().trim();

        return ingresoRepository.findByIdLocal(idLocal)
            // Solo creamos una fila cuando todavía no se había recibido este ID local.
            .orElseGet(() -> ingresoRepository.save(
                new Ingreso(
                    null,
                    idLocal,
                    solicitud.getNumeroEntrada(),
                    solicitud.getTipoFlujo().trim(),
                    solicitud.getRangoEdad().trim(),
                    solicitud.getCantidadAcompanantes(),
                    solicitud.getFechaHora()
                )
            ));
    }

    @Transactional
    // Si el ID no existe respondemos 404; si existe, modificamos la entidad encontrada.
    public Ingreso actualizar(Long id, ActualizarIngresoRequest solicitud) {
        Ingreso ingreso = ingresoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ingreso no encontrado"
            ));

        ingreso.actualizar(
            solicitud.numeroEntrada(),
            solicitud.tipoFlujo().trim(),
            solicitud.rangoEdad().trim(),
            solicitud.cantidadAcompanantes(),
            solicitud.fechaHora()
        );
        return ingreso;
    }

    @Transactional
    // Se elimina el registro remoto de forma definitiva; si no existe, se informa con 404.
    public void eliminar(Long id) {
        Ingreso ingreso = ingresoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ingreso no encontrado"
            ));
        ingresoRepository.delete(ingreso);
    }
}