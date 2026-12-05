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
public class PaisService {

    private final PaisRepository paisRepository;
    private final CiudadRepository ciudadRepository;
    private final RutaRepository rutaRepository;
    private final ParadaRepository paradaRepository;

    public PaisService(PaisRepository paisRepository, CiudadRepository ciudadRepository,
                       RutaRepository rutaRepository, ParadaRepository paradaRepository) {
        this.paisRepository = paisRepository;
        this.ciudadRepository = ciudadRepository;
        this.rutaRepository = rutaRepository;
        this.paradaRepository = paradaRepository;
    }

    @Transactional(readOnly = true)
    public List<Pais> listar() {
        return paisRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Pais> buscarPorId(Long id) {
        return paisRepository.findById(id);
    }

    public Pais guardar(Pais pais) {
        pais.setId(null);
        return paisRepository.save(pais);
    }

    public Optional<Pais> actualizar(Long id, Pais datos) {
        return paisRepository.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setCodigoAlfa2(datos.getCodigoAlfa2());
            return paisRepository.save(existente);
        });
    }

    public void eliminar(Long id) {
        List<Ciudad> ciudades = ciudadRepository.findByPaisId(id);
        for (Ciudad ciudad : ciudades) {
            eliminarRutasDeCiudad(ciudad.getId());
        }
        ciudadRepository.deleteAll(ciudades);
        paisRepository.deleteById(id);
    }

    private void eliminarRutasDeCiudad(Long ciudadId) {
        List<Ruta> rutas = rutaRepository.findByCiudadId(ciudadId);
        for (Ruta ruta : rutas) {
            paradaRepository.deleteAll(paradaRepository.findByRutaIdOrderByOrdenAsc(ruta.getId()));
        }
        rutaRepository.deleteAll(rutas);
    }
}
