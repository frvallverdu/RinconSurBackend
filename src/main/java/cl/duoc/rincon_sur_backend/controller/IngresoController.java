package cl.duoc.rincon_sur_backend.controller;

import cl.duoc.rincon_sur_backend.dto.RegistroIngresoRequest;
import cl.duoc.rincon_sur_backend.model.Ingreso;
import cl.duoc.rincon_sur_backend.service.IngresoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;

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
        Ingreso ingreso = ingresoService.registrar(solicitud);
        return ResponseEntity.ok(ingreso);
    }

    @GetMapping
    public ResponseEntity<List<Ingreso>> listar() {
        return ResponseEntity.ok(ingresoService.listarTodos());
    }


}