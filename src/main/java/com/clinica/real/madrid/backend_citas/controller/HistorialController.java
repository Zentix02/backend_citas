package com.clinica.real.madrid.backend_citas.controller;

import com.clinica.real.madrid.backend_citas.model.Historial;
import com.clinica.real.madrid.backend_citas.service.HistorialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historiales")
public class HistorialController {

    @Autowired
    private HistorialService historialService;

    @GetMapping
    public ResponseEntity<List<Historial>> listar() {
        return ResponseEntity.ok(historialService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Historial> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(historialService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Historial> crear(@RequestBody Historial historial) {
        Historial creado = historialService.guardar(historial);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminar(@PathVariable Long id) {
        historialService.eliminar(id);
        return ResponseEntity.ok("Historial eliminado correctamente");
    }
}
