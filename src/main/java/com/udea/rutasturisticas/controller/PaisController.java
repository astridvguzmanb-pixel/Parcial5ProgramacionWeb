package com.udea.rutasturisticas.controller;

import com.udea.rutasturisticas.model.Pais;
import com.udea.rutasturisticas.service.PaisService;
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
@RequestMapping("/api/paises")
public class PaisController {

    private final PaisService paisService;

    public PaisController(PaisService paisService) {
        this.paisService = paisService;
    }

    @GetMapping
    public ResponseEntity<List<Pais>> listar() {
        return ResponseEntity.ok(paisService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pais> buscarPorId(@PathVariable Long id) {
        return paisService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Pais> guardar(@RequestBody Pais pais) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paisService.guardar(pais));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pais> actualizar(@PathVariable Long id, @RequestBody Pais pais) {
        return paisService.actualizar(id, pais)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (paisService.buscarPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        paisService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
