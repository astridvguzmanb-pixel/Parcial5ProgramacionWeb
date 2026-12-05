package com.udea.rutasturisticas.service;

import com.udea.rutasturisticas.model.Ciudad;
import com.udea.rutasturisticas.model.Pais;
import com.udea.rutasturisticas.model.Ruta;
import com.udea.rutasturisticas.repository.CiudadRepository;
import com.udea.rutasturisticas.repository.PaisRepository;
import com.udea.rutasturisticas.repository.ParadaRepository;
import com.udea.rutasturisticas.repository.RutaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CiudadService {

    private final CiudadRepository ciudadRepository;
    private final PaisRepository paisRepository;
    private final RutaRepository rutaRepository;
    private final ParadaRepository paradaRepository;

    public CiudadService(CiudadRepository ciudadRepository, PaisRepository paisRepository,
                         RutaRepository rutaRepository, ParadaRepository paradaRepository) {
        this.ciudadRepository = ciudadRepository;
        this.paisRepository = paisRepository;
        this.rutaRepository = rutaRepository;
        this.paradaRepository = paradaRepository;
    }

    @Transactional(readOnly = true)
    public List<Ciudad> listar() {
        return ciudadRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Ciudad> buscarPorId(Long id) {
        return ciudadRepository.findById(id);
    }

    public Ciudad guardar(Ciudad ciudad) {
        ciudad.setId(null);
        ciudad.setPais(resolverPais(ciudad.getPais()));
        return ciudadRepository.save(ciudad);
    }

    public Optional<Ciudad> actualizar(Long id, Ciudad datos) {
        return ciudadRepository.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setLongitud(datos.getLongitud());
            existente.setLatitud(datos.getLatitud());
            existente.setPais(resolverPais(datos.getPais()));
            return ciudadRepository.save(existente);
        });
    }

    public void eliminar(Long id) {
        List<Ruta> rutas = rutaRepository.findByCiudadId(id);
        for (Ruta ruta : rutas) {
            paradaRepository.deleteAll(paradaRepository.findByRutaIdOrderByOrdenAsc(ruta.getId()));
        }
        rutaRepository.deleteAll(rutas);
        ciudadRepository.deleteById(id);
    }

    private Pais resolverPais(Pais pais) {
        if (pais == null || pais.getId() == null) {
            throw new IllegalArgumentException("El país es obligatorio");
        }
        return paisRepository.findById(pais.getId())
                .orElseThrow(() -> new IllegalArgumentException("País no encontrado"));
    }
}
