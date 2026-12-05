package com.udea.rutasturisticas.repository;

import com.udea.rutasturisticas.model.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CiudadRepository extends JpaRepository<Ciudad, Long> {

    List<Ciudad> findByPaisId(Long paisId);
}
