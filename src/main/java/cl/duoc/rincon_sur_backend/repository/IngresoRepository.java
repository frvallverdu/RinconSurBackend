package cl.duoc.rincon_sur_backend.repository;
// Este repositorio permite consultar y guardar ingresos en MySQL. Spring Data genera las consultas a partir de sus métodos.

import cl.duoc.rincon_sur_backend.model.Ingreso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface IngresoRepository extends JpaRepository<Ingreso, Long> {

    Optional<Ingreso> findByIdLocal(String idLocal);

    List<Ingreso> findAllByOrderByFechaHoraDesc();
}
