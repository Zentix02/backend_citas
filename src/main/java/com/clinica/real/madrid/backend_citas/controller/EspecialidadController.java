package com.clinica.real.madrid.backend_citas.controller;

import com.clinica.real.madrid.backend_citas.model.Especialidad;
import com.clinica.real.madrid.backend_citas.service.EspecialidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadController {

    @Autowired
    private EspecialidadService especialidadService;

    // 🔹 Listar todas las especialidades
    @GetMapping
    public ResponseEntity<List<Especialidad>> listar() {
        List<Especialidad> lista = especialidadService.listar();
        return ResponseEntity.ok(lista);
    }

    // 🔹 Obtener especialidad por ID
    @GetMapping("/{id}")
    public ResponseEntity<Especialidad> obtener(@PathVariable Long id) {
        Especialidad e = especialidadService.obtenerPorId(id);
        return ResponseEntity.ok(e);
    }

    // 🔹 Crear nueva especialidad
    @PostMapping
    public ResponseEntity<Especialidad> crear(@RequestBody Especialidad e) {
        Especialidad creado = especialidadService.guardar(e);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // 🔹 Eliminar especialidad
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id) {
        especialidadService.eliminar(id);
        return ResponseEntity.ok("Especialidad eliminada correctamente");
    }
}
