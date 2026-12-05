package com.udea.rutasturisticas.service;

import com.udea.rutasturisticas.model.Parada;
import com.udea.rutasturisticas.model.Ruta;
import com.udea.rutasturisticas.repository.ParadaRepository;
import com.udea.rutasturisticas.repository.RutaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ParadaService {

    private final ParadaRepository paradaRepository;
    private final RutaRepository rutaRepository;

    public ParadaService(ParadaRepository paradaRepository, RutaRepository rutaRepository) {
        this.paradaRepository = paradaRepository;
        this.rutaRepository = rutaRepository;
    }

    @Transactional(readOnly = true)
    public List<Parada> listar() {
        return paradaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Parada> buscarPorId(Long id) {
        return paradaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Parada> listarPorRuta(Long rutaId) {
        return paradaRepository.findByRutaIdOrderByOrdenAsc(rutaId);
    }

    public Parada guardar(Parada parada) {
        parada.setId(null);
        parada.setRuta(resolverRuta(parada.getRuta()));
        return paradaRepository.save(parada);
    }

    public Optional<Parada> actualizar(Long id, Parada datos) {
        return paradaRepository.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setOrden(datos.getOrden());
            existente.setLongitud(datos.getLongitud());
            existente.setLatitud(datos.getLatitud());
            existente.setTiempo(datos.getTiempo());
            existente.setDescripcion(datos.getDescripcion());
            existente.setRuta(resolverRuta(datos.getRuta()));
            return paradaRepository.save(existente);
        });
    }

    public void eliminar(Long id) {
        paradaRepository.deleteById(id);
    }

    private Ruta resolverRuta(Ruta ruta) {
        if (ruta == null || ruta.getId() == null) {
            throw new IllegalArgumentException("La ruta es obligatoria");
        }
        return rutaRepository.findById(ruta.getId())
                .orElseThrow(() -> new IllegalArgumentException("Ruta no encontrada"));
    }
}
