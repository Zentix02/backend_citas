package com.clinica.real.madrid.backend_citas.service;

import com.clinica.real.madrid.backend_citas.exception.BadRequestException;
import com.clinica.real.madrid.backend_citas.exception.ResourceNotFoundException;
import com.clinica.real.madrid.backend_citas.model.Especialidad;
import com.clinica.real.madrid.backend_citas.model.Medico;
import com.clinica.real.madrid.backend_citas.model.Usuario;
import com.clinica.real.madrid.backend_citas.repository.EspecialidadRepository;
import com.clinica.real.madrid.backend_citas.repository.MedicoRepository;
import com.clinica.real.madrid.backend_citas.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MedicoService {

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EspecialidadRepository especialidadRepository;

    public List<Medico> listarMedicos() {
        return medicoRepository.findAll();
    }

    public Medico obtenerMedicoPorId(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medico con ID " + id + " no encontrado."));
    }

    public Medico guardarMedico(Medico medico) {
        if (medico.getUsuario() == null || medico.getUsuario().getId() == null) {
            throw new BadRequestException("El médico debe estar asociado a un usuario válido.");
        }

        if (medico.getEspecialidad() == null || medico.getEspecialidad().getId() == null) {
            throw new BadRequestException("El médico debe tener una especialidad válida.");
        }

        // 1️⃣ Verificamos que el usuario existe
        Usuario usuario = usuarioRepository.findById(medico.getUsuario().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado para este médico"));

        // 2️⃣ Validación de duplicado: si este usuario ya tiene un médico asociado
        if (medicoRepository.existsByUsuarioId(usuario.getId())) {
            throw new BadRequestException("Este usuario ya está asociado a otro médico.");
        }

        // 3️⃣ Verificamos que la especialidad exista
        Especialidad especialidad = especialidadRepository.findById(medico.getEspecialidad().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Especialidad no encontrada para este médico"));

        // 4️⃣ Asignamos las relaciones y guardamos
        medico.setUsuario(usuario);
        medico.setEspecialidad(especialidad);

        return medicoRepository.save(medico);
    }


    public void eliminarMedico(Long id) {
        if (!medicoRepository.existsById(id)) {
            throw new ResourceNotFoundException("No se puede eliminar. Médico no existe.");
        }
        medicoRepository.deleteById(id);
    }
}