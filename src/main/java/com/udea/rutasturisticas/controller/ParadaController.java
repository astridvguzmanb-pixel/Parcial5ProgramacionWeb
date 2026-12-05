package com.udea.rutasturisticas.controller;

import com.udea.rutasturisticas.model.Parada;
import com.udea.rutasturisticas.service.ParadaService;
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
@RequestMapping("/api/paradas")
public class ParadaController {

    private final ParadaService paradaService;

    public ParadaController(ParadaService paradaService) {
        this.paradaService = paradaService;
    }

    @GetMapping
    public ResponseEntity<List<Parada>> listar() {
        return ResponseEntity.ok(paradaService.listar());
    }

    @GetMapping("/ruta/{rutaId}")
    public ResponseEntity<List<Parada>> listarPorRuta(@PathVariable Long rutaId) {
        return ResponseEntity.ok(paradaService.listarPorRuta(rutaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Parada> buscarPorId(@PathVariable Long id) {
        return paradaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Parada> guardar(@RequestBody Parada parada) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(paradaService.guardar(parada));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Parada> actualizar(@PathVariable Long id, @RequestBody Parada parada) {
        try {
            return paradaService.actualizar(id, parada)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (paradaService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        paradaService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
