package cl.duoc.rincon_sur_backend.service;

import cl.duoc.rincon_sur_backend.dto.RegistroIngresoRequest;
import cl.duoc.rincon_sur_backend.model.Ingreso;
import cl.duoc.rincon_sur_backend.repository.IngresoRepository;
import org.springframework.stereotype.Service;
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
}