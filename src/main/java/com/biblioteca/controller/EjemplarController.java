package com.biblioteca.controller;

import com.biblioteca.dto.EjemplarRequest;
import com.biblioteca.dto.EjemplarResponse;
import com.biblioteca.service.EjemplarService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ejemplares")
public class EjemplarController {

    private final EjemplarService ejemplarService;

    public EjemplarController(EjemplarService ejemplarService) {
        this.ejemplarService = ejemplarService;
    }

    // ─────────────────────────────────────────────
    // POST /api/ejemplares
    // Crear un nuevo ejemplar
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<EjemplarResponse> crearEjemplar(@RequestBody EjemplarRequest request) {
        EjemplarResponse response = ejemplarService.crearEjemplar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ─────────────────────────────────────────────
    // GET /api/ejemplares
    // Listar todos los ejemplares registrados
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<EjemplarResponse>> listarEjemplares() {
        List<EjemplarResponse> ejemplares = ejemplarService.listarEjemplares();
        return ResponseEntity.ok(ejemplares);
    }

    // ─────────────────────────────────────────────
    // GET /api/ejemplares/{id}
    // Consultar un ejemplar por su ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<EjemplarResponse> consultarEjemplar(@PathVariable String id) {
        EjemplarResponse response = ejemplarService.consultarEjemplar(id);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────
    // PUT /api/ejemplares/{id}
    // Actualizar un ejemplar existente
    // ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<EjemplarResponse> actualizarEjemplar(
            @PathVariable String id,
            @RequestBody EjemplarRequest request) {
        EjemplarResponse response = ejemplarService.actualizarEjemplar(id, request);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────
    // DELETE /api/ejemplares/{id}
    // Eliminar un ejemplar
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEjemplar(@PathVariable String id) {
        ejemplarService.eliminarEjemplar(id);
        return ResponseEntity.noContent().build();
    }
}