package cl.duoc.rincon_sur_backend.controller;
// Este controlador recibe las solicitudes HTTP de ingresos y las deriva al servicio que aplica las reglas del sistema.

import cl.duoc.rincon_sur_backend.dto.ActualizarIngresoRequest;
import cl.duoc.rincon_sur_backend.dto.RegistroIngresoRequest;
import cl.duoc.rincon_sur_backend.model.Ingreso;
import cl.duoc.rincon_sur_backend.service.IngresoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/ingresos")
public class IngresoController {

    private final IngresoService ingresoService;

    public IngresoController(IngresoService ingresoService) {
        this.ingresoService = ingresoService;
    }

    @PostMapping
    public ResponseEntity<Ingreso> registrar(
        @Valid @RequestBody RegistroIngresoRequest solicitud
    ) {
        // El servicio decide si crea un ingreso nuevo o devuelve el existente para evitar duplicados offline.
        Ingreso ingreso = ingresoService.registrar(solicitud);
        return ResponseEntity.ok(ingreso);
    }

    @GetMapping
    public ResponseEntity<List<Ingreso>> listar() {
        return ResponseEntity.ok(ingresoService.listarTodos());
    }



    @PutMapping("/{id}")
    public ResponseEntity<Ingreso> actualizar(
        @PathVariable Long id,
        @Valid @RequestBody ActualizarIngresoRequest solicitud
    ) {
        return ResponseEntity.ok(ingresoService.actualizar(id, solicitud));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ingresoService.eliminar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}