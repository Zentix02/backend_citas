package com.clinica.real.madrid.backend_citas.repository;

import com.clinica.real.madrid.backend_citas.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

	void deleteByPacienteId(Long pacienteId);
    // Verifica si un médico tiene una cita en una fecha/hora específica
    boolean existsByMedicoIdAndFecha(Long medicoId, LocalDateTime fecha);

    // Listar todas las citas de un paciente
    List<Cita> findByPacienteId(Long pacienteId);

    // Obtener citas de un paciente incluyendo médico y especialidad para evitar N+1 problem
    @Query("SELECT c FROM Cita c " +
           "JOIN FETCH c.medico m " +
           "JOIN FETCH m.usuario u " +
           "JOIN FETCH m.especialidad e " +
           "WHERE c.paciente.id = :pacienteId " +
           "ORDER BY c.fecha")
    List<Cita> findByPacienteIdWithMedicoAndEspecialidad(@Param("pacienteId") Long pacienteId);
}
