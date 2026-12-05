package com.udea.rutasturisticas.repository;

import com.udea.rutasturisticas.model.Parada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParadaRepository extends JpaRepository<Parada, Long> {

    List<Parada> findByRutaIdOrderByOrdenAsc(Long rutaId);
}
