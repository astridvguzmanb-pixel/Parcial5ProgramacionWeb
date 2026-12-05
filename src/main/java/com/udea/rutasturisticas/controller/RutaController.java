package com.udea.rutasturisticas.controller;

import com.udea.rutasturisticas.model.Ruta;
import com.udea.rutasturisticas.service.RutaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {

    private final RutaService rutaService;

    public RutaController(RutaService rutaService) {
        this.rutaService = rutaService;
    }

    @GetMapping
    public ResponseEntity<List<Ruta>> listar() {
        return ResponseEntity.ok(rutaService.listar());
    }

    @GetMapping("/ciudad/{ciudadId}")
    public ResponseEntity<List<Ruta>> listarPorCiudad(@PathVariable Long ciudadId) {
        return ResponseEntity.ok(rutaService.listarPorCiudad(ciudadId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ruta> buscarPorId(@PathVariable Long id) {
        return rutaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Ruta> guardar(@RequestBody Ruta ruta) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(rutaService.guardar(ruta));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ruta> actualizar(@PathVariable Long id, @RequestBody Ruta ruta) {
        try {
            return rutaService.actualizar(id, ruta)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (rutaService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        rutaService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
