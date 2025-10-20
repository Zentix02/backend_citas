package com.clinica.real.madrid.backend_citas.service;

import com.clinica.real.madrid.backend_citas.exception.BadRequestException;
import com.clinica.real.madrid.backend_citas.exception.ResourceNotFoundException;
import com.clinica.real.madrid.backend_citas.model.Cita;
import com.clinica.real.madrid.backend_citas.model.Disponibilidad;
import com.clinica.real.madrid.backend_citas.model.Medico;
import com.clinica.real.madrid.backend_citas.model.Usuario;
import com.clinica.real.madrid.backend_citas.repository.CitaRepository;
import com.clinica.real.madrid.backend_citas.repository.DisponibilidadRepository;
import com.clinica.real.madrid.backend_citas.repository.HistorialRepository;
import com.clinica.real.madrid.backend_citas.repository.MedicoRepository;
import com.clinica.real.madrid.backend_citas.repository.UsuarioRepository;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private DisponibilidadRepository disponibilidadRepository;
    
    @Autowired
    private HistorialRepository historialRepository; 

    public List<Cita> listar() {
        return citaRepository.findAll();
    }

    public Cita obtenerPorId(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada"));
    }

    public Cita guardar(Cita cita) {
        // Validaciones básicas
        if (cita.getPaciente() == null || cita.getPaciente().getId() == null
                || cita.getMedico() == null || cita.getMedico().getId() == null
                || cita.getFecha() == null) {
            throw new BadRequestException("Debe completar todos los campos");
        }

        Usuario paciente = usuarioRepository.findById(cita.getPaciente().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        Medico medico = medicoRepository.findById(cita.getMedico().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Médico no encontrado"));

        List<Disponibilidad> disponibles = disponibilidadRepository.findByMedicoIdAndFecha(medico.getId(), cita.getFecha().toLocalDate());
        boolean ok = disponibles.stream().anyMatch(d ->
                !cita.getFecha().toLocalTime().isBefore(d.getHoraInicio()) &&
                !cita.getFecha().toLocalTime().isAfter(d.getHoraFin()) &&
                d.getDisponible()
        );
        if (!ok) {
            throw new BadRequestException("El médico no está disponible en esa fecha/hora");
        }

        boolean existe = citaRepository.existsByMedicoIdAndFecha(medico.getId(), cita.getFecha());
        if (existe) {
            throw new BadRequestException("Ya existe una cita para ese horario");
        }

        cita.setPaciente(paciente);
        cita.setMedico(medico);
        return citaRepository.save(cita);
    }

    public void eliminar(Long id) {
        if (!citaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cita no encontrada");
        }
        citaRepository.deleteById(id);
    }
    
    public List<Cita> obtenerCitasPorPaciente(Long pacienteId) {
        return citaRepository.findByPacienteIdWithMedicoAndEspecialidad(pacienteId);
    }
 // 🔹 Nuevo método: eliminar todas las citas de un usuario
    public void eliminarPorUsuario(Long usuarioId) {
        citaRepository.deleteByPacienteId(usuarioId);
    }
    
    public void eliminarHistorialesPorUsuario(Long usuarioId) {
        // Primero obtenemos todas las citas del usuario
        List<Cita> citas = citaRepository.findByPacienteId(usuarioId);
        for (Cita cita : citas) {
            historialRepository.deleteByCitaId(cita.getId());
        }
    }
    
    

}
