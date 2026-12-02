package cl.duoc.rincon_sur_backend.service;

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

    public Ingreso registrar(RegistroIngresoRequest solicitud) {
        String idLocal = solicitud.getIdLocal().trim();

        return ingresoRepository.findByIdLocal(idLocal)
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
    public void eliminar(Long id) {
        Ingreso ingreso = ingresoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ingreso no encontrado"
            ));
        ingresoRepository.delete(ingreso);
    }
}