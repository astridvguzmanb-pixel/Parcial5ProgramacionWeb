package com.udea.rutasturisticas.service;

import com.udea.rutasturisticas.model.Ciudad;
import com.udea.rutasturisticas.model.Ruta;
import com.udea.rutasturisticas.model.Tipo;
import com.udea.rutasturisticas.repository.CiudadRepository;
import com.udea.rutasturisticas.repository.ParadaRepository;
import com.udea.rutasturisticas.repository.RutaRepository;
import com.udea.rutasturisticas.repository.TipoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RutaService {

    private final RutaRepository rutaRepository;
    private final TipoRepository tipoRepository;
    private final CiudadRepository ciudadRepository;
    private final ParadaRepository paradaRepository;

    public RutaService(RutaRepository rutaRepository, TipoRepository tipoRepository,
                       CiudadRepository ciudadRepository, ParadaRepository paradaRepository) {
        this.rutaRepository = rutaRepository;
        this.tipoRepository = tipoRepository;
        this.ciudadRepository = ciudadRepository;
        this.paradaRepository = paradaRepository;
    }

    @Transactional(readOnly = true)
    public List<Ruta> listar() {
        return rutaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Ruta> buscarPorId(Long id) {
        return rutaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Ruta> listarPorCiudad(Long ciudadId) {
        return rutaRepository.findByCiudadId(ciudadId);
    }

    public Ruta guardar(Ruta ruta) {
        ruta.setId(null);
        resolverRelaciones(ruta);
        return rutaRepository.save(ruta);
    }

    public Optional<Ruta> actualizar(Long id, Ruta datos) {
        return rutaRepository.findById(id).map(existente -> {
            resolverRelaciones(datos);
            existente.setNombre(datos.getNombre());
            existente.setDescripcion(datos.getDescripcion());
            existente.setTipo(datos.getTipo());
            existente.setCiudad(datos.getCiudad());
            return rutaRepository.save(existente);
        });
    }

    public void eliminar(Long id) {
        paradaRepository.deleteAll(paradaRepository.findByRutaIdOrderByOrdenAsc(id));
        rutaRepository.deleteById(id);
    }

    private void resolverRelaciones(Ruta ruta) {
        ruta.setTipo(resolverTipo(ruta.getTipo()));
        ruta.setCiudad(resolverCiudad(ruta.getCiudad()));
    }

    private Tipo resolverTipo(Tipo tipo) {
        if (tipo == null || tipo.getId() == null) {
            throw new IllegalArgumentException("El tipo es obligatorio");
        }
        return tipoRepository.findById(tipo.getId())
                .orElseThrow(() -> new IllegalArgumentException("Tipo no encontrado"));
    }

    private Ciudad resolverCiudad(Ciudad ciudad) {
        if (ciudad == null || ciudad.getId() == null) {
            throw new IllegalArgumentException("La ciudad es obligatoria");
        }
        return ciudadRepository.findById(ciudad.getId())
                .orElseThrow(() -> new IllegalArgumentException("Ciudad no encontrada"));
    }
}
