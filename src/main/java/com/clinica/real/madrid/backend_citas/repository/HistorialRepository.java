package com.clinica.real.madrid.backend_citas.repository;

import com.clinica.real.madrid.backend_citas.model.Historial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistorialRepository extends JpaRepository<Historial, Long> {

    // Verifica si existen historiales de una cita
    boolean existsByCitaId(Long citaId);

    // Elimina todos los historiales de una cita
    void deleteByCitaId(Long citaId);

    // Opcional: obtener todos los historiales de una cita
    List<Historial> findByCitaId(Long citaId);
}
