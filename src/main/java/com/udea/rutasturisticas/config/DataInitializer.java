package com.udea.rutasturisticas.config;

import com.udea.rutasturisticas.model.Ciudad;
import com.udea.rutasturisticas.model.Pais;
import com.udea.rutasturisticas.model.Parada;
import com.udea.rutasturisticas.model.Ruta;
import com.udea.rutasturisticas.model.Tipo;
import com.udea.rutasturisticas.repository.CiudadRepository;
import com.udea.rutasturisticas.repository.PaisRepository;
import com.udea.rutasturisticas.repository.ParadaRepository;
import com.udea.rutasturisticas.repository.RutaRepository;
import com.udea.rutasturisticas.repository.TipoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PaisRepository paisRepository;
    private final CiudadRepository ciudadRepository;
    private final TipoRepository tipoRepository;
    private final RutaRepository rutaRepository;
    private final ParadaRepository paradaRepository;

    public DataInitializer(PaisRepository paisRepository, CiudadRepository ciudadRepository,
                           TipoRepository tipoRepository, RutaRepository rutaRepository,
                           ParadaRepository paradaRepository) {
        this.paisRepository = paisRepository;
        this.ciudadRepository = ciudadRepository;
        this.tipoRepository = tipoRepository;
        this.rutaRepository = rutaRepository;
        this.paradaRepository = paradaRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Pais colombia = paisRepository.save(new Pais("Colombia", "CO"));
        Pais mexico = paisRepository.save(new Pais("México", "MX"));

        Ciudad medellin = ciudadRepository.save(
                new Ciudad("Medellín", -75.5636, 6.2518, colombia));
        Ciudad cdmx = ciudadRepository.save(
                new Ciudad("Ciudad de México", -99.1332, 19.4326, mexico));

        Tipo cultural = tipoRepository.save(new Tipo("Cultural"));
        Tipo naturaleza = tipoRepository.save(new Tipo("Naturaleza"));

        Ruta rutaCentro = rutaRepository.save(new Ruta(
                "Ruta Cultural del Centro",
                "Recorrido por los lugares emblemáticos del centro de Medellín.",
                cultural,
                medellin));
        Ruta rutaChapultepec = rutaRepository.save(new Ruta(
                "Ruta Natural de Chapultepec",
                "Caminata por los espacios verdes del Bosque de Chapultepec.",
                naturaleza,
                cdmx));

        paradaRepository.save(new Parada(
                "Plaza Botero",
                1,
                -75.5686,
                6.2522,
                30,
                "Esculturas de Fernando Botero al aire libre.",
                rutaCentro));
        paradaRepository.save(new Parada(
                "Museo de Antioquia",
                2,
                -75.5689,
                6.2525,
                45,
                "Colección de arte antioqueño y obras de Botero.",
                rutaCentro));
        paradaRepository.save(new Parada(
                "Lago Mayor",
                1,
                -99.1861,
                19.4225,
                25,
                "Paseo por el lago principal del bosque.",
                rutaChapultepec));
        paradaRepository.save(new Parada(
                "Castillo de Chapultepec",
                2,
                -99.1819,
                19.4204,
                50,
                "Museo nacional en lo alto del cerro.",
                rutaChapultepec));
    }
}
