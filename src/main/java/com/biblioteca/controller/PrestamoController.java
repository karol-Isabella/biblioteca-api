package com.biblioteca.controller;

import com.biblioteca.dto.PrestamoRequest;
import com.biblioteca.dto.PrestamoResponse;
import com.biblioteca.service.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    // ─────────────────────────────────────────────
    // POST /api/prestamos
    // Crear un nuevo préstamo
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<PrestamoResponse> crearPrestamo(@RequestBody PrestamoRequest request) {
        // 1. Llamar al servicio para procesar y guardar el préstamo
        PrestamoResponse response = prestamoService.crearPrestamo(request);

        // 2. Retornar la respuesta con el estado HTTP 201 Created
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ─────────────────────────────────────────────
    // GET /api/prestamos
    // Listar todos los préstamos registrados
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<PrestamoResponse>> listarPrestamos() {
        // 1. Obtener la lista de respuestas desde el servicio
        List<PrestamoResponse> lista = prestamoService.listarPrestamos();

        // 2. Retornar la lista con estado OK (200)
        return ResponseEntity.ok(lista);
    }

    // ─────────────────────────────────────────────
    // GET /api/prestamos/{id}
    // Consultar un préstamo por su ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<PrestamoResponse> consultarPrestamo(@PathVariable String id) {
        // 1. Buscar el préstamo usando el ID de la ruta
        PrestamoResponse response = prestamoService.consultarPrestamo(id);

        // 2. Retornar el DTO encontrado
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────
    // PATCH /api/prestamos/{id}/devolucion
    // Registrar la devolución de un libro (actualización parcial)
    // ─────────────────────────────────────────────
    @PatchMapping("/{id}/devolucion")
    public ResponseEntity<PrestamoResponse> registrarDevolucion(@PathVariable String id) {
        // 1. Procesar la devolución en la capa de negocio
        PrestamoResponse response = prestamoService.registrarDevolucion(id);

        // 2. Retornar el préstamo actualizado
        return ResponseEntity.ok(response);
    }
}