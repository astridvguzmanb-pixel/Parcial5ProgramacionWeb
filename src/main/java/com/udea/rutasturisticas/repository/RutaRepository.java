package com.udea.rutasturisticas.repository;

import com.udea.rutasturisticas.model.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RutaRepository extends JpaRepository<Ruta, Long> {

    List<Ruta> findByCiudadId(Long ciudadId);

    List<Ruta> findByTipoId(Long tipoId);
}
