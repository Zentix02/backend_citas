package com.clinica.real.madrid.backend_citas.service;

import com.clinica.real.madrid.backend_citas.exception.BadRequestException;
import com.clinica.real.madrid.backend_citas.exception.ResourceNotFoundException;
import com.clinica.real.madrid.backend_citas.model.Cita;
import com.clinica.real.madrid.backend_citas.model.Historial;
import com.clinica.real.madrid.backend_citas.repository.CitaRepository;
import com.clinica.real.madrid.backend_citas.repository.HistorialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistorialService {

    @Autowired
    private HistorialRepository historialRepository;

    @Autowired
    private CitaRepository citaRepository;

    // Listar todos los historiales
    public List<Historial> listar() {
        return historialRepository.findAll();
    }

    // Obtener historial por id
    public Historial obtenerPorId(Long id) {
        return historialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Historial no encontrado"));
    }

    // Guardar historial
    public Historial guardar(Historial h) {
        if (h.getCita() == null || h.getCita().getId() == null) {
            throw new BadRequestException("Debe asociar una cita al historial");
        }

        Cita cita = citaRepository.findById(h.getCita().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada para historial"));

        if (historialRepository.existsByCitaId(cita.getId())) {
            throw new BadRequestException("Ya existe un historial para esta cita");
        }

        h.setCita(cita);
        return historialRepository.save(h);
    }

    // Eliminar historial
    public void eliminar(Long id) {
        if (!historialRepository.existsById(id)) {
            throw new ResourceNotFoundException("Historial no encontrado");
        }
        historialRepository.deleteById(id);
    }
}
