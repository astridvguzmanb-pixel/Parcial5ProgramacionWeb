package com.udea.rutasturisticas.service;

import com.udea.rutasturisticas.model.Ruta;
import com.udea.rutasturisticas.model.Tipo;
import com.udea.rutasturisticas.repository.ParadaRepository;
import com.udea.rutasturisticas.repository.RutaRepository;
import com.udea.rutasturisticas.repository.TipoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TipoService {

    private final TipoRepository tipoRepository;
    private final RutaRepository rutaRepository;
    private final ParadaRepository paradaRepository;

    public TipoService(TipoRepository tipoRepository, RutaRepository rutaRepository,
                       ParadaRepository paradaRepository) {
        this.tipoRepository = tipoRepository;
        this.rutaRepository = rutaRepository;
        this.paradaRepository = paradaRepository;
    }

    @Transactional(readOnly = true)
    public List<Tipo> listar() {
        return tipoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Tipo> buscarPorId(Long id) {
        return tipoRepository.findById(id);
    }

    public Tipo guardar(Tipo tipo) {
        tipo.setId(null);
        return tipoRepository.save(tipo);
    }

    public Optional<Tipo> actualizar(Long id, Tipo datos) {
        return tipoRepository.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            return tipoRepository.save(existente);
        });
    }

    public void eliminar(Long id) {
        List<Ruta> rutas = rutaRepository.findByTipoId(id);
        for (Ruta ruta : rutas) {
            paradaRepository.deleteAll(paradaRepository.findByRutaIdOrderByOrdenAsc(ruta.getId()));
        }
        rutaRepository.deleteAll(rutas);
        tipoRepository.deleteById(id);
    }
}
