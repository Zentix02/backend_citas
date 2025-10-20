package com.clinica.real.madrid.backend_citas.service;

import com.clinica.real.madrid.backend_citas.exception.BadRequestException;
import com.clinica.real.madrid.backend_citas.exception.ResourceNotFoundException;
import com.clinica.real.madrid.backend_citas.model.Especialidad;
import com.clinica.real.madrid.backend_citas.repository.EspecialidadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EspecialidadService {

    @Autowired
    private EspecialidadRepository especialidadRepository;

    public List<Especialidad> listar() {
        return especialidadRepository.findAll();
    }

    public Especialidad obtenerPorId(Long id) {
        return especialidadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Especialidad no encontrada"));
    }

    public Especialidad guardar(Especialidad e) {
        // 1️⃣ Validar que el nombre no sea nulo o vacío
        if (e.getNombre() == null || e.getNombre().isBlank()) {
            throw new BadRequestException("Debe completar todos los campos");
        }

        // 2️⃣ Validar que no exista otra especialidad con el mismo nombre
        if (especialidadRepository.existsByNombre(e.getNombre())) {
            throw new BadRequestException("Ya existe una especialidad con ese nombre");
        }

        // 3️⃣ Guardar en la base de datos
        return especialidadRepository.save(e);
    }


    public void eliminar(Long id) {
        if (!especialidadRepository.existsById(id)) {
            throw new ResourceNotFoundException("Especialidad no encontrada");
        }
        especialidadRepository.deleteById(id);
    }
}