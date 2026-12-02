package cl.duoc.rincon_sur_backend.repository;
// Este repositorio permite consultar y guardar usuarios en la base de datos usando las operaciones de Spring Data JPA.

import cl.duoc.rincon_sur_backend.model.RolUsuario;
import cl.duoc.rincon_sur_backend.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByRol(RolUsuario rol);

    long countByRolAndActivoTrue(RolUsuario rol);
}