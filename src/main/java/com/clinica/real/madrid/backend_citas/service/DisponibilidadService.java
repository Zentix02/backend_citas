package com.clinica.real.madrid.backend_citas.service;

import com.clinica.real.madrid.backend_citas.exception.BadRequestException;
import com.clinica.real.madrid.backend_citas.exception.ResourceNotFoundException;
import com.clinica.real.madrid.backend_citas.model.Disponibilidad;
import com.clinica.real.madrid.backend_citas.repository.DisponibilidadRepository;
import com.clinica.real.madrid.backend_citas.repository.MedicoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
import java.util.List;

@Service
public class DisponibilidadService {

    @Autowired
    private DisponibilidadRepository disponibilidadRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    public List<Disponibilidad> listar() {
        return disponibilidadRepository.findAll();
    }

    public Disponibilidad obtenerPorId(Long id) {
        return disponibilidadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disponibilidad no encontrada"));
    }

    public Disponibilidad guardar(Disponibilidad d) {
        if (d.getMedico() == null || d.getMedico().getId() == null) {
            throw new BadRequestException("Debe asociar un médico a la disponibilidad");
        }
        if (d.getFecha() == null || d.getHoraInicio() == null || d.getHoraFin() == null) {
            throw new BadRequestException("Debe completar todos los campos");
        }
        if (!medicoRepository.existsById(d.getMedico().getId())) {
            throw new ResourceNotFoundException("Médico asociado no existe");
        }
        // Validar hora
        LocalTime inicio = d.getHoraInicio();
        LocalTime fin = d.getHoraFin();
        if (!inicio.isBefore(fin)) {
            throw new BadRequestException("Hora inicio debe ser anterior a hora fin");
        }
        return disponibilidadRepository.save(d);
    }

    public void eliminar(Long id) {
        if (!disponibilidadRepository.existsById(id)) {
            throw new ResourceNotFoundException("Disponibilidad no encontrada");
        }
        disponibilidadRepository.deleteById(id);
    }
}